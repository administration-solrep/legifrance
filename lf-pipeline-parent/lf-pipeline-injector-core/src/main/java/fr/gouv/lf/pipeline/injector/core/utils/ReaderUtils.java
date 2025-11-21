package fr.gouv.lf.pipeline.injector.core.utils;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import fr.gouv.lf.pipeline.injector.core.reader.nomenclature.NomenclatureReader;
import fr.gouv.lf.pipeline.injector.model.nomenclature.NomenclatureXml;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.accord.Accord;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.SimpleArticle;
import fr.gouv.lf.commons.impl.model.circulaire.Circulaire;
import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.commons.impl.model.structure.StructureLienArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLienSection;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.pipeline.injector.core.reader.ArticleReader;
import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;
import fr.gouv.lf.pipeline.injector.core.reader.DebatReader;
import fr.gouv.lf.pipeline.injector.core.reader.DossierLegislatifReader;
import fr.gouv.lf.pipeline.injector.core.reader.SectionReader;
import fr.gouv.lf.pipeline.injector.core.reader.StructureReader;
import fr.gouv.lf.pipeline.injector.core.reader.TexteReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.ArticleTransformer;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.DossierLegislatifTransformer;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.ModifiedSectionTransformer;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.SectionTransformer;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.StructureTransformer;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.TexteTransformer;
import fr.gouv.lf.pipeline.injector.core.tools.FileTools;
import fr.gouv.lf.pipeline.injector.core.tools.XmlTools;
import fr.gouv.lf.pipeline.injector.model.ArticleXml;
import fr.gouv.lf.pipeline.injector.model.ModifiedSectionLinks;
import fr.gouv.lf.pipeline.injector.model.SectionXml;
import fr.gouv.lf.pipeline.injector.model.StructureVersion;
import fr.gouv.lf.pipeline.injector.model.StructureXml;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.injector.model.TexteXml;
import fr.gouv.lf.pipeline.injector.model.debat.DebatXml;
import fr.gouv.lf.pipeline.injector.model.dl.DossierLegislatifXml;
import fr.gouv.lf.pipeline.nifi.injectore.core.cache.CacheManager;
import fr.gouv.lf.pipeline.nifi.injectore.core.cache.CachedObject;

public class ReaderUtils {
  private static Logger logger = LoggerFactory.getLogger(ReaderUtils.class);

  private static final int MINUTES_TO_LIVE = 5;
  public static final String TEXTE_VERSION = "/texte/version";
  public static final String TEXTE_STRUCT = "/texte/struct";
  public static final String ARTICLE = "/article";
  public static final String SECTION_TA = "/section_ta";
  public static final String NOMENCLATURE = "/nomenclature";
  public static final String DOSSIERS_LEGISLATIFS = "/dossiers_legislatifs";

  public static final String ENTIEREMENT_MODIF = "ENTIEREMENT_MODIF";

  private ReaderUtils() {
      // NOP
  }

  // Texte
  public static TexteSimple getTexteFromStructureId(String id, String rootDir, String altPath) {
      TexteXml xml = getTexteXMLFromId(id, rootDir, altPath);
      TexteSimple texteSimple = TexteTransformer.getInstance().transform(xml);

      List<DossierLegislatif> listeToDelete = new ArrayList<>();

      texteSimple.getDossiersLegislatifs().stream().forEach(dl -> {
        DossierLegislatif dlFromXml = ReaderUtils.getDossierLegislatif(dl.getId(), rootDir);
        if (dlFromXml != null) {
            dl.setTitre(dlFromXml.getTitre());
            dl.setDateDerniereModification(dlFromXml.getDateDerniereModification());
            dl.setEcheancier(dlFromXml.getEcheancier());
        } else {
            listeToDelete.add(dl);
        }
      });

      // Suppression des dossiers legislatifs que nous n'avons pas trouvé
      texteSimple.getDossiersLegislatifs().removeAll(listeToDelete);

      return texteSimple;
  }

  public static TexteXml getTexteXMLFromId(String id, String rootDir, String altPath) {
      TexteReader reader = new TexteReader();
      String filePath = getFilePath(altPath, rootDir, TEXTE_VERSION + CustomFileReader.idToUrl(id));

      return readWithoutCache(filePath, reader);
  }

  // Structure
  public static TexteStructure getStructureFromLienId(String id, String rootDir, String altPath) {
      StructureXml xml = getStructureXMLFromId(id, rootDir, altPath);
      return StructureTransformer.getInstance().transform(xml);
  }

  public static StructureXml getStructureXMLFromId(String id, String rootDir, String altPath) {
      StructureReader reader = new StructureReader();
      String filePath = getFilePath(altPath, rootDir, TEXTE_STRUCT + CustomFileReader.idToUrl(id));

      return readWithoutCache(filePath, reader);
  }

  public static StructureXml getStructureXMLFromUrl(String url, String rootDir, String altPath) {
      StructureReader reader = new StructureReader();
      String filePath = getFilePath(altPath, rootDir, TEXTE_STRUCT + url);

      return readWithoutCache(filePath, reader);
  }

  // Article
  public static Article getArticleFromLienId(String id, String rootDir, String altPath,
        boolean useCache) {
      ArticleXml xmlArticle = getArticleXMLFromId(id, rootDir, altPath, useCache);
      return ArticleTransformer.getInstance().transform(xmlArticle);
  }

  public static Article getArticleFromLienUrl(String url, String rootDir, String altPath,
        boolean useCache) {
      ArticleXml xmlArticle = getArticleXMLFromUrl(url, rootDir, altPath, useCache);
      return ArticleTransformer.getInstance().transform(xmlArticle);
  }

  public static Article getArticleFromArticleXml(ArticleXml xmlArticle) {
      return ArticleTransformer.getInstance().transform(xmlArticle);
  }

  public static ArticleXml getArticleXMLFromId(String id, String rootDir, String altPath,
        boolean useCache) {
      ArticleReader reader = new ArticleReader();
      String filePath = getFilePath(altPath, rootDir, ARTICLE + CustomFileReader.idToUrl(id));

      return read(filePath, reader, useCache);
  }

  public static ArticleXml getArticleXMLFromUrl(String url, String rootDir, String altPath,
        boolean useCache) {
      ArticleReader reader = new ArticleReader();
      String filePath = getFilePath(altPath, rootDir, ARTICLE + url);

      return read(filePath, reader, useCache);
  }

  public static List<StructureLien> getLiensFromLienUrl(String url, String rootDir, String altPath,
        boolean useCache) {
      return getLiensFromLienUrl(url, null, rootDir, altPath, useCache);
  }

  public static List<StructureLien> getLiensFromLienUrl(SectionXml xml,String url) {
        return getLiensFromLienUrl(xml, url, null);
  }

  // Section
  public static List<StructureLien> getLiensFromLienUrl(String url, List<SectionXml> listeSections,
        String rootDir, String altPath, boolean useCache) {
      SectionXml xml = getSectionXMLFromUrl(url, rootDir, altPath, useCache);
      return getLiensFromLienUrl(xml, url, listeSections);
  }


  public static List<StructureLien> getLiensFromLienUrl(SectionXml xml,String url, List<SectionXml> listeSections) {
    if (xml != null) {
      xml.setId(getIdSectionFromChemin(url));
    }
    if (listeSections != null) {
      listeSections.add(xml);
    }
    return SectionTransformer.getInstance().transformLiens(xml);
  }

  public static ModifiedSectionLinks getModifiedSectionLinksFromLinkUrl(String url, String rootDir,
        String altPath, boolean useCache) {
      SectionXml xml = getSectionXMLFromUrl(url, rootDir, altPath, useCache);
      return ModifiedSectionTransformer.getInstance().transform(xml);
  }

  public static SectionXml getSectionXMLFromId(String id, String rootDir, String altPath,
        boolean useCache) {
      SectionReader reader = new SectionReader();
      String filePath = getFilePath(altPath, rootDir, SECTION_TA + CustomFileReader.idToUrl(id));

      return read(filePath, reader, useCache);
  }

  public static SectionXml getSectionXMLFromUrl(String url, String rootDir, String altPath,
        boolean useCache) {
      SectionReader reader = new SectionReader();
      String filePath = getFilePath(altPath, rootDir, SECTION_TA + url);

      return read(filePath, reader, useCache);
  }

  public static NomenclatureXml getNomenclatureXMLFromId(String id, String rootDir, String altPath, boolean useCache) {
      NomenclatureReader reader = new NomenclatureReader();
      String type = id.startsWith("JURI")?"/judi":"/admin";
      String filePath = getFilePath(altPath, rootDir, NOMENCLATURE + type + CustomFileReader.idToUrl(id));

      return read(filePath, reader, useCache);
  }

  private static <T> T read(String filePath, CustomFileReader<T> reader, boolean useCache) {
      if (useCache) {
        return readWithCache(filePath, reader);
      } else {
        return readWithoutCache(filePath, reader);
      }
  }

  private static <T> T readWithCache(String filePath, CustomFileReader<T> reader) {
      CachedObject o = (CachedObject) CacheManager.getInstance().getCache(filePath);
      if (o == null) {
        T xml = reader.process(filePath);
        o = new CachedObject(xml, filePath, MINUTES_TO_LIVE);
        CacheManager.getInstance().putCache(o);
      }
      return (T) o.getObject();
  }

  private static <T> T readWithoutCache(String filePath, CustomFileReader<T> reader) {
      return reader.process(filePath);
  }

  /**
   * * Retourne l'ID de la section contenu dans le chemin du fichier
   *
   * @param chemin
   * @return
   */
  private static String getIdSectionFromChemin(String chemin) {
      String cheminSansExtension = chemin.split("\\.")[0];
      return cheminSansExtension.substring(cheminSansExtension.length() - 20);
  }

  public static Map<String, SimpleArticle> extractArticles(TexteStructure texteStructure,
        String rootDir, String altPath, boolean useCache) {
      return extractArticles(texteStructure, null, rootDir, altPath, useCache);
  }

  public static Map<String, SimpleArticle> extractArticles(TexteStructure texteStructure,
        List<SectionXml> listeSections, String rootDir, String altPath, boolean useCache) {
      return extractArticlesEtParametreEntierModif(texteStructure, listeSections, rootDir, altPath,
            useCache, false);
  }

  public static Map<String, SimpleArticle> extractArticlesEtParametreEntierModif(
        TexteStructure texteStructure, List<SectionXml> listeSections, String rootDir,
        String altPath, boolean useCache, boolean conserverEntierementModif) {
      Map<String, SimpleArticle> articles = new HashMap<>();
      Set<String> sections = new HashSet<>();

      for (StructureLien lienTexte : texteStructure.getLiensTextes()) {
        logger.info("Lien texte:"+ lienTexte);
        lienTexteToExtraits(lienTexte, articles, sections, StringUtils.EMPTY,
              new ArrayList<String>(), listeSections, rootDir, altPath, useCache,
              conserverEntierementModif);
      }

      return articles;
  }

  private static void lienTexteToExtraits(StructureLien lt, Map<String, SimpleArticle> articles,
        Set<String> sections, String path, final List<String> pathTitle,
        List<SectionXml> listeSections, String rootDir, String altPath, boolean useCache,
        boolean conserverEntierementModif) {

      String newPath = path + File.separator + lt.getId();

      if (lt instanceof StructureLienArticle) {
        lienArticleToExtraitEtParametreEntierModif((StructureLienArticle) lt, articles, rootDir,
              altPath, useCache, conserverEntierementModif);
      } else if (lt instanceof StructureLienSection) {
        lienSectionToExtrait((StructureLienSection) lt, articles, sections, newPath, pathTitle,
              listeSections, rootDir, altPath, useCache, conserverEntierementModif);
      } else {
        // NOP
      }
  }

  private static void lienArticleToExtraitEtParametreEntierModif(StructureLienArticle lt,
        Map<String, SimpleArticle> articles, String rootDir, String altPath, boolean useCache,
        boolean conserverEntierementModif) {

      if (articles.get(lt.getId()) != null) {
        return;
      }

      SimpleArticle simpleArticle = getArticleFromLienUrl(lt.getUrl(), rootDir, altPath, useCache);
      if (simpleArticle == null) {
        logger.warn("L'article n'a pas pu être lu correctement : {}", lt.getUrl());
        return;
      }

      // on ne traite pas les articles modificateurs
      if ((!conserverEntierementModif) && (ENTIEREMENT_MODIF.equals(simpleArticle.getType()))) {
        return;
      }
      articles.put(simpleArticle.getId(), simpleArticle);

  }

  private static void lienSectionToExtrait(StructureLienSection lienSection,
        Map<String, SimpleArticle> articles, Set<String> sections, String path,
        final List<String> pathTitle, List<SectionXml> listeSections, String rootDir,
        String altPath, boolean useCache, boolean conserverEntierementModif) {

      if (sections.contains(lienSection.getId())) {
        return;
      } else {
        sections.add(lienSection.getId());
      }

      List<StructureLien> lts = getLiensFromLienUrl(lienSection.getUrl(), listeSections, rootDir,
            altPath, useCache);
      for (StructureLien lt : lts) {
        List<String> currentPathTitle = new ArrayList<>();
        currentPathTitle.addAll(pathTitle);
        currentPathTitle.add(lienSection.getTitre());

        lienTexteToExtraits(lt, articles, sections, path, currentPathTitle, listeSections, rootDir,
              altPath, useCache, conserverEntierementModif);
      }
  }

  /**
   * Return the attachmentUrl of the accord
   *
   * @param accord
   * @param rootDir
   * @param altPath
   * @return
   */
  public static String getAccordAttachmentUrl(Accord accord, String rootDir, String altPath) {
      String attachmentUrl = null;
      if (accord != null && accord.getAttachementUrl() != null
            && !"".equals(accord.getAttachementUrl())) {
        attachmentUrl = getFilePath(altPath, rootDir, accord.getAttachementUrl());
      }

      return attachmentUrl;
  }

  /**
   * Read the content of the debat file
   *
   * @param filepath
   *           path to the file to read
   * @return the read data
   */
  public static DebatXml getDebatXmlFromUrl(String filepath) {
      DebatXml debatXml = null;
      DebatReader debatReader = new DebatReader();
      debatXml = debatReader.process(filepath);

      return debatXml;
  }

  /**
   * Return the attachmentUrl of the debat
   *
   * @param filepath
   *           sub-path to the file
   * @param rootDir
   * @param altPath
   * @return
   */
  public static String getDebatAttachmentUrl(Debat debat, String rootDir, String altPath) {
      String attachmentStockUrl = rootDir + File.separator + XmlTools.calculateDebatFilepath(
            debat.getDateParution(), debat.getTypeAssemblee(), debat.getAttachmentUrl());
      String attachmentOriginUrl = altPath + File.separator
            + XmlTools.calculateDebatOriginFilepath(debat.getDateParution(),
                  debat.getTypeAssemblee(), debat.getNumeroParution(), debat.getAnneeParution(),
                  debat.getAttachmentUrl());
      File attachmentFile = FileTools.findFile(attachmentOriginUrl, attachmentStockUrl);

      if (attachmentFile != null) {
        return attachmentFile.getAbsolutePath();
      }

      return null;
  }

  public static DossierLegislatif getDossierLegislatif(String id, String rootDir) {
      DossierLegislatifReader reader = new DossierLegislatifReader();
      try {
        String filePath = getFilePath("", rootDir,
              DOSSIERS_LEGISLATIFS + CustomFileReader.idToUrl(id));
        DossierLegislatifXml dlxml = readWithCache(filePath, reader);
        return DossierLegislatifTransformer.getInstance().transform(dlxml);
      } catch (TechnicalException e) {
        logger.warn("Erreur lors de la récupération du dossier legislatif id:" + id + " ", e);
        return null;
      }

  }

  /**
   * Return the attachmentUrl for the circulaire
   *
   * @param circulaire
   * @param rootDir
   * @param altPath
   * @return
   */
  public static String getCirculaireAttachmentUrl(Circulaire circulaire, String rootDir,
        String altPath) {
      String attachmentUrl = null;
      if (circulaire != null && circulaire.getAttachmentUrl() != null
            && !"".equals(circulaire.getAttachmentUrl())) {
        attachmentUrl = getFilePath(altPath, rootDir, circulaire.getAttachmentUrl());
      }

      return attachmentUrl;
  }

  /**
   * Return firstPrefix + sufix if exists, secondPrefix + sufix otherwise
   *
   * @param firstPrefix
   * @param secondPrefix
   * @param sufix
   * @return
   */
  private static String getFilePath(String firstPrefix, String secondPrefix, String sufix) {
      Path currentPath = Paths.get(firstPrefix, sufix).normalize();

      // Si notre path n'existe pas on crée un path par défaut
      if (!currentPath.toFile().exists()) {
        currentPath = Paths.get(secondPrefix, sufix).normalize();
      }
      return currentPath.toString();
  }

  public static String getFilePathNomenclatureById(String firstPrefix, String secondPrefix, String id) {
      String type = id.startsWith("JURI")?"/judi":"/admin";
      String sufix = NOMENCLATURE + type + CustomFileReader.idToUrl(id);
      Path currentPath = Paths.get(firstPrefix, sufix).normalize();

      // Si notre path n'existe pas on crée un path par défaut
      if (!currentPath.toFile().exists()) {
        currentPath = Paths.get(secondPrefix, sufix).normalize();
      }
      return currentPath.toString();
  }

  public static Date getDerniereDateFinFromStructureVersions(
        List<StructureVersion> structureVersions) {
      StructureVersion structureVersion = structureVersions.stream()
            .filter((final StructureVersion version) -> !LegifranceDateUtils.getNullValue()
                  .equals(version.getDateFin()))
            .max(Comparator.comparing(StructureVersion::getDateFin)).orElse(null);
      if (structureVersion == null) {
        return LegifranceDateUtils.getNullValue();
      }
      return structureVersion.getDateFin();
  }

}
