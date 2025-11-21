package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.exception.ProcessException;
import org.apache.nifi.processor.io.InputStreamCallback;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.Conteneur;
import fr.gouv.lf.commons.impl.model.article.FlatArticle;
import fr.gouv.lf.commons.impl.model.article.FlatArticleVersion;
import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.commons.impl.model.structure.StructureLienArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLienSection;
import fr.gouv.lf.commons.impl.model.texte.FlatTexteVersion;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.core.validator.FlatTexteVersionValidator;
import fr.gouv.lf.pipeline.injector.model.StructureVersion;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.injector.model.TexteStructureVersion;

public class ComputeFlatTextProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ComputeFlatTextProcessor.class);

  public static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
        .name("ROOT_DIR").description("Root dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  public static final PropertyDescriptor ROOT_DIR_TEMPO = new PropertyDescriptor.Builder()
          .name("ROOT_DIR_TEMPO").description("Répertoire pour les fichiers temporaires des versions des LEGI")
          .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  public static final PropertyDescriptor ACTIVE_OPTIM = new PropertyDescriptor.Builder()
          .name("ACTIVE_OPTIM").description("Activer l'optimisation pour verfier le hash des versions des LEGI")
          .addValidator(StandardValidators.BOOLEAN_VALIDATOR).required(true).build();

  public static final PropertyDescriptor USE_CACHE = new PropertyDescriptor.Builder()
        .name("USE_CACHE").description("Use cache")
        .addValidator(StandardValidators.BOOLEAN_VALIDATOR).required(true).build();

  public static final PropertyDescriptor LISTE_CHAMPS_EXCLU_HASH = new PropertyDescriptor.Builder()
          .name("LISTE_CHAMPS_EXCLU_HASH").description("Liste des champs du Json de data_legi à exclure de la generation du Hash")
          .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(false).build();

  private String altPath = null;
  private Gson gsonHash = null;
  private List<String> listeFlux = new ArrayList<>();
  private boolean isDeltaMode = false;

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
      properties.add(ROOT_DIR);
      properties.add(ROOT_DIR_TEMPO);
      properties.add(ACTIVE_OPTIM);
      properties.add(USE_CACHE);
      properties.add(LISTE_CHAMPS_EXCLU_HASH);
      this.properties = Collections.unmodifiableList(properties);
  }

  /**
   * Extrait le contenu d'un fichier "structure de texte"
   *
   * @param context
   * @param session
   * @throws Exception
   */
  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) throws ProcessException {
      FlowFile flowFile = session.get();
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      if (isModeDelta(flowFile)) {
        altPath = flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE);
        isDeltaMode = true;
      }

      rootDir = context.getProperty(ROOT_DIR).getValue();
      rootDirTempo = context.getProperty(ROOT_DIR_TEMPO).getValue();
      activeOptim = context.getProperty(ACTIVE_OPTIM).asBoolean();
      useCache = context.getProperty(USE_CACHE).asBoolean();

      listeFlux = Arrays.asList(context.getProperty(LISTE_CHAMPS_EXCLU_HASH).toString().split(ARCHIVE_DIRS_SEPARATOR));
      gsonHash = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping()
              .serializeSpecialFloatingPointValues()
              .setExclusionStrategies(getExclusionStrategyForHash(listeFlux)).create();

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> valueJorf = new Pair<>(EsIndexEnum.DATA_NEXT_JORF.name(), null);

      final Pair<String, IIdentifiable> valueLegi = new Pair<>(EsIndexEnum.DATA_NEXT_LEGI.name(), null);

      // To write the results back out ot flow file
      try {
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              String inJson = IOUtils.toString(in, StandardCharsets.UTF_8);
              TexteStructureVersion version = gson.fromJson(inJson, TexteStructureVersion.class);

              FlatTexteVersion flatTexteVersion = calculerFlatTexte(version.getTexte(),
                    version.getDateDebutVersion(), version.getDateFinVersion());

              FlatTexteVersionValidator.getInstance().validate(flatTexteVersion);

              if (version.getTexte().getOrigine().equals("JORF")) {
                  traceur.marqueObjetES(flatTexteVersion, flowFile);
                  valueJorf.setValue(flatTexteVersion);
              } else if (version.getTexte().getOrigine().equals("LEGI")) {
                  traceur.marqueObjetES(flatTexteVersion, flowFile);
                  valueLegi.setValue(flatTexteVersion);
              }
            }
        });

        if (valueJorf.getValue() != null) {
          addIndexationOrder(flowFile, EsIndexEnum.DATA_NEXT_JORF, valueJorf.getValue(), session);
            traceur.logMarqueurOut(this.getClass().getName(), flowFile);
            transferSuccessObject(session, flowFile, valueJorf);
        } else if (valueLegi.getValue() != null) {
            if(!activeOptim || !isHashAlreadyMatch(valueLegi.getValue(), flowFile, EsIndexEnum.DATA_NEXT_LEGI)) {
              addIndexationOrder(flowFile, EsIndexEnum.DATA_NEXT_LEGI, valueLegi.getValue(), session);
              // On force l'affichage de la trace même si on est pas en mode delta
              traceur.logMarqueurOutForcePourIG(this.getClass().getName(), flowFile);
              transferSuccessObject(session, flowFile, valueLegi);
            }else {
              // On supprime la session
              logger.debug("Le hash de la nouvelle request est identique à celui présent dans le stock, ce {} ne sera pas de nouveau indexé dans data_legi", valueLegi.getValue().getId());
              session.remove(flowFile);
            }
        }
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

  public FlatTexteVersion calculerFlatTexte(TexteStructure texteStructure, Date dateDebutVersion,
        Date dateFinVersion) {
      String idText = texteStructure.getId();
      Date dateDebutText = null;
      if ("LEGI".equals(texteStructure.getOrigine())) {
        Date derniereDateFinVersion = ReaderUtils
              .getDerniereDateFinFromStructureVersions(texteStructure.getVersions());
        for (StructureVersion version : texteStructure.getVersions()) {
            if (LegifranceDateUtils.isDateBeetweenExcludeEnd(dateDebutVersion,
                  version.getDateDebut(), version.getDateFin())
                  && (DateUtils.isSameDay(dateDebutVersion, derniereDateFinVersion)
                        || !DateUtils.isSameDay(dateDebutVersion, version.getDateFin()))
                  && !EtatJuridique.INITIALE.name().equals(version.getVersion())) {
              idText = version.getId();
            }

            if (!EtatJuridique.INITIALE.name().equals(version.getVersion())
                  && LegifranceDateUtils.nullIfNullValue(version.getDateDebut()) != null
                  && (dateDebutText == null || dateDebutText.after(version.getDateDebut()))) {
              dateDebutText = version.getDateDebut();
            }
        }
      }
      TexteSimple texte = ReaderUtils.getTexteFromStructureId(idText, rootDir, altPath);
      if (texte == null) {
        throw new BusinessException("Impossible de determiner la version du texte "
              + texteStructure.getCid() + " à  la date " + dateDebutVersion);
      }

      if (dateDebutText != null) {
        texte.setDateDebut(dateDebutText);
      }

      FlatTexteVersion flatTexte = new FlatTexteVersion(texte, dateDebutVersion);

      if (LegifranceDateUtils.isDateBeetween(dateDebutVersion, flatTexte.getDateDebut(),
            flatTexte.getDateFin())
            && !DateUtils.isSameDay(dateDebutVersion, flatTexte.getDateFin())) {
        flatTexte.setEtat(EtatJuridique.VIGUEUR.toString());
      }

      flatTexte.setDateDebutVersion(dateDebutVersion);
      flatTexte.setDateFinVersion(dateFinVersion);

      List<Conteneur> conteneurs = new ArrayList<>();
      boolean isLegi = "LEGI".equals(texteStructure.getOrigine());
      boolean isCode = "CODE".equals(texteStructure.getNature());
      if (isLegi) {
        extractExtraits(texteStructure, dateDebutVersion, conteneurs, flatTexte, isLegi, isCode);
      } else {
        extractExtraits(texteStructure, LegifranceDateUtils.getFirstValue(), conteneurs, flatTexte,
              isLegi, isCode);
      }

      flatTexte.getConteneurs().addAll(conteneurs);

      return flatTexte;
  }

  private void extractExtraits(TexteStructure texteStructure, Date date,
        List<Conteneur> conteneurs, FlatTexteVersion flatTexte, boolean isLegi, boolean isCode) {
      for (StructureLien lienTexte : texteStructure.getLiensTextes()) {
        lienTexteToExtraits(lienTexte, date, conteneurs, flatTexte, StringUtils.EMPTY,
              new ArrayList<String>(), new ArrayList<Long>(), new ArrayList<String>(),
              new ArrayList<String>(), isLegi, isCode);
      }

  }

  private void lienTexteToExtraits(StructureLien lienTexte, Date date, List<Conteneur> conteneurs,
        FlatTexteVersion flatTexte, String path, final List<String> pathTitle,
        final List<Long> pathOrder, final List<String> pathCid, final List<String> pathState,
        boolean isLegi, boolean isCode) {
      String newPath = path + "/" + lienTexte.getId();

      boolean currentSectionOrArticle = LegifranceDateUtils.isDateBeetween(date,
            lienTexte.getDateDebut(), lienTexte.getDateFin())
            && !DateUtils.isSameDay(date, lienTexte.getDateFin());
      boolean abolishedSectionOrArticle = EtatJuridique.getEnumFromString(lienTexte.getEtat())
            .equals(EtatJuridique.ABROGE)
            && (date.after(lienTexte.getDateFin())
                  || DateUtils.isSameDay(date, lienTexte.getDateFin()));

      if (currentSectionOrArticle || abolishedSectionOrArticle) {
        if (lienTexte instanceof StructureLienArticle) {
            // Mantis 10998
            // Dans le cas de LEGI, on dissocie articles (cherchables) et articles consultables.
            // Cela permet de garder la cohérence entre les extraits pertinents qui peuvent être
            // remonté et le texte remonté
            // --> on évite qu'un texte soit remonté à cause d'article non en vigueur qui ne peuvent
            // pas petre des extraits pertinents) et donc d'avoir un texte remonté sans extrait
            // pertinent
            // Pour les codes, data_legi n'est pas utilisé pour la consultation, on ne stocke donc
            // pas les articles utilisés uniquement en consultation
            if (LegifranceDateUtils.isDateBeetween(date, lienTexte.getDateDebut(),
                  lienTexte.getDateFin())
                  && !DateUtils.isSameDay(date, lienTexte.getDateFin())) {
              lienArticleToExtraitForceEnVigueur((StructureLienArticle) lienTexte, date,
                    conteneurs, newPath, flatTexte.getArticles(), pathTitle, pathOrder, pathCid,
                    pathState, flatTexte.getTitreLong());
            } else if (!isLegi) {
              lienArticleToExtrait((StructureLienArticle) lienTexte, date, conteneurs, newPath,
                    flatTexte.getArticles(), pathTitle, pathOrder, pathCid, pathState,
                    flatTexte.getTitreLong());
            } else if (!isCode) {
              lienArticleToExtrait((StructureLienArticle) lienTexte, date, conteneurs, newPath,
                    flatTexte.getArticlesConsultation(), pathTitle, pathOrder, pathCid, pathState,
                    flatTexte.getTitreLong());
            }
        } else if (lienTexte instanceof StructureLienSection) {
            lienSectionToExtrait((StructureLienSection) lienTexte, date, conteneurs, flatTexte,
                  newPath, pathTitle, pathOrder, pathCid, pathState, isLegi, isCode);
        } else {
            // NOP
        }
      }
  }

  private void lienSectionToExtrait(StructureLienSection lienTexte, Date date,
        List<Conteneur> conteneurs, FlatTexteVersion flatTexte, String path,
        final List<String> pathTitle, final List<Long> pathOrder, final List<String> pathCid,
        final List<String> pathState, boolean isLegi, boolean isCode) {

      List<StructureLien> lts = ReaderUtils.getLiensFromLienUrl(lienTexte.getUrl(), rootDir,
            altPath, useCache);
      for (StructureLien lt : lts) {
        List<String> currentPathTitle = new ArrayList<>();
        currentPathTitle.addAll(pathTitle);
        // Mantis 0011118
        // On force un titre non null pour que pathCid et pathTitle aient la meme taille
        // Nécessaire à l'autosuggestion des sections pour pouvoir aligner le titre de section
        // trouvé avec le bon identifiant technique
        currentPathTitle.add(!StringUtils.isBlank(lienTexte.getTitre()) ? lienTexte.getTitre()
              : StringUtils.EMPTY);

        List<Long> currentPathOrder = new ArrayList<>();
        currentPathOrder.addAll(pathOrder);
        Long ordre = lienTexte.getOrdre();
        if (ordre != null) {
            currentPathOrder.add(ordre);
        } else {
            logger.error("Ordre non trouvé pour le lien {}", lienTexte.getId());
        }

        List<String> currentPathCid = new ArrayList<>();
        currentPathCid.addAll(pathCid);
        String cid = lienTexte.getCid();
        if (StringUtils.isNotBlank(cid)) {
            currentPathCid.add(cid);
        } else {
            logger.error("Cid non trouvé pour le lien {}", lienTexte.getId());
        }

        List<String> currentPathState = new ArrayList<>();
        currentPathState.addAll(pathState);
        String state = lienTexte.getEtat();

        if (LegifranceDateUtils.isDateBeetween(date, lienTexte.getDateDebut(),
              lienTexte.getDateFin())
              && !DateUtils.isSameDay(date, lienTexte.getDateFin())) {
            state = EtatJuridique.VIGUEUR.toString();
        }

        if (StringUtils.isNotBlank(state)) {
            currentPathState.add(state);
        } else if (lienTexte.getId().startsWith("JORF")) {
            // On lit un texte JORF (pour lesquels l'etat des articles/sections est toujours vide)
            currentPathState.add(EtatJuridique.INITIALE.toString());
        } else {
            logger.warn("Etat non trouvé pour le lien {}", lienTexte.getId());
        }

        lienTexteToExtraits(lt, date, conteneurs, flatTexte, path, currentPathTitle,
              currentPathOrder, currentPathCid, currentPathState, isLegi, isCode);
      }
  }

  private void lienArticleToExtrait(StructureLienArticle lienArticle, Date date,
        List<Conteneur> conteneurs, String path, final List<FlatArticle> articles,
        final List<String> pathTitle, final List<Long> pathOrder, final List<String> pathCid,
        final List<String> pathState, String titreLongTexte) {
      FlatArticleVersion article = createFlatArticleVersion((StructureLienArticle) lienArticle,
            date, conteneurs, path, pathTitle, pathOrder, pathCid, pathState, titreLongTexte);
      if (article != null) {
        articles.add(article);
      }
  }

  private void lienArticleToExtraitForceEnVigueur(StructureLienArticle lienArticle, Date date,
        List<Conteneur> conteneurs, String path, final List<FlatArticle> articles,
        final List<String> pathTitle, final List<Long> pathOrder, final List<String> pathCid,
        final List<String> pathState, String titreLongTexte) {
      FlatArticleVersion article = createFlatArticleVersion((StructureLienArticle) lienArticle,
            date, conteneurs, path, pathTitle, pathOrder, pathCid, pathState, titreLongTexte);
      if (article != null) {
        article.setEtat(EtatJuridique.VIGUEUR.toString());
        articles.add(article);
      }
  }

  private FlatArticleVersion createFlatArticleVersion(StructureLienArticle lienArticle, Date date,
        List<Conteneur> conteneurs, String path, final List<String> pathTitle,
        final List<Long> pathOrder, final List<String> pathCid, final List<String> pathState,
        String titreLongTexte) {
      Article article = ReaderUtils.getArticleFromLienUrl(lienArticle.getUrl(), rootDir, altPath,
            useCache);
      if (article == null) {
        logger.warn("L'article n'a pas pu être lu correctement : {}", lienArticle.getUrl());
        return null;
      }
      for (Conteneur conteneur : article.getConteneurs()) {
        if (!conteneurs.stream().anyMatch(c -> c.getCid().equals(conteneur.getCid()))) {
            conteneurs.add(conteneur);
        }
      }
      FlatArticleVersion flatArticle = new FlatArticleVersion(article, date);
      flatArticle.setPath(path);
      flatArticle.getPathTitle().addAll(pathTitle);
      flatArticle.getPathOrder().addAll(pathOrder);
      flatArticle.getPathCid().addAll(pathCid);
      flatArticle.getPathState().addAll(pathState);
      flatArticle.setTitreLongTexte(titreLongTexte);
      return flatArticle;
  }

  private boolean isHashAlreadyMatch(IIdentifiable value, FlowFile flowfile, EsIndexEnum esIndexEnum){
      boolean isMatch=false;
      String id = value.getId();
      String newHash = "";
      String oldHash = "";

      try {
        newHash = (new DigestUtils("SHA3-256")).digestAsHex(gsonHash.toJson(value));
        logger.debug("Génération du hash de la requête json : {}={}", id, newHash);
        oldHash = getHash(id);

        if (StringUtils.isNotBlank(oldHash)) {
            if (!oldHash.equals(newHash)) {
              logger.debug("Le hash de la nouvelle request est différent, on stock le nouveau hash du texte");
              saveHash(id, newHash);
            } else {
              traceur.traceGenerale(isDeltaMode, "Ce texte: "+id+" [data_legi] ne sera pas envoyé vers ELK car son hash est identique à celui deja présent dans le stock",
                      "TRACE_INFO", false);
              addHashIndexationOrder(flowfile, EsIndexEnum.DATA_NEXT_LEGI, id);
              isMatch=true;
            }
        } else {
            logger.debug("Le hash n'est pas présent dans le stock des textes");
            saveHash(id, newHash);
        }
      }catch (Exception e){}

      return isMatch;
  }

  private String getHash(String id){
      Optional<String> hash = Optional.empty();
      String filePath = rootDirTempo + "/texte" + CustomFileReader.idToHashUrl(id, "hash");
      try(BufferedReader bf = Files.newBufferedReader(Paths.get(filePath))){
        hash = bf.lines().collect(Collectors.toList()).stream().findFirst();
      }catch(Exception e){}
      return hash.isPresent()?hash.get():null;
  }

  private void saveHash(String id, String hash){
      String filePath = null;
      Path output = null;
      try{
        filePath = rootDirTempo + "/texte" + CustomFileReader.idToHashUrl(id, "hash");
        output = Paths.get(filePath);
        if(output.toFile().getParentFile().exists()){
            Files.write(output, Collections.singleton(hash));
        }else {
            output.toFile().getParentFile().mkdirs();
            Files.write(output, Collections.singleton(hash));
        }
      } catch (Exception e){}
  }

  private ExclusionStrategy getExclusionStrategyForHash(List<String> listeFlux) {
      return new ExclusionStrategy() {

        @Override
        public boolean shouldSkipField(FieldAttributes f) {
            return (listeFlux.contains(f.getName()));
            //return (f.getName().equals("refInjection") || f.getName().equals("idTechInjection") || f.getName().equals("dateDerniereModif"));
        }

        @Override
        public boolean shouldSkipClass(Class<?> clazz) {
            return false;
        }
      };
  }

}
