package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.gouv.lf.commons.impl.model.sommaire.SommaireTexte;
import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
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

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.Pair;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.sommaire.ArticleSommaire;
import fr.gouv.lf.commons.impl.model.sommaire.SectionSommaire;
import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.commons.impl.model.structure.StructureLienArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLienSection;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.model.SectionXml;
import fr.gouv.lf.pipeline.injector.model.StructureVersion;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.injector.model.TexteStructureVersion;

public class TextSummaryProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(TextSummaryProcessor.class);

  public static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
        .name("ROOT_DIR").description("Root dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  public static final PropertyDescriptor ROOT_DIR_TEMPO = new PropertyDescriptor.Builder()
          .name("ROOT_DIR_TEMPO").description("Répertoire pour les fichiers temporaires des versions des LEGI")
          .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(false).build();

  public static final PropertyDescriptor ACTIVE_OPTIM = new PropertyDescriptor.Builder()
          .name("ACTIVE_OPTIM").description("Activer l'optimisation pour verfier le hash des versions des LEGI")
          .addValidator(StandardValidators.BOOLEAN_VALIDATOR).required(true).build();

  public static final PropertyDescriptor USE_CACHE = new PropertyDescriptor.Builder()
        .name("USE_CACHE").description("Use cache")
        .addValidator(StandardValidators.BOOLEAN_VALIDATOR).required(true).build();

  private String altPath = null;

  private boolean isDeltaMode = false;

  private Gson gsonHash = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping()
          .serializeSpecialFloatingPointValues().create();

  public static final String INDEX_DATE_PATTERN = "dd-MM-yyyy";

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
      properties.add(ROOT_DIR);
      properties.add(ROOT_DIR_TEMPO);
      properties.add(ACTIVE_OPTIM);
      properties.add(USE_CACHE);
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

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final Pair<String, IIdentifiable> valueLegi = new Pair<>(EsIndexEnum.DATA_NEXT_SOMMAIRE.name(),
            null);

      // To write the results back out ot flow file
      try {
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              String inJson = IOUtils.toString(in, StandardCharsets.UTF_8);
              TexteStructureVersion version = gson.fromJson(inJson, TexteStructureVersion.class);

              SommaireTexte sommaireTexte = calculerSommaire(version.getTexte(),
                    version.getDateDebutVersion(), version.getDateFinVersion());
              valueLegi.setValue(sommaireTexte);
            }
        });

        if (valueLegi.getValue() != null) {
            if(!activeOptim || !isHashAlreadyMatch(valueLegi.getValue(), flowFile, EsIndexEnum.DATA_NEXT_SOMMAIRE)) {
              addIndexationOrder(flowFile, EsIndexEnum.DATA_NEXT_SOMMAIRE, valueLegi.getValue(), session);
              transferSuccessObject(session, flowFile, valueLegi);
            }else {
              // On supprime la session
              logger.debug("Le hash de la nouvelle request est identique à celui présent dans le stock, ce {} ne sera pas de nouveau indexé dans data_sommaire", valueLegi.getValue().getId());
              session.remove(flowFile);
            }
        }
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

  /**
   * <b>Calcule le sommaire d'un texte</b> Pour cela on parcourt ses liens pour récupérer son
   * arborescence de section et d'articles
   *
   * @param texteStructure
   *           Structure XML du texte désérialisée
   * @param dateDebutVersion
   *           date de début de la version du texte calculée
   * @param dateFinVersion
   *           date de fin de la version du texte calculée
   * @return le sommaire du texte pour cette version
   */
  public SommaireTexte calculerSommaire(TexteStructure texteStructure, Date dateDebutVersion,
                                        Date dateFinVersion) {
      String idText = texteStructure.getId();
      Date dateDebutText = null;
      SimpleDateFormat dateFormatter = new SimpleDateFormat(INDEX_DATE_PATTERN);

      Date derniereDateFinVersion = ReaderUtils
            .getDerniereDateFinFromStructureVersions(texteStructure.getVersions());
      for (StructureVersion version : texteStructure.getVersions()) {
        if (LegifranceDateUtils.isDateBeetweenExcludeEnd(dateDebutVersion, version.getDateDebut(),
              version.getDateFin())
              && (LegifranceDateUtils.isSameDay(dateDebutVersion, derniereDateFinVersion)
                    || !LegifranceDateUtils.isSameDay(dateDebutVersion, version.getDateFin()))
              && !EtatJuridique.INITIALE.name().equals(version.getVersion())) {
            idText = version.getId();
        }

        if (!EtatJuridique.INITIALE.name().equals(version.getVersion())
              && LegifranceDateUtils.nullIfNullValue(version.getDateDebut()) != null
              && (dateDebutText == null || dateDebutText.after(version.getDateDebut()))) {
            dateDebutText = version.getDateDebut();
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

      SommaireTexte sommaireTexte = new SommaireTexte(texte, dateDebutVersion);

      if (LegifranceDateUtils.isDateBeetween(dateDebutVersion, texte.getDateDebut(),
            sommaireTexte.getDateFinVersion())
            && !LegifranceDateUtils.isSameDay(dateDebutVersion, texte.getDateFin())) {
        sommaireTexte.setEtat(EtatJuridique.VIGUEUR.toString());
      }

      sommaireTexte.setId(idText + "_" + dateFormatter.format(dateDebutVersion));
      sommaireTexte.setDateDebutVersion(dateDebutVersion);
      sommaireTexte.setDateFinVersion(dateFinVersion);

      extractExtraits(texteStructure, dateDebutVersion, sommaireTexte);
      return sommaireTexte;
  }

  /**
   * Parcourt les liens pour du texte pour les suivre et constuire l'arborescence des sections et
   * articles
   *
   * @param texteStructure
   *           Structure XML du texte désérialisée
   * @param date
   *           date de la version du texte
   * @param sommaireTexte
   *           sommaire de texte legi à compléter
   */
  private void extractExtraits(TexteStructure texteStructure, Date date,
        SommaireTexte sommaireTexte) {
      for (StructureLien lienTexte : texteStructure.getLiensTextes()) {
        lienTexteToExtraits(lienTexte, date, sommaireTexte.getArticles(),
              sommaireTexte.getSections());
      }
  }

  /**
   * Traite un lien en fonction de s'il s'agit d'une section ou d'un article afin de l'ajouter aux
   * sections ou aux articles de sa section parente
   *
   * @param lienTexte
   *           lien XML en cours de traitement
   * @param date
   *           date de la version du texte
   * @param articles
   *           liste des articles de la section en cours de traitement
   * @param sections
   *           liste des sous-sections de la section en cours de traitement
   */
  private void lienTexteToExtraits(StructureLien lienTexte, Date date,
        List<ArticleSommaire> articles, List<SectionSommaire> sections) {

      boolean currentSectionOrArticle = LegifranceDateUtils.isDateBeetween(date,
            lienTexte.getDateDebut(), lienTexte.getDateFin())
            && !LegifranceDateUtils.isSameDay(date, lienTexte.getDateFin());
      boolean abolishedSectionOrArticle = EtatJuridique.getEnumFromString(lienTexte.getEtat())
            .equals(EtatJuridique.ABROGE)
            && (date.after(lienTexte.getDateFin())
                  || LegifranceDateUtils.isSameDay(date, lienTexte.getDateFin()));

      if (currentSectionOrArticle || abolishedSectionOrArticle) {
        if (lienTexte instanceof StructureLienArticle) {
            lienArticleToExtrait((StructureLienArticle) lienTexte, date, articles);
        } else if (lienTexte instanceof StructureLienSection) {
            lienSectionToExtrait((StructureLienSection) lienTexte, date, sections);
        } else {
            // NO P
        }
      }
  }

  /**
   * Crée une section, l'ajoute à son parent et parcourt ses sous-sections et ses articles pour les
   * lui attacher
   *
   * @param lienTexte
   *           lien de section en cours de traitement
   * @param date
   *           date de la version du texte
   * @param sections
   *           liste des sections du parent
   */
  private void lienSectionToExtrait(StructureLienSection lienTexte, Date date,
        List<SectionSommaire> sections) {

    SectionXml xml = ReaderUtils.getSectionXMLFromUrl(lienTexte.getUrl(), rootDir, altPath, useCache);

      SectionSommaire newSection = createSection(lienTexte, date,xml.getCommentaire());
      sections.add(newSection);

      List<StructureLien> lts = ReaderUtils.getLiensFromLienUrl(xml,lienTexte.getUrl());
      for (StructureLien lt : lts) {
        if (LegifranceDateUtils.hasIntersection(
              new DatePeriod(lienTexte.getDateDebut(), lienTexte.getDateFin()),
              new DatePeriod(lt.getDateDebut(), lt.getDateFin()))) {
            lienTexteToExtraits(lt, date, newSection.getArticles(), newSection.getSections());
        }
      }
  }

  /**
   * Crée un article, l'ajoute à son parent
   *
   * @param lienArticle
   *           lien d'article en cours de traitement
   * @param date
   *           date de la version du texte
   * @param articles
   *           liste des articles du parent
   */
  private void lienArticleToExtrait(StructureLienArticle lienArticle, Date date,
        List<ArticleSommaire> articles) {
      createArticle(lienArticle, date).ifPresent(articles::add);
  }

  /**
   * Désérialise le XML de l'article afin de créer un article de sommaire
   *
   * @param lienArticle
   *           lien vers l'article à créer
   * @param date
   *           date de la version du texte
   * @return l'article de sommaire si le XML a été désérialisé correctement
   */
  private Optional<ArticleSommaire> createArticle(StructureLienArticle lienArticle, Date date) {
      Article article = ReaderUtils.getArticleFromLienUrl(lienArticle.getUrl(), rootDir, altPath,
            useCache);
      if (article == null) {
        logger.warn("L'article n'a pas pu être lu correctement : {}", lienArticle.getUrl());
        return Optional.empty();
      }
      ArticleSommaire articleSommaire = new ArticleSommaire();
      articleSommaire.setCid(article.getCid());
      articleSommaire.setEtat(chooseEtatForLienFromTextDate(article.getEtat(),
            article.getDateDebut(), article.getDateFin(), date));
      articleSommaire.setId(article.getId());
      articleSommaire.setNum(article.getNum());
      articleSommaire.setOrdre(article.getOrdre());
      return Optional.of(articleSommaire);
  }

  /**
   * Crée une section de sommaire depuis le lien lu dans le fichier XML
   *
   * @param lienTexte
   *           lien vers la section à créer
   * @param date
   *           date de la version du texte
   * @return la section de sommaire
   */
  private SectionSommaire createSection(StructureLienSection lienTexte, Date date, String commentaire) {
      SectionSommaire section = new SectionSommaire();
      section.setId(lienTexte.getId());
      section.setCid(lienTexte.getCid());
      section.setTitle(lienTexte.getTitre());
      section.setOrdre(lienTexte.getOrdre());
      section.setDateDebut(lienTexte.getDateDebut());
      section.setDateFin(lienTexte.getDateFin());
      section.setCommentaire(commentaire);
      section.setEtat(chooseEtatForLienFromTextDate(lienTexte.getEtat(), lienTexte.getDateDebut(),
            lienTexte.getDateFin(), date));
      return section;
  }

  /**
   * Force l'état d'une section ou d'un article à VIGUEUR si la date du texte est comprise dans la
   * plage entre sa date de début et sa date de fin
   *
   * @param lienEtat
   *           etat du lien lu dans les XML
   * @param lienDateDebut
   *           date de début du lien
   * @param lienDateFin
   *           date de fin du lien
   * @param texteDate
   *           date du texte
   * @return l'état en VIGUEUR forcé ou l'était d'origine
   */
  private String chooseEtatForLienFromTextDate(String lienEtat, Date lienDateDebut,
        Date lienDateFin, Date texteDate) {
      if (LegifranceDateUtils.isDateBeetween(texteDate, lienDateDebut, lienDateFin)
            && !LegifranceDateUtils.isSameDay(texteDate, lienDateFin)) {
        return EtatJuridique.VIGUEUR.toString();
      }
      return lienEtat;
  }

  private boolean isHashAlreadyMatch(IIdentifiable value, FlowFile flowFile, EsIndexEnum EsIndexEnum){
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
              logger.debug("Le hash de la nouvelle request est différent, on stock le nouveau hash de version");
              saveHash(id, newHash);
            } else {
              logger.debug("Ce texte: {} [{}] ne sera pas envoyé vers ELK car son hash est identique à celui deja présent dans le stock",id, EsIndexEnum.DATA_NEXT_SOMMAIRE);
              addHashIndexationOrder(flowFile, EsIndexEnum.DATA_NEXT_SOMMAIRE, id);
              isMatch=true;
            }
        } else {
            logger.debug("Le hash n'est pas présent dans le stock des versions");
            saveHash(id, newHash);
        }
      }catch (Exception e){}

      return isMatch;
  }

  private String getHash(String id){
      Optional<String> hash = Optional.empty();
      String filePath = null;
      try {
        filePath = rootDirTempo + "/sommaire" + CustomFileReader.idToHashUrl(id, "hash");

        try(BufferedReader bf = Files.newBufferedReader(Paths.get(filePath))){
            hash = bf.lines().collect(Collectors.toList()).stream().findFirst();
        }catch(Exception e){}

      }catch(Exception e){}
      return hash.isPresent()?hash.get():null;
  }

  private void saveHash(String id, String hash){
      String filePath = null;
      Path output = null;
      try{
        filePath = rootDirTempo + "/sommaire" + CustomFileReader.idToHashUrl(id, "hash");
        output = Paths.get(filePath);
        if(output.toFile().getParentFile().exists()){
            Files.write(output, Collections.singleton(hash));
        }else {
            output.toFile().getParentFile().mkdirs();
            Files.write(output, Collections.singleton(hash));
        }
      }catch (Exception e){}
  }

}
