package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.Relationship;
import org.apache.nifi.processor.io.InputStreamCallback;
import org.apache.nifi.processor.io.OutputStreamCallback;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.Conteneur;
import fr.gouv.lf.commons.impl.model.article.FlatArticle;
import fr.gouv.lf.commons.impl.model.article.SimpleArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.commons.impl.model.structure.StructureLienArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLienSection;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.pipeline.injector.core.reader.StructureReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.StructureTransformer;
import fr.gouv.lf.pipeline.injector.core.utils.CurrentUtils;
import fr.gouv.lf.pipeline.injector.core.utils.ReaderUtils;
import fr.gouv.lf.pipeline.injector.core.validator.FlatTexteValidator;
import fr.gouv.lf.pipeline.injector.model.ArticleXml;
import fr.gouv.lf.pipeline.injector.model.DatedEtatSection;
import fr.gouv.lf.pipeline.injector.model.EtatCourant;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.injector.model.article.ArticleVersionLienArticleXml;
import fr.gouv.lf.pipeline.injector.model.structure.StructureVersionLienTexteXml;

public class ReadComputedTextProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(ReadComputedTextProcessor.class);

  private CurrentUtils.Source source;
  private String altPath = null;

  public static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
        .name("ROOT_DIR").description("root dir")
        .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  public static final PropertyDescriptor SOURCE = new PropertyDescriptor.Builder().name("SOURCE")
        .description("Source type").allowableValues(CurrentUtils.Source.values()).required(true)
        .build();

  public static final Relationship IGNORE = new Relationship.Builder().name("IGNORE")
        .description("Ignore relationship").build();

  @Override
  public void init(final ProcessorInitializationContext context) {
      super.init(context);

      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.addAll(this.properties);
      properties.add(ROOT_DIR);
      properties.add(SOURCE);
      this.properties = Collections.unmodifiableList(properties);

      Set<Relationship> relationships = new HashSet<>();
      relationships.addAll(this.relationships);
      relationships.add(IGNORE);
      this.relationships = Collections.unmodifiableSet(relationships);
  }

  /**
   * Extrait le contenu d'un fichier "structure de texte"
   *
   * @param context
   * @param session
   * @throws Exception
   */
  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {
      FlowFile flowFile = session.get();
      traceur.logMarqueurIn(this.getClass().getName(), flowFile);
      if (flowFile == null) {
        return;
      }

      if (isModeDelta(flowFile)) {
        altPath = flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE);
      }

      rootDir = context.getProperty(ROOT_DIR).getValue();
      source = CurrentUtils.Source.valueOf(context.getProperty(SOURCE).getValue());

      TexteStructure texteStructure = new TexteStructure();
      Map<String, StructureVersionLienTexteXml> versionsByState = new HashMap<>();
      SimpleEntry<String, Integer> numberOfTexteVersion = new SimpleEntry<>("numberOfTexteVersion",
            0);

      final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);

      final fr.gouv.lf.commons.core.Pair<String, IIdentifiable> valueJorf = new fr.gouv.lf.commons.core.Pair<>(
            EsIndexEnum.DATA_NEXT_JORF_COMPUTED.name(), null);

      final fr.gouv.lf.commons.core.Pair<String, IIdentifiable> valueLegi = new fr.gouv.lf.commons.core.Pair<>(
            EsIndexEnum.DATA_NEXT_LEGI_COMPUTED.name(), null);

      try {
        // To write the results back out ot flow file
        session.read(flowFile, new InputStreamCallback() {

            @Override
            public void process(InputStream in) throws IOException {
              StructureReader reader = new StructureReader();
              StructureXml xml = reader.process(in);
              TexteStructure es = StructureTransformer.getInstance().transform(xml);

              texteStructure.setCid(es.getCid());
              texteStructure.setUrl(es.getUrl());
              texteStructure.setOrigine(es.getOrigine());
              texteStructure.getLiensTextes().addAll(es.getLiensTextes());
              texteStructure.setAncienId(es.getAncienId());

              versionsByState.putAll(CurrentUtils.getVersionsByState(xml, source));
              numberOfTexteVersion
                    .setValue(xml.getVersions() != null ? xml.getVersions().size() : 0);
            }
        });

        if (versionsByState.size() == 0) {
            traceur.logIgnore(this.getClass().getName(), flowFile);
            session.transfer(flowFile, IGNORE);
        } else {

            texteStructure.setId(CurrentUtils.extractVersionTexte(versionsByState));
            FlatTexte flatTexte = processVersion(texteStructure);

            if (versionsByState.size() > 1) {
              flatTexte.setDateDebut(CurrentUtils.extractStartDate(versionsByState));
            }

            FlatTexteValidator.getInstance().validate(flatTexte);

            if (flatTexte.getOrigine().equals("JORF")) {

              sendTexteOnly(session, flowFile, flatTexte);
              sendAllArticles(session, flowFile, flatTexte);
              traceur.marqueObjetES(flatTexte, flowFile);
              valueJorf.setValue(flatTexte);
              traceur.logMarqueurOut(this.getClass().getName(), flowFile);
              transferSuccessObject(session, flowFile, valueJorf, flatTexte.getCid());
            } else if (flatTexte.getOrigine().equals("LEGI")) {
              sendTexteOnly(session, flowFile, flatTexte);
              sendAllArticles(session, flowFile, flatTexte);
              traceur.marqueObjetES(flatTexte, flowFile);
              valueLegi.setValue(flatTexte);
              traceur.logMarqueurOut(this.getClass().getName(), flowFile);
              transferSuccessObject(session, flowFile, valueLegi, flatTexte.getCid());
            } else {
              traceur.logIgnore(this.getClass().getName(), flowFile);
              session.transfer(flowFile, IGNORE);
            }
        }
      } catch (Exception e) {
        logger.error("Erreur lors du traitement du fichier : " + fileName, e);
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);
      }
      session.commit();
  }

  public List<Pair<Date, Date>> processDate(TexteStructure texteStructure) {

      Set<Date> dates = extractDates(texteStructure.getLiensTextes());
      dates.add(LegifranceDateUtils.getNullValue());

      List<Pair<Date, Date>> pairs = new ArrayList<>();
      for (Date dateVersion : dates) {
        if (LegifranceDateUtils.getNullValue().equals(dateVersion)) {
            Date dateDebut = getDateDebut(dateVersion, dates);
            pairs.add(new ImmutablePair<>(dateDebut, dateVersion));
        } else {
            Date dateFin = getDateFin(dateVersion, dates);
            pairs.add(new ImmutablePair<>(dateVersion, dateFin));
        }
      }

      return pairs;

  }

  public Date getDateDebut(Date dateFin, Set<Date> dates) {
      Date dateDebut = LegifranceDateUtils.asDate("1970-01-01");
      for (Date date : dates) {
        if (LegifranceDateUtils.isDateBeetween(date, dateDebut, dateFin)
              && !LegifranceDateUtils.isSameDay(date, dateFin)) {
            dateDebut = date;
        }
      }
      return dateDebut;
  }

  public Date getDateFin(Date dateDebut, Set<Date> dates) {
      Date dateFin = LegifranceDateUtils.getNullValue();
      for (Date date : dates) {
        if (LegifranceDateUtils.isDateBeetween(date, dateDebut, dateFin)
              && !LegifranceDateUtils.isSameDay(date, dateDebut)) {
            dateFin = date;
        }
      }
      return dateFin;
  }

  public FlatTexte processVersion(TexteStructure texteStructure) {
      return calculerFlatTexte(texteStructure);

  }

  private Set<Date> extractDates(List<StructureLien> liensTextes) {
      Set<Date> dates = new HashSet<>();

      liensTextes.stream().forEach(lt -> ajouterDates(dates, lt.getDateDebut(), lt.getDateFin()));
      liensTextes.stream().filter(lt -> lt instanceof StructureLienSection)
            .forEach(lt -> dates.addAll(extractDates(
                  ReaderUtils.getLiensFromLienUrl(lt.getUrl(), rootDir, altPath, useCache))));

      return dates;
  }

  private void ajouterDates(Set<Date> dates, Date dateDebut, Date dateFin) {
      boolean ajouterDateDebut = true;
      boolean ajouterDateFin = true;

      // Check
      if (LegifranceDateUtils.isSameDay(LegifranceDateUtils.getNullValue(), dateDebut)) {
        ajouterDateDebut = false;
      }
      if (LegifranceDateUtils.isSameDay(LegifranceDateUtils.getNullValue(), dateFin)) {
        ajouterDateFin = false;
      }
      if (dateFin.before(dateDebut)) {
        ajouterDateFin = false;
      }

      // Add
      if (ajouterDateDebut) {
        dates.add(dateDebut);
      }
      if (ajouterDateFin) {
        dates.add(dateFin);
      }
  }

  private FlatTexte calculerFlatTexte(TexteStructure texteStructure) {
      TexteSimple texte = ReaderUtils.getTexteFromStructureId(texteStructure.getId(), rootDir,
            altPath);
      texte.setAncienId(texteStructure.getAncienId());
      FlatTexte flatTexte = new FlatTexte(texte);

      List<Conteneur> conteneurs = new ArrayList<>();
      flatTexte.getArticles()
            .addAll(extractExtraits(texteStructure, conteneurs, flatTexte.getTitreLong()).values());

      flatTexte.getConteneurs().addAll(conteneurs);

      return flatTexte;
  }

  private Map<String, FlatArticle> extractExtraits(TexteStructure texteStructure,
        List<Conteneur> conteneurs, String titreLongTexte) {
      Map<String, FlatArticle> articles = new HashMap<>();

      List<StructureLienSection> liensSections = texteStructure.getLiensSections();
      extractExtraitsSections(liensSections, conteneurs, articles, StringUtils.EMPTY,
            new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
            titreLongTexte);

      List<StructureLienArticle> liensArticles = texteStructure.getLiensArticles();
      extractExtraitsArticles(liensArticles, conteneurs, articles, StringUtils.EMPTY,
            new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
            titreLongTexte);

      return articles;
  }

  private void extractExtraitsSections(List<StructureLienSection> liensSections,
        List<Conteneur> conteneurs, Map<String, FlatArticle> articles, String path,
        final List<String> pathTitle, final List<Long> pathOrder, final List<String> pathCid,
        final List<String> pathState, String titreLongTexte) {
      List<StructureLienSection> liensATraiter = filterLiensSectionToProcess(liensSections);
      for (StructureLienSection lienSection : liensATraiter) {
        String newPath = path + File.separator + lienSection.getId();
        lienSectionToExtrait(lienSection, conteneurs, articles, newPath, pathTitle, pathOrder,
              pathCid, pathState, titreLongTexte);
      }
  }

  private void extractExtraitsArticles(List<StructureLienArticle> liensArticles,
        List<Conteneur> conteneurs, Map<String, FlatArticle> articles, String path,
        final List<String> pathTitle, final List<Long> pathOrder, final List<String> pathCid,
        final List<String> pathState, String titreLongTexte) {
      for (StructureLienArticle lienArticle : liensArticles) {
        String newPath = path + File.separator + lienArticle.getId();
        lienArticleToExtrait((StructureLienArticle) lienArticle, conteneurs, articles, newPath,
              pathTitle, pathOrder, pathCid, pathState, titreLongTexte);
      }
  }

  private void extractExtraits(List<StructureLien> lienTextes, List<Conteneur> conteneurs,
        Map<String, FlatArticle> articles, String path, final List<String> pathTitle,
        final List<Long> pathOrder, final List<String> pathCid, final List<String> pathState,
        String titreLongTexte) {

      Predicate<? super StructureLien> isLienSection = lien -> lien instanceof StructureLienSection;
      List<StructureLienSection> liensSections = lienTextes.stream().filter(isLienSection)
            .map(lien -> (StructureLienSection) lien).collect(Collectors.toList());
      extractExtraitsSections(liensSections, conteneurs, articles, path, pathTitle, pathOrder,
            pathCid, pathState, titreLongTexte);

      Predicate<? super StructureLien> isLienArticle = lien -> lien instanceof StructureLienArticle;
      List<StructureLienArticle> liensArticles = lienTextes.stream().filter(isLienArticle)
            .map(lien -> (StructureLienArticle) lien).collect(Collectors.toList());
      extractExtraitsArticles(liensArticles, conteneurs, articles, path, pathTitle, pathOrder,
            pathCid, pathState, titreLongTexte);
  }

  private List<StructureLienSection> filterLiensSectionToProcess(
        List<StructureLienSection> liensSections) {
      Map<String, DatedEtatSection> mostCurrentVersionByCid = computeMostCurrentVersionByCid(
            liensSections);
      List<StructureLienSection> liensATraiter = new ArrayList<>();
      for (StructureLienSection lienSection : liensSections) {
        DatedEtatSection etat = getEtatSection(lienSection);
        DatedEtatSection etatATraiter = mostCurrentVersionByCid.get(lienSection.getCid());
        if (etat.equals(etatATraiter)) {
            liensATraiter.add(lienSection);
        }
      }
      return liensATraiter;
  }

  private Map<String, DatedEtatSection> computeMostCurrentVersionByCid(
        List<StructureLienSection> liensSections) {
      Map<String, DatedEtatSection> mostCurrentVersionByCid = new HashMap<>();
      for (StructureLienSection lienSection : liensSections) {
        DatedEtatSection etat = getEtatSection(lienSection);
        if (etat.isValid()) {
            String cid = lienSection.getCid();
            changeEntryIfMoreCurrent(cid, etat, mostCurrentVersionByCid);
        }
      }
      return mostCurrentVersionByCid;
  }

  private void changeEntryIfMoreCurrent(String cid, DatedEtatSection etat,
        Map<String, DatedEtatSection> mostCurrentVersionByCid) {
      if (!mostCurrentVersionByCid.containsKey(cid)) {
        mostCurrentVersionByCid.put(cid, etat);
      } else {
        DatedEtatSection etatStocke = mostCurrentVersionByCid.get(cid);
        if (etat.isMoreCurrentThan(etatStocke)) {
            mostCurrentVersionByCid.remove(cid);
            mostCurrentVersionByCid.put(cid, etat);
        }
      }
  }

  private DatedEtatSection getEtatSection(StructureLienSection lienSection) {
      String etatTxt = lienSection.getEtat();
      EtatCourant etatJuridiqueSection = null;
      try {
        etatJuridiqueSection = EtatCourant.toEtatSection(etatTxt);
      } catch (IllegalArgumentException ex) {
        throw new TechnicalException(
              "Impossible de récupérer l'état du lien suivant : id = " + lienSection.getId(), ex);
      }
      return new DatedEtatSection(etatJuridiqueSection, lienSection.getDateDebut());
  }

  private void lienSectionToExtrait(StructureLienSection lienTexte, List<Conteneur> conteneurs,
        Map<String, FlatArticle> articles, String path, final List<String> pathTitle,
        final List<Long> pathOrder, final List<String> pathCid, final List<String> pathState,
        String titreLongTexte) {

      List<StructureLien> lts = ReaderUtils.getLiensFromLienUrl(lienTexte.getUrl(), rootDir,
            altPath, useCache);
      List<String> currentPathTitle = new ArrayList<>();
      currentPathTitle.addAll(pathTitle);
      currentPathTitle.add(lienTexte.getTitre());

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
      if (StringUtils.isNotBlank(state)) {
        currentPathState.add(state);
      } else if (lienTexte.getId().startsWith("JORF")) {
        // On lit un texte JORF (pour lesquels l'etat des articles/sections est toujours vide)
        currentPathState.add(EtatJuridique.INITIALE.toString());
      } else {
        logger.warn("Etat non trouvé pour le lien {}", lienTexte.getId());
      }

      extractExtraits(lts, conteneurs, articles, path, currentPathTitle, currentPathOrder,
            currentPathCid, currentPathState, titreLongTexte);
  }

  private void lienArticleToExtrait(StructureLienArticle lienTexte, List<Conteneur> conteneurs,
        Map<String, FlatArticle> articles, String path, final List<String> pathTitle,
        final List<Long> pathOrder, final List<String> pathCid, final List<String> pathState,
        String titreLongTexte) {

      ArticleXml xmlArticleForCompute = ReaderUtils.getArticleXMLFromUrl(lienTexte.getUrl(),
            rootDir, altPath, useCache);
      if (xmlArticleForCompute == null) {
        logger.warn("L'article n'a pas pu être lu correctement : {}", lienTexte.getUrl());
        return;
      }

      Map<String, ArticleVersionLienArticleXml> versionsByState = CurrentUtils
            .getVersionsByState(xmlArticleForCompute, source);
      for (ArticleVersionLienArticleXml lienArticle : versionsByState.values()) {
        if (articles.get(lienArticle.getId()) != null) {
            return;
        }
      }
      if (versionsByState.size() == 0) {
        return;
      }
      String idCurrent = CurrentUtils.extractVersionArticle(versionsByState);
      if (idCurrent == null) {
        logger.info(
              "La version current de l'article est ABROGE, on l'ignore : " + lienTexte.getUrl());
        return;
      }
      if (StringUtils.isBlank(idCurrent)) {
        logger.warn(
              "Impossible de déterminer la version current pour l'article " + lienTexte.getUrl());
        return;
      }
      Article article = ReaderUtils.getArticleFromLienId(idCurrent, rootDir, altPath, useCache);
      if (article == null) {
        logger.warn("L'article n'a pas pu être lu correctement : {}", idCurrent);
        return;
      }

      // on ne traite pas les articles modificateurs
      if (ReaderUtils.ENTIEREMENT_MODIF.equals(article.getType())) {
        return;
      }

      for (Conteneur conteneur : article.getConteneurs()) {
        if (!conteneurs.stream().anyMatch(c -> c.getCid().equals(conteneur.getCid()))) {
            conteneurs.add(conteneur);
        }
      }

      FlatArticle flatArticle = new FlatArticle(article);

      flatArticle.setTitreLongTexte(titreLongTexte);
      flatArticle.setPath(path);
      flatArticle.getPathTitle().addAll(pathTitle);
      flatArticle.getPathOrder().addAll(pathOrder);
      flatArticle.getPathCid().addAll(pathCid);
      flatArticle.getPathState().addAll(pathState);

      articles.put(flatArticle.getId(), flatArticle);
  }

  private void sendTexteOnly(ProcessSession session, FlowFile originalFlowFile, FlatTexte texte) {
      FlowFile flowFile = session.create(originalFlowFile);
      FlatTexte copy = new FlatTexte(texte);

      copy.setId(copy.getId());
      copy.setArticles(null);
      session.putAttribute(flowFile, INDEX_TYPE_ATTRIBUTE,
            EsIndexEnum.DATA_NEXT_TEXT_ONLY_COMPUTED.name());
      String idElastic = copy.getId();
      if (StringUtils.isNotBlank(copy.getCid())) {
        idElastic = copy.getCid();
      }
      session.putAttribute(flowFile, ID_ATTRIBUTE, idElastic);
      String enrichissement = traceur.enrichieSurBifuraction(idElastic, originalFlowFile, flowFile,
            session, this.getClass().getName());
      traceur.marqueObjetES(copy, enrichissement);
      String json = gson.toJson(copy);

      session.write(flowFile, new OutputStreamCallback() {
        @Override
        public void process(OutputStream out) throws IOException {
            out.write(json.getBytes());
            out.flush();
        }
      });
      session.transfer(flowFile, SUCCESS);

  }

  private void sendAllArticles(ProcessSession session, FlowFile originalFlowFile,
        FlatTexte texte) {

      if (texte.getArticles() != null) {
        for (FlatArticle article : texte.getArticles()) {
            FlowFile flowFile = session.create(originalFlowFile);

            SimpleArticle copy = retrieveArticle(article.getId(), texte.getCid(), texte.getId());
            copy.setId(copy.getId());

            session.putAttribute(flowFile, INDEX_TYPE_ATTRIBUTE,
                  EsIndexEnum.DATA_NEXT_ARTICLE_COMPUTED.name());
            String idElastic = copy.getId();
            if (StringUtils.isNotBlank(copy.getCid())) {
              idElastic = copy.getCid();
            }
            session.putAttribute(flowFile, ID_ATTRIBUTE, idElastic);
            String enrichissement = traceur.enrichieSurBifuraction(idElastic, originalFlowFile,
                  flowFile, session, this.getClass().getName());
            traceur.marqueObjetES(copy, enrichissement);
            String json = gson.toJson(copy);

            session.write(flowFile, new OutputStreamCallback() {
              @Override
              public void process(OutputStream out) throws IOException {
                  out.write(json.getBytes());
                  out.flush();
              }
            });
            session.transfer(flowFile, SUCCESS);
        }
      }
  }

  private Article retrieveArticle(String idArticle, String cidText, String idText) {
      Article simpleArticle = ReaderUtils.getArticleFromLienId(idArticle, rootDir, altPath,
            useCache);
      simpleArticle.setCidTexte(cidText);
      simpleArticle.setIdTexte(idText);

      return simpleArticle;

  }

}
