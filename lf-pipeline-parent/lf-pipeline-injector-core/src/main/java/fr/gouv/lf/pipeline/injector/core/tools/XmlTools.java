package fr.gouv.lf.pipeline.injector.core.tools;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegiDocumentBuilderFactory;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.core.exceptions.DeltaModeException;
import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;
import fr.gouv.lf.pipeline.injector.enums.FondsEnum;
import fr.gouv.lf.pipeline.injector.enums.TypeAssembleeArchiveEnum;
import fr.gouv.lf.pipeline.injector.enums.TypeElementEnum;
import fr.gouv.lf.pipeline.injector.enums.TypeElementStorageEnum;
import fr.gouv.lf.pipeline.injector.model.StructureVersion;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;

/**
 * Cette classe fournit un ensemble de méthodes permettant d'analyser un fichier XML : fonds
 * concerné, nature de l'élément,...
 *
 * @author bflores
 */
public class XmlTools {

  private static Logger logger = LoggerFactory.getLogger(XmlTools.class);

  private static final String START_DEBUT_ATTRIBUTE = "debut";
  private static final String ID_ATTRIBUTE = "id";

  public static final String XML_DATE_PATTERN = "yyyy-MM-dd";
  public static final String INDEX_DATE_PATTERN = "dd-MM-yyyy";
  public static final String DEBAT_DATE_PATTERN = "yyyyMMdd";
  public static final String DEFAULT_JORF_DATE = "01-01-2999";
  public static final String XML_EXTENSION = ".xml";
  public static final String CID_EXTENSION = ".cid";
  public static final String PDF_EXTENSION = ".pdf";
  public static final String PDF_SIGNE_EXTENSION = ".pdf.sig";
  public static final String JOPDF_FILENAME_START = "joe";
  public static final String DEBAT_PDF_AN_FILENAME_START = "AN";
  public static final String DEBAT_PDF_CG_FILENAME_START = "CG";
  public static final String DEBAT_PDF_SEN_FILENAME_START = "SEN";
  public static final String DEBAT_PDF_AN_BIS_FILENAME_END = "Bis";
  public static final String CIRCULAIRE_FILENAME_START = "cir";
  public static final String JOCE_TITLE_START = "JOCE";
  public static final String JOUE_TITLE_START = "JOUE";
  public static final String ACCO_BUREAUTIQUE_FILE_REGEX = "[A-Z]{1}[A-Z0-9]{11}-[0-9]{14}\\.(docx|odt)";
  public static final String DEBAT_ORIGINAL_DIRECTORY_REGEX = ".*\\/(([A-Z]*)_([0-9]*)_([0-9]*))\\/(.*\\.pdf)";
  public static final String CIRCULAIRE_FILE_ID_REGEX = "cir_([0-9]+)";
  public static final String ABROGATION_CIRCULAIRE_FILENAME_REGEX = "^circulaireAbroge_[0-9]{2}_[0-9]{2}_[0-9]{4}_[0-9]{2}_[0-9]{2}.*\\.txt$";
  public static final String IDENTIFIER_FILENAME_REGEX = "^[A-Z]{8}[0-9]{12}$";
  public static final String DESINDEXATION_FILENAME = "desindexation.xml";
  public static final String DESINDEXATION_FILENAME_START = "desindexation";
  public static final String QUESTIONS_ECRITES_PDF_ANQUE_FILENAME_START = "anq";
  public static final String QUESTIONS_ECRITES_PDF_SENQUE_FILENAME_START = "seq";
  public static final String QUESTIONS_ECRITES_XML_FILENAME_REGEX = "(REDIF_[0-9A-Z]{11})\\/(.*\\.xml)";
  public static final String QUESTIONS_ECRITES_XML_FILENAME_REGEX_NO_EXT = "(REDIF_[0-9A-Z]{11})";
  public static final String BOCC_XML_FILENAME_REGEX_NOT_EXT = "[A-Z0-9]{11}";
  public static final String BODMR_XML_FILENAME_REGEX_NOT_EXT = "[A-Z0-9]{11}";
  public static final String BOCC_PDF_FILENAME_START_RECENT = "boc";
  public static final String BOCC_PDF_FILENAME_START_OLD = "CCO";
  public static final String BOCC_XML_FILENAME_START = "CCO";
  public static final String BODMR_PDF_FILENAME_START = "bdmr";
  public static final String BODMR_XML_FILENAME_START = "bdmr";
  public static final String NOMENCLATURE_JURI_XML_FILENAME_START = "JURINOME";
  public static final String NOMENCLATURE_CETA_XML_FILENAME_START = "CETANOME";
  public static final String LEGI_KALI_PDF_FILENAME_REGEX = "([(LEGI|KALI)A-Z0-9]*)(.pdf)";
  public static final String LIEN_SP_FILENAME_REGEX = "(F[0-9]+?)(.)+?";

  private static final String XML_TEXTE_VERSION_ROOT_TAGNAME = "TEXTE_VERSION";

  private static final String XPATH_ELEMENT_ID = "/*/META/META_COMMUN/ID";
  private static final String XPATH_CONTENEUR_JORF = "/*/META/META_SPEC/*/ID_CONTENEUR|/*/ID_CONTENEUR";
  private static final String XPATH_CONTENEURS_KALI = "/*/META/META_SPEC/*/CONTENEURS_STRUCTURE/CONTENEUR_STRUCTURE/@id|/*/CONTENEURS_STRUCTURE/CONTENEUR_STRUCTURE/@id";
  private static final String XPATH_FICHIER_BUREAUTIQUE_ACCO = "/*/META/META_SPEC/*/DOCUMENT_BUREAUTIQUE";
  private static final String XPATH_VERSIONS_LEGI = "/*/VERSIONS/VERSION/LIEN_TXT[@id[starts-with(., 'LEGI')]]";
  private static final String XPATH_IDS_TEXTE_KALI = "/*/STRUCTURE_TXT/*/LIEN_TXT/@idtxt";
  private static final String XPATH_TITRE_CONTENEUR_JO = "/JO/META/META_SPEC/META_CONTENEUR/TITRE";
  private static final String XPATH_FICHIER_PDF_CIRCULAIRE = "/*/NOM_FICHIER_PDF";
  private static final String XPATH_ETAT_CIRCULAIRE = "/*/ETAT";
  private static final String XPATH_DATE_VIGUEUR_SECTION_PATH = "/SECTION_TA";
  private static final String XPATH_DATE_VIGUEUR_ARTICLE_PATH = "/ARTICLE/META/META_SPEC/META_ARTICLE";
  private static final String XPATH_DATE_VIGUEUR_TEXTE_PATH = "/TEXTE_VERSION/META/META_SPEC/META_TEXTE_VERSION/";
  private static final String XPATH_DATE_DEBUT_TAG = "/DATE_DEBUT";
  private static final String XPATH_DATE_FIN_TAG = "/DATE_FIN";

  /**
   * Constructeur
   */
  private XmlTools() {
    // Aucun paramètre
  }

  /**
   * Renvoi le fonds du document, selon le nom du fichier
   *
   * @param filename Nom du fichier
   * @return Le fonds, si déterminé, null sinon
   */
  public static FondsEnum getFondsFromFilename(String filename) {
    if (StringUtils.isNotEmpty(filename)) {
      if (filename.endsWith(PDF_EXTENSION) || filename.endsWith(PDF_SIGNE_EXTENSION)) {
        if (filename.startsWith(JOPDF_FILENAME_START)) {
          return FondsEnum.JOPDF;
        } else if (filename.startsWith(DEBAT_PDF_AN_FILENAME_START)
          || filename.startsWith(DEBAT_PDF_SEN_FILENAME_START)
          || filename.startsWith(DEBAT_PDF_CG_FILENAME_START)) {
          return FondsEnum.ANSE;
        } else if (filename.startsWith(CIRCULAIRE_FILENAME_START)) {
          return FondsEnum.CIRCULAIRE;
        } else if (filename.startsWith(QUESTIONS_ECRITES_PDF_ANQUE_FILENAME_START)
          || filename.startsWith(QUESTIONS_ECRITES_PDF_SENQUE_FILENAME_START)) {
          return FondsEnum.ANQUE_SENQUE;
        } else if (filename.startsWith(BOCC_PDF_FILENAME_START_OLD)
          || filename.startsWith(BOCC_PDF_FILENAME_START_RECENT)) {
          return FondsEnum.BOCC;
        } else if (filename.startsWith(BODMR_PDF_FILENAME_START)) {
          return FondsEnum.BODMR;
        } else if (filename.startsWith("LEGI") || filename.startsWith("KALI")) {
          return FondsEnum.LEGIKALIPDF;
        }
      } else if ((filename.endsWith(XML_EXTENSION)
        && filename.startsWith(CIRCULAIRE_FILENAME_START))
        || filename.matches(ABROGATION_CIRCULAIRE_FILENAME_REGEX)) {
        return FondsEnum.CIRCULAIRE;
      } else if (filename.matches(ACCO_BUREAUTIQUE_FILE_REGEX)) {
        return FondsEnum.ACCO;
      } else if (filename.matches(DESINDEXATION_FILENAME)) {
        return FondsEnum.DESINDEX;
      } else if (filename.startsWith(BOCC_XML_FILENAME_START)) {
        return FondsEnum.BOCC;
      } else if (filename.startsWith(BODMR_XML_FILENAME_START)) {
        return FondsEnum.BODMR;
      } else if (filename.startsWith(NOMENCLATURE_JURI_XML_FILENAME_START)) {
        return FondsEnum.NOMENCLATURE_JURI;
      } else if (filename.startsWith(NOMENCLATURE_CETA_XML_FILENAME_START)) {
        return FondsEnum.NOMENCLATURE_CETA;
      } else if (filename.matches(LIEN_SP_FILENAME_REGEX)) {
        return FondsEnum.LIEN_SP;
      } else if (filename.length() >= 8) {
        String fonds = filename.substring(4, 8);

        if ("DOLE".equals(fonds)) {
          return FondsEnum.DOLE;
        }

        // Pour les questions ecrites parlementaires (XML nommé QRASTEXTXXXXXX.xml)
        fonds = filename.substring(0, 4);
        if ("QRAS".equals(fonds)) {
          return FondsEnum.ANQUE_SENQUE;
        }

        fonds = filename.substring(0, 4);

        switch (fonds) {
          case "JORF":
            return FondsEnum.JORF;
          case "LEGI":
            return FondsEnum.LEGI;
          case "KALI":
            return FondsEnum.KALI;
          case "CNIL":
            return FondsEnum.CNIL;
          case "CETA":
            return FondsEnum.CETA;
          case "JURI":
            return FondsEnum.JURI;
          case "JUFI":
            return FondsEnum.JUFI;
          case "CONS":
            return FondsEnum.CONS;
          case "ACCO":
            return FondsEnum.ACCO;
          case "ANSE":
            return FondsEnum.ANSE;
          default:
            return null;
        }
      }
    }
    return null;
  }

  /**
   * Renvoi le type de l'élément, selon le nom du fichier
   *
   * @param filename Nom du fichier
   * @return Le type de l'élément, si déterminé, null sinon
   */
  public static TypeElementEnum getTypeElementFromFilename(String filename) {
    if (StringUtils.isNotEmpty(filename)) {
      if (filename.endsWith(PDF_EXTENSION) || filename.endsWith(PDF_SIGNE_EXTENSION)) {
        if (filename.startsWith(JOPDF_FILENAME_START)) {
          return TypeElementEnum.JOPDF;
        } else if (filename.startsWith(DEBAT_PDF_AN_FILENAME_START)
          || filename.startsWith(DEBAT_PDF_SEN_FILENAME_START)
          || filename.startsWith(DEBAT_PDF_CG_FILENAME_START)) {
          return TypeElementEnum.PDF_DEBAT;
        } else if (filename.startsWith(CIRCULAIRE_FILENAME_START)) {
          return TypeElementEnum.PDF_CIRCULAIRE;
        } else if (filename.startsWith(QUESTIONS_ECRITES_PDF_ANQUE_FILENAME_START)
          || filename.startsWith(QUESTIONS_ECRITES_PDF_SENQUE_FILENAME_START)) {
          return TypeElementEnum.PDF_QUESTIONS_ECRITES;
        } else if (filename.startsWith(BOCC_PDF_FILENAME_START_RECENT)
          || filename.startsWith(BOCC_PDF_FILENAME_START_OLD)) {
          return TypeElementEnum.PDF_BOCC;
        } else if (filename.startsWith(BODMR_PDF_FILENAME_START)) {
          return TypeElementEnum.PDF_BODMR;
        } else if (filename.startsWith("LEGI") || filename.startsWith("KALI")) {
          return TypeElementEnum.LEGI_KALI_PDF;
        }
      } else if (filename.endsWith(XML_EXTENSION)
        && filename.startsWith(CIRCULAIRE_FILENAME_START)) {
        return TypeElementEnum.CIRCULAIRE;
      } else if (filename.matches(ABROGATION_CIRCULAIRE_FILENAME_REGEX)) {
        return TypeElementEnum.ABROGATION_CIRCULAIRE;
      } else if (filename.matches(ACCO_BUREAUTIQUE_FILE_REGEX)) {
        return TypeElementEnum.BUREAUTIQUE_ACCO;
      } else if (filename.matches(DESINDEXATION_FILENAME)) {
        return TypeElementEnum.RESOURCE_XML;
      } else if (filename.startsWith("QRASTEXT")) {
        return TypeElementEnum.ANQUE_SENQUE;
      } else if (filename.startsWith(BOCC_XML_FILENAME_START)) {
        return TypeElementEnum.BOCC;
      } else if (filename.startsWith(BODMR_XML_FILENAME_START)) {
        return TypeElementEnum.BODMR;
      } else if (filename.startsWith(NOMENCLATURE_JURI_XML_FILENAME_START) || filename.startsWith(NOMENCLATURE_CETA_XML_FILENAME_START)) {
        return TypeElementEnum.NOMENCLATURE;
      } else if (filename.matches(LIEN_SP_FILENAME_REGEX)) {
        return TypeElementEnum.LIEN_SP;
      } else if (filename.length() >= 8) {
        String typeElement = filename.substring(4, 8);

        switch (typeElement) {
          case "CONT":
            return TypeElementEnum.CONTENEUR;
          case "TEXT":
            return TypeElementEnum.TEXTE;
          case "ARTI":
            return TypeElementEnum.ARTICLE;
          case "SCTA":
            return TypeElementEnum.SECTION_TA;
          case "DOLE":
            return TypeElementEnum.DOLE;
          default:
            return null;
        }
      }
    }
    return null;
  }

  /**
   * Retourne le cid du texte du document XML. Si l'élement est sur un fonds ne portant pas de cid,
   * l'id est renvoyé
   *
   * @param document    Document XML
   * @param typeElement Type de l'élément (texte, article, section,...)
   * @param fonds       Fonds de l'élément traité
   * @return Le cid ou l'id du texte, si trouvé, null sinon
   */
  public static String getCidTexte(Document document, TypeElementEnum typeElement,
                                   FondsEnum fonds) {
    String cidTexte = null;
    String xPathCid = null;

    try {
      switch (typeElement) {
        case TEXTE:
          // Ces fonds n'ont pas de cid, on renvoi l'id
          if (FondsEnum.JORF.equals(fonds) || FondsEnum.CNIL.equals(fonds)
            || FondsEnum.CETA.equals(fonds) || FondsEnum.JURI.equals(fonds)
            || FondsEnum.JUFI.equals(fonds) || FondsEnum.CONS.equals(fonds)) {
            xPathCid = XPATH_ELEMENT_ID;
          } else {
            xPathCid = "/*/META/META_SPEC/*/CID";
          }
          break;
        case SECTION_TA:
        case ARTICLE:
          xPathCid = "/*/CONTEXTE/TEXTE/@cid";
          break;
        default:
          break;
      }

      if (document != null && xPathCid != null) {
        cidTexte = executerXPath(document, xPathCid);
      }
    } catch (Exception e) {
      logger.error("Erreurs lors de la récupération du cid texte");
    }

    return cidTexte;
  }

  /**
   * Retourne le cid du document XML. Si l'élement est sur un fonds ne portant pas de cid, l'id est
   * renvoyé
   *
   * @param document    Document XML
   * @param typeElement Type de l'élément (texte, article, section,...)
   * @param fonds       Fonds de l'élément traité
   * @return Le cid du texte si existant, null sinon
   */
  public static String getCid(Document document, TypeElementEnum typeElement, FondsEnum fonds) {
    String cid = null;
    String xPathCid = null;

    try {
      switch (typeElement) {
        case TEXTE:
          // Ces fonds n'ont pas de cid, on renvoi l'id
          if (FondsEnum.JORF.equals(fonds) || FondsEnum.CNIL.equals(fonds)
            || FondsEnum.CETA.equals(fonds) || FondsEnum.JURI.equals(fonds)
            || FondsEnum.JUFI.equals(fonds) || FondsEnum.CONS.equals(fonds)) {
            xPathCid = XPATH_ELEMENT_ID;
          } else {
            xPathCid = "/*/META/META_SPEC/*/CID";
          }
          break;
        case SECTION_TA:
          if (FondsEnum.JORF.equals(fonds)) {
            xPathCid = XPATH_ELEMENT_ID;
          } else {
            xPathCid = "/*/CID";
          }
          break;
        case ARTICLE:
          if (FondsEnum.JORF.equals(fonds)) {
            xPathCid = XPATH_ELEMENT_ID;
          } else {
            xPathCid = "/*/META/META_SPEC/*/CID";
          }
          break;
        default:
          break;
      }

      if (document != null && xPathCid != null) {
        cid = executerXPath(document, xPathCid);
      }
    } catch (Exception e) {
      logger.error("Erreurs lors de la récupération du cid");
    }

    return cid;
  }

  /**
   * Retourne un des ids texte LEGI du document XML
   *
   * @param document    Document XML
   * @param typeElement Type de l'élément (texte, article, section,...)
   * @param fonds       Fonds de l'élément traité
   * @return Un des ids texte LEGI
   */
  public static String getIdTexteLegi(Document document, TypeElementEnum typeElement,
                                      FondsEnum fonds) {
    String idTexte = null;
    String xPathId = null;

    if (!FondsEnum.LEGI.equals(fonds)) {
      throw new IllegalArgumentException("L'élément donné n'est pas du fonds LEGI");
    }

    try {
      switch (typeElement) {
        case TEXTE:
          xPathId = XPATH_ELEMENT_ID;
          break;
        case SECTION_TA:
        case ARTICLE:
          xPathId = "/*/CONTEXTE/TEXTE/TITRE_TXT/@id_txt[starts-with(., 'LEGI')]";
          break;
        default:
          break;
      }

      if (document != null && xPathId != null) {
        idTexte = executerXPath(document, xPathId);
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la récupération de l'id LEGI");
    }

    return idTexte;
  }

  public static Set<String> getIdConteneurs(Document document, TypeElementEnum typeElement,
                                            FondsEnum fonds) {
    Set<String> conteneurs = new HashSet<>();
    String idConteneur = getIdConteneur(document, typeElement, fonds);

    if (StringUtils.isNotEmpty(idConteneur)) {
      conteneurs.add(idConteneur);
    }

    if (FondsEnum.KALI.equals(fonds)) {
      Set<String> conteneursKali = getIdConteneursKali(document, typeElement, fonds);
      if (!conteneursKali.isEmpty()) {
        conteneurs.addAll(conteneursKali);
      }
    }

    return conteneurs;
  }

  /**
   * Retourne l'id du conteneur du document XML
   *
   * @param document Document XML
   * @return Le cid du conteneur, si trouvé, null sinon
   */
  public static String getIdConteneur(Document document, TypeElementEnum typeElement,
                                      FondsEnum fonds) {
    String idConteneur = null;
    String xPathId = null;

    try {
      switch (typeElement) {
        case CONTENEUR:
          xPathId = XPATH_ELEMENT_ID;
          break;
        case TEXTE:
        case SECTION_TA:
        case ARTICLE:
          if (FondsEnum.JORF.equals(fonds)) {
            xPathId = XPATH_CONTENEUR_JORF;
          }
          break;
        default:
          break;
      }

      if (document != null && xPathId != null) {
        idConteneur = executerXPath(document, xPathId);
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la récupération de l'id conteneur");
    }

    return idConteneur;
  }

  /**
   * Retourne l'id du conteneur du document XML
   *
   * @param document Document XML
   * @return Le cid du conteneur, si trouvé, null sinon
   */
  public static Set<String> getIdConteneursKali(Document document, TypeElementEnum typeElement,
                                                FondsEnum fonds) {
    Set<String> idConteneurs = new HashSet<>();
    String xPath = null;

    try {
      switch (typeElement) {
        case TEXTE:
        case SECTION_TA:
        case ARTICLE:
          if (FondsEnum.KALI.equals(fonds)) {
            xPath = XPATH_CONTENEURS_KALI;
          }
          break;
        default:
          break;
      }

      if (document != null && xPath != null) {
        idConteneurs = executerXPathList(document, xPath);
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la récupération de l'id conteneur");
    }

    return idConteneurs;
  }

  public static String getCheminFichierBureautique(Document document, TypeElementEnum typeElement,
                                                   FondsEnum fonds) {
    String xPath = null;
    String cheminFichierBureautique = null;

    if (!FondsEnum.ACCO.equals(fonds)) {
      throw new IllegalArgumentException("L'élément donné n'est pas du fonds ACCO");
    }

    try {
      if (TypeElementEnum.TEXTE.equals(typeElement)) {
        xPath = XPATH_FICHIER_BUREAUTIQUE_ACCO;
      }

      if (document != null && xPath != null) {
        cheminFichierBureautique = executerXPath(document, xPath);
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la récupération du chemin vers le fichier bureautique");
    }

    return cheminFichierBureautique;
  }

  /**
   * Calcule le chemin vers le fichier pdf (forme : {AN/AN_BIS/SN}/{DATE_PARUTION}
   * yyyyMMdd}/{nomFichierPdf}
   *
   * @param dateParution  date de parution du débat
   * @param typeAssemblee type de l'assemblée
   * @param nomPdf        nom du fichier pdf
   * @return Le chemin relatif vers le fichier pdf si toutes les valeurs nécessaires ont été donnés
   */
  public static String calculateDebatFilepath(Date dateParution, String typeAssemblee,
                                              String nomPdf) {
    String cheminFichierDebat = null;

    if (dateParution != null && typeAssemblee != null && nomPdf != null) {
      try {
        String nomPdfSansExtension = nomPdf;
        if (nomPdf.contains(".")) {
          nomPdfSansExtension = nomPdf.substring(0, nomPdf.lastIndexOf('.'));
        }
        cheminFichierDebat = calculateDebatDirectoryPath(dateParution, typeAssemblee,
          nomPdfSansExtension.endsWith(DEBAT_PDF_AN_BIS_FILENAME_END));
        cheminFichierDebat += File.separator + nomPdf;
      } catch (Exception e) {
        logger.error(
          "=== calculateDebatFilepath === Erreur lors de la récupération du chemin vers le fichier pdf");
      }
    } else {
      throw new IllegalArgumentException("Une des données requises est nulle");
    }

    return cheminFichierDebat;
  }

  /**
   * Calcule le chemin de stockage vers le fichier pdf (forme : {AN/AN_BIS/SN}/{DATE_PARUTION}
   * yyyyMMdd}/{nomFichierPdf} à partir du chemin donné en paramètre (forme :
   * {AN/SEN}_{NUMERO_PARUTION}_{DATE_PARUTION}). Si le chemin donné correspond déjà a cette forme,
   * il est renvoyé tel quel
   *
   * @param cheminPdf chemin vers le fichier pdf
   * @return Le chemin relatif vers le fichier pdf
   */
  public static String calculateDebatFilepath(String cheminPdf) {
    String cheminFichierDebat = null;
    String nomPdf = null;
    String dateParutionString = null;
    String typeAssemblee = null;
    Date dateParution = null;

    if (cheminPdf != null) {
      try {
        Pattern pattern = Pattern.compile(DEBAT_ORIGINAL_DIRECTORY_REGEX);
        Matcher matcher = pattern.matcher(cheminPdf);

        if (matcher.groupCount() == 5) {
          matcher.find();

          typeAssemblee = matcher.group(2);
          dateParutionString = matcher.group(4);
          dateParution = LegifranceDateUtils.asDate(dateParutionString, DEBAT_DATE_PATTERN);
          nomPdf = matcher.group(5);

          String nomPdfSansExtension = nomPdf;
          if (nomPdf.contains(".")) {
            nomPdfSansExtension = nomPdf.substring(0, nomPdf.lastIndexOf('.'));
          }
          cheminFichierDebat = calculateDebatDirectoryPath(dateParution, typeAssemblee,
            nomPdfSansExtension.endsWith(DEBAT_PDF_AN_BIS_FILENAME_END));
          cheminFichierDebat += File.separator + nomPdf;
        } else {
          cheminFichierDebat = cheminPdf;
        }
      } catch (IllegalStateException e) {
        // no match
      } catch (Exception e) {
        logger.error(
          "== calculateDebatFilepath == Erreur lors de la récupération du chemin vers le fichier pdf");
      }
    } else {
      throw new IllegalArgumentException("Une des données requises est nulle");
    }

    return cheminFichierDebat;
  }

  /**
   * Calcule le chemin vers le répertoire pdf des débats (forme : {AN/AN_BIS/SN}/{DATE_PARUTION
   * yyyyMMdd}/{nomFichierPdf}
   *
   * @param dateParution  date de parution du débat
   * @param typeAssemblee type de l'assemblée
   * @return Le chemin relatif vers le fichier pdf si toutes les valeurs nécessaires ont été donnés
   */
  public static String calculateDebatDirectoryPath(Date dateParution, String typeAssemblee,
                                                   boolean isAnBis) {
    String cheminFichierDebat = null;

    if (dateParution != null && typeAssemblee != null) {
      try {
        // Les archives du sénat SEN sont stockés dans une arborescence différente
        if (TypeAssembleeArchiveEnum.SN.getPrefix().equals(typeAssemblee)) {
          typeAssemblee = TypeAssembleeArchiveEnum.SN.getPrefixStockage();
        } else if (isAnBis) {
          typeAssemblee = TypeAssembleeArchiveEnum.AN_BIS.getPrefixStockage();
        } else if (TypeAssembleeArchiveEnum.CG.getPrefix().equals(typeAssemblee)) {
          typeAssemblee = TypeAssembleeArchiveEnum.CG.getPrefixStockage();
        }

        String computedDebatDate = LegifranceDateUtils.formatDate(dateParution,
          DEBAT_DATE_PATTERN);
        cheminFichierDebat = typeAssemblee + File.separator + computedDebatDate;
      } catch (Exception e) {
        logger.error("Erreur lors de la récupération du répertoire vers le fichier pdf");
      }
    } else {
      throw new IllegalArgumentException("Une des données requises est nulle");
    }

    return cheminFichierDebat;
  }

  /**
   * Calcule le chemin d'origine vers le fichier pdf du débat (forme :
   * {AN/AN_BIS/SN}_{NUMERO_PARUTION}_{DATE_PARUTION yyyyMMdd}/{NOM_PDF}
   *
   * @param dateParution   date de parution du débat
   * @param typeAssemblee  type de l'assemblée
   * @param numeroParution numéro de parution du débat
   * @param anneeParution  année de parution du débat
   * @param nomPdf         nom du fichier pdf du débat
   * @return le chemin d'origine du fichier pdf du débat
   */
  public static String calculateDebatOriginFilepath(Date dateParution, String typeAssemblee,
                                                    Integer numeroParution, Integer anneeParution, String nomPdf) {
    String debatFilepath = null;

    if (dateParution != null && typeAssemblee != null && numeroParution != null && nomPdf != null
      && anneeParution != null) {
      try {
        String masqueNumeroParution = null;
        if (TypeAssembleeArchiveEnum.SN.equals(TypeAssembleeArchiveEnum.valueOf(typeAssemblee))) {
          masqueNumeroParution = "%04d";
        } else {
          masqueNumeroParution = "%03d";
        }

        debatFilepath = TypeAssembleeArchiveEnum.valueOf(typeAssemblee).getPrefix() + "_"
          + anneeParution + String.format(masqueNumeroParution, numeroParution) + "_"
          + LegifranceDateUtils.formatDate(dateParution, DEBAT_DATE_PATTERN)
          + File.separator + nomPdf;
      } catch (Exception e) {
        logger.error(
          "== calculateDebatOriginFilepath == Erreur lors de la récupération du chemin vers le fichier pdf");
      }
    } else {
      throw new IllegalArgumentException("Une des données requises est nulle");
    }

    return debatFilepath;
  }

  /**
   * Exécute l'expression XPath sur le document
   *
   * @param document   Document XML
   * @param expression Expression XPath
   * @return La valeur retournée par l'expression donnée, si valide, null sinon
   */
  public static String executerXPath(Document document, String expression) {
    String valeur = null;
    try {
      // Initialisation XPATH
      XPathFactory xpathFactory = XPathFactory.newInstance();
      XPath xPath = xpathFactory.newXPath();
      Element root = document.getDocumentElement();

      // Récupération valeur
      valeur = xPath.evaluate(expression, root);
    } catch (XPathExpressionException e) {
      logger.error("Erreur lors de l'exécution xpath", e);
    }

    return valeur;
  }

  /**
   * Exécute l'expression XPath sur le document et retourne une liste de valeurs
   *
   * @param document   Document XML
   * @param expression Expression XPath
   * @return La liste des valeurs retournées par l'expression donnée, si valide, null sinon
   */
  public static Set<String> executerXPathList(Document document, String expression) {
    HashSet<String> elements = new HashSet<>();
    try {
      // Initialisation XPATH
      XPathFactory xpathFactory = XPathFactory.newInstance();
      XPath xPath = xpathFactory.newXPath();
      XPathExpression xpathExpression = xPath.compile(expression);
      Element root = document.getDocumentElement();

      // Récupération valeur
      NodeList nodesList = (NodeList) xpathExpression.evaluate(root, XPathConstants.NODESET);
      for (int i = 0; i < nodesList.getLength(); i++) {
        Node node = nodesList.item(i);
        elements.add(node.getTextContent());
      }
    } catch (XPathExpressionException e) {
      logger.error("Erreur lors de l'exécution xpath", e);
    }

    return elements;
  }

  /**
   * Parse un document
   *
   * @param path Chemin vers le document à parser
   * @return Le document XML
   */
  public static Document parseDocument(Path path, FondsEnum elementFund) throws DeltaModeException {

    Document xmlFile = null;
    try {
      DocumentBuilder builder = (FondsEnum.BOCC.equals(elementFund))
        ? LegiDocumentBuilderFactory.createDocumentBuilderForBocc()
        : LegiDocumentBuilderFactory.createDocumentBuilder();
      xmlFile = builder.parse(path.toFile());

    } catch (ParserConfigurationException | SAXException | IOException e) {
      logger.error("Erreur lors du parsage du document", e);
      throw new DeltaModeException(e);
    }

    return xmlFile;
  }

  /**
   * Retourne le chemin relatif vers le fichier à partir de l'identifiant du document, du fonds et
   * du type de l'élément
   *
   * @param identifiant Identifiant du document
   * @return
   */
  public static String idToRelativeFilepath(String identifiant) {
    return idToRelativeFilepath(identifiant, XML_EXTENSION, false);
  }

  /**
   * Retourne le chemin relatif vers le fichier à partir de l'identifiant du document, du fonds et
   * du type de l'élément
   *
   * @param identifiant Identifiant du document
   * @return
   */
  public static String idToRelativeFilepath(String identifiant, String extension) {
    return idToRelativeFilepath(identifiant, extension, false);
  }

  /**
   * Retourne le chemin relatif vers le fichier à partir de l'identifiant du document, du fonds et
   * du type de l'élément
   *
   * @param identifiant   Identifiant du document
   * @param isTextVersion Indique si on veut la version texte/version ou texte/struct (uniquement pour les
   *                      textes)
   * @return
   */
  public static String idToRelativeFilepath(String identifiant, String extension,
                                            boolean isTextVersion) {
    String filepath = null;
    String cheminIdentifiant = CustomFileReader.idToUrl(identifiant, extension);
    FondsEnum fonds = getFondsFromFilename(identifiant);
    TypeElementEnum type = getTypeElementFromFilename(identifiant);

    try {
      if (type != null && fonds != null) {
        switch (type) {
          case CONTENEUR:
            filepath = TypeElementStorageEnum.CONTENEUR.getPath();
            break;
          case ANQUE_SENQUE:
            filepath = TypeElementStorageEnum.TEXTE_ANQUE_SENQUE.getPath();
            break;
          case BOCC:
            filepath = TypeElementStorageEnum.BOCC.getPath();
            break;
          case BODMR:
            filepath = TypeElementStorageEnum.BODMR.getPath();
            break;
          case NOMENCLATURE:
            switch (fonds) {
              case NOMENCLATURE_JURI:
                filepath = TypeElementStorageEnum.NOMENCLATURE_JURI.getPath();
                break;
              case NOMENCLATURE_CETA:
                filepath = TypeElementStorageEnum.NOMENCLATURE_CETA.getPath();
                break;
            }
            break;
          case TEXTE:
            switch (fonds) {
              case JORF:
              case LEGI:
              case KALI:
                if (isTextVersion) {
                  filepath = TypeElementStorageEnum.TEXTE_VERSION.getPath();
                } else {
                  filepath = TypeElementStorageEnum.TEXTE_STRUCT.getPath();
                }
                break;
              case JURI:
                filepath = TypeElementStorageEnum.TEXTE_JUDI.getPath();
                break;
              case CONS:
                filepath = TypeElementStorageEnum.TEXTE_CONS.getPath();
                break;
              case CETA:
                filepath = TypeElementStorageEnum.TEXTE_ADMIN.getPath();
                break;
              case JUFI:
                filepath = TypeElementStorageEnum.TEXTE_JUFI.getPath();
                break;
              case CNIL:
                filepath = TypeElementStorageEnum.TEXTE_CNIL.getPath();
                break;
              case ACCO:
                filepath = TypeElementStorageEnum.TEXTE_ACCO.getPath();
                break;
              case ANSE:
                filepath = TypeElementStorageEnum.TEXTE_ANSE.getPath();
                break;
              default:
                return null;
            }
            break;
          case SECTION_TA:
            filepath = TypeElementStorageEnum.SECTION_TA.getPath();
            break;
          case ARTICLE:
            filepath = TypeElementStorageEnum.ARTICLE.getPath();
            break;
          case DOLE:
            filepath = TypeElementStorageEnum.DOLE.getPath();
            break;
          case LIEN_SP:
            filepath = TypeElementStorageEnum.LIEN_SP.getPath();
            break;
          default:
            return null;
        }

        if (filepath != null) {
          filepath = filepath.concat(cheminIdentifiant);
        }
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la construction du chemin relatif de l'élément {}",
        cheminIdentifiant, e);
    }

    return filepath;
  }

  /**
   * Déplace un fichier, à l'aide de son identifiant, du répertoire source au répertoire de
   * destination. Pour les éléments de type texte, deux fichiers sont déplacés (/version et
   * /struct). Les fichiers .cid et .xml sont pris en compte.
   *
   * @param identifier        Identifiant de l'élément déplacé
   * @param cheminSource      Chemin source
   * @param cheminDestination Chemin de destination
   */
  public static void moveIdentifierFileToDirectory(String identifier, String cheminSource,
                                                   String cheminDestination) {
    moveIdentifierFileToDirectory(identifier, cheminSource, cheminDestination, false);
  }

  /**
   * Déplace un fichier, à l'aide de son identifiant, du répertoire source au répertoire de
   * destination. Pour les éléments de type texte, deux fichiers sont déplacés (/version et
   * /struct). Les fichiers .cid et .xml sont pris en compte.
   *
   * @param identifier        Identifiant de l'élément déplacé
   * @param cheminSource      Chemin source
   * @param cheminDestination Chemin de destination
   * @param deleteFileIfEmpty Indique si le fichier doit être supprimé si le fichier copié est vide
   */
  public static void moveIdentifierFileToDirectory(String identifier, String cheminSource,
                                                   String cheminDestination, boolean deleteFileIfEmpty) {
    TypeElementEnum elementType = XmlTools.getTypeElementFromFilename(identifier);
    String filepathArchiveXml = XmlTools.idToRelativeFilepath(identifier, XmlTools.XML_EXTENSION);
    String filepathArchiveCid = XmlTools.idToRelativeFilepath(identifier, XmlTools.CID_EXTENSION);
    filepathArchiveXml = cheminSource + File.separator + filepathArchiveXml;
    filepathArchiveCid = cheminSource + File.separator + filepathArchiveCid;

    // Si le fichier existe => copie dans le répertoire de destination
    if (Paths.get(filepathArchiveXml).toFile().exists()) {
      FileTools.moveFile(filepathArchiveXml, cheminSource, cheminDestination, true,
        deleteFileIfEmpty);
    }
    if (Paths.get(filepathArchiveCid).toFile().exists()) {
      FileTools.moveFile(filepathArchiveCid, cheminSource, cheminDestination, true,
        deleteFileIfEmpty);
    }

    // Si on a un texte, il faut déplacer les deux versions (/struct et /version)
    if (TypeElementEnum.TEXTE.equals(elementType)) {
      filepathArchiveXml = cheminSource + File.separator
        + XmlTools.idToRelativeFilepath(identifier, XmlTools.XML_EXTENSION, true);
      filepathArchiveCid = cheminSource + File.separator
        + XmlTools.idToRelativeFilepath(identifier, XmlTools.CID_EXTENSION, true);

      if (Paths.get(filepathArchiveXml).toFile().exists()) {
        FileTools.moveFile(filepathArchiveXml, cheminSource, cheminDestination, true,
          deleteFileIfEmpty);
      }
      if (Paths.get(filepathArchiveCid).toFile().exists()) {
        FileTools.moveFile(filepathArchiveCid, cheminSource, cheminDestination, true,
          deleteFileIfEmpty);
      }
    }
  }

  public static void updateTamponFiles(String identifier) {
    // [ALM-776][Mantis-12298] Mise à jour des fichiers tampons pour les liens du Service Public
    TypeElementEnum elementType = XmlTools.getTypeElementFromFilename(identifier);
    if (TypeElementEnum.LIEN_SP.equals(elementType)) {
      try {
        // Suppression de l'ancien fichier
        String filePath = "/stock_pipeline/stock_version/sp/" + identifier + ".xml.version";
        FileTools.deleteFiles(filePath);

        // Renommage du nouveau fichier
        filePath = "/stock_pipeline/stock_version/sp/" + identifier + ".xml.new";
        FileTools.renamFile(filePath, identifier + ".xml.version");

      } catch (Exception e) {
      }
    }
  }

  /**
   * Vérifie si un fichier avec l'identifiant donné
   *
   * @param identifier    Identifiant de l'élément déplacé
   * @param sourcePath    Chemin source
   * @param isTextVersion Indique si on cherche le texte dans /version (pour les textes qui existent dans
   *                      /version et /struct)
   */
  public static boolean checkIdentifierFileExists(String identifier, String sourcePath,
                                                  boolean isTextVersion) {
    boolean fileExists = false;
    String filepathArchiveXml = XmlTools.idToRelativeFilepath(identifier, XmlTools.XML_EXTENSION,
      isTextVersion);
    String filepathArchiveCid = XmlTools.idToRelativeFilepath(identifier, XmlTools.CID_EXTENSION,
      isTextVersion);
    filepathArchiveXml = sourcePath + File.separator + filepathArchiveXml;
    filepathArchiveCid = sourcePath + File.separator + filepathArchiveCid;

    try {
      fileExists = (Paths.get(filepathArchiveXml).toFile().exists()
        || Paths.get(filepathArchiveCid).toFile().exists());
    } catch (Exception e) {
      fileExists = false;
    }

    return fileExists;
  }

  /**
   * Calcule les différentes versions LEGI, en ajoutant la date à la fin de l'identifiant (les
   * index JORF/LEGI ont un identifiant construit ainsi : <identifiant>_<dateDebut>
   *
   * @param textCid    Cid du texte
   * @param sourcePath Chemin source
   * @return La liste des indentifiants calculés
   */
  public static Set<String> getLegiIdentifiersWithDate(String textCid, String sourcePath,
                                                       String stockPath) throws DeltaModeException {
    Set<String> identifiers = new HashSet<>();

    try {
      String structSourceFilePath = sourcePath + File.separator + idToRelativeFilepath(textCid);
      String structStockFilePath = stockPath + File.separator + idToRelativeFilepath(textCid);
      SimpleDateFormat srcDateFormatter = new SimpleDateFormat(XML_DATE_PATTERN);
      SimpleDateFormat destDateFormatter = new SimpleDateFormat(INDEX_DATE_PATTERN);
      Document document = null;

      if (Paths.get(structSourceFilePath).toFile().exists()) {
        document = parseDocument(Paths.get(structSourceFilePath), FondsEnum.LEGI);
      } else {
        document = parseDocument(Paths.get(structStockFilePath), FondsEnum.LEGI);
      }

      if (document != null) {
        // Initialisation XPATH
        XPathFactory xpathFactory = XPathFactory.newInstance();
        XPath xPath = xpathFactory.newXPath();
        XPathExpression xpathExpression = xPath.compile(XPATH_VERSIONS_LEGI);
        Element root = document.getDocumentElement();

        // Récupération valeur
        NodeList nodesList = (NodeList) xpathExpression.evaluate(root, XPathConstants.NODESET);

        for (int i = 0; i < nodesList.getLength(); i++) {
          Node node = nodesList.item(i);
          String startDate = node.getAttributes().getNamedItem(START_DEBUT_ATTRIBUTE)
            .getNodeValue();
          String textId = node.getAttributes().getNamedItem(ID_ATTRIBUTE).getNodeValue();
          startDate = destDateFormatter.format(srcDateFormatter.parse(startDate));
          identifiers.add(textId + "_" + startDate);
        }
      }
    } catch (ParseException | XPathExpressionException e) {
      logger.error("Erreur lors de la génération des identifiants LEGI", e);
      throw new DeltaModeException(e);
    }

    return identifiers;
  }

  /**
   * Calcule les différentes versions LEGI
   *
   * @param textCid    Cid du texte
   * @param sourcePath Chemin source
   * @return La liste des indentifiants calculés
   */
  public static Set<String> getLegiIdentifiers(String textCid, String sourcePath, String stockPath)
    throws DeltaModeException {
    Set<String> identifiers = new HashSet<>();

    try {
      String structSourceFilePath = sourcePath + File.separator + idToRelativeFilepath(textCid);
      String structStockFilePath = stockPath + File.separator + idToRelativeFilepath(textCid);
      Document document = null;

      if (Paths.get(structSourceFilePath).toFile().exists()) {
        document = parseDocument(Paths.get(structSourceFilePath), FondsEnum.LEGI);
      } else {
        document = parseDocument(Paths.get(structStockFilePath), FondsEnum.LEGI);
      }

      if (document != null) {
        // Initialisation XPATH
        XPathFactory xpathFactory = XPathFactory.newInstance();
        XPath xPath = xpathFactory.newXPath();
        XPathExpression xpathExpression = xPath.compile(XPATH_VERSIONS_LEGI);
        Element root = document.getDocumentElement();

        // Récupération valeur
        NodeList nodesList = (NodeList) xpathExpression.evaluate(root, XPathConstants.NODESET);

        for (int i = 0; i < nodesList.getLength(); i++) {
          Node node = nodesList.item(i);
          String textId = node.getAttributes().getNamedItem(ID_ATTRIBUTE).getNodeValue();
          identifiers.add(textId);
        }
      }
    } catch (XPathExpressionException e) {
      logger.error("Erreur lors de la génération des identifiants LEGI", e);
      throw new DeltaModeException(e);
    }

    return identifiers;
  }

  /**
   * Construit la liste des ids des textes KALI à partir de l'id du conteneur
   *
   * @param conteneurId Conteneur KALI
   * @param sourcePath  Chemin source
   * @return La liste des indentifiants calculés
   */
  public static Set<String> getKaliTextIdentifiers(String conteneurId, String sourcePath,
                                                   String stockPath) throws DeltaModeException {
    Set<String> identifiers = new HashSet<>();

    try {
      String structSourceFilePath = sourcePath + File.separator
        + idToRelativeFilepath(conteneurId);
      String structStockFilePath = stockPath + File.separator
        + idToRelativeFilepath(conteneurId);
      Document document = null;

      if (Paths.get(structSourceFilePath).toFile().exists()) {
        document = parseDocument(Paths.get(structSourceFilePath), FondsEnum.KALI);
      } else {
        document = parseDocument(Paths.get(structStockFilePath), FondsEnum.KALI);
      }

      if (document != null) {
        // Initialisation XPATH
        XPathFactory xpathFactory = XPathFactory.newInstance();
        XPath xPath = xpathFactory.newXPath();
        XPathExpression xpathExpression = xPath.compile(XPATH_IDS_TEXTE_KALI);
        Element root = document.getDocumentElement();

        // Récupération valeur
        NodeList nodesList = (NodeList) xpathExpression.evaluate(root, XPathConstants.NODESET);

        for (int i = 0; i < nodesList.getLength(); i++) {
          Node node = nodesList.item(i);
          String textId = node.getTextContent();
          identifiers.add(textId);
        }
      }
    } catch (XPathExpressionException e) {
      logger.error("Erreur lors de la génération des identifiants KALI", e);
      throw new DeltaModeException(e);
    }

    return identifiers;
  }

  /**
   * Retourne l'identifiant de l'élément, avec la date enlevée (identifiant ES)
   *
   * @param identifierWithDate Identlifiant contenant la date
   * @return L'identifiant si non vide, null sinon
   */
  public static String parseIdentifierWithDate(String identifierWithDate) {
    String identifier = null;

    if (identifierWithDate != null && identifierWithDate.length() > 20) {
      identifier = identifierWithDate.substring(0, 20);
    } else if (identifierWithDate != null && identifierWithDate.length() == 20) {
      identifier = identifierWithDate;
    }

    return identifier;
  }

  /**
   * Vérifie si un fichier .XML ou .CID existe pour l'identifiant donné (le fichier doit avoir un
   * contenu)
   *
   * @param sourcePath     dossier contenant les fichiers
   * @param elementId      identifiant de l'élément
   * @param isTexteVersion indique, dans le cas où l'élément est un texte, si on veut le chemin vers le fichier
   *                       texte/version
   * @return Le chemin vers le fichier XML si trouvé, le chemin vers le fichier CID si trouvé alors
   * que le fichier XML n'existe pas, null sinon.
   */
  public static Path findXmlOrCidFile(String sourcePath, String elementId,
                                      boolean isTexteVersion) {
    Path textStructPathXml = Paths
      .get(sourcePath,
        XmlTools.idToRelativeFilepath(elementId, XmlTools.XML_EXTENSION, isTexteVersion))
      .normalize();
    Path textStructPathCid = Paths
      .get(sourcePath,
        XmlTools.idToRelativeFilepath(elementId, XmlTools.CID_EXTENSION, isTexteVersion))
      .normalize();

    if (textStructPathXml.toFile().exists() && textStructPathXml.toFile().length() > 0) {
      return textStructPathXml;
    } else if (textStructPathCid.toFile().exists() && textStructPathCid.toFile().length() > 0) {
      return textStructPathCid;
    } else {
      return null;
    }
  }

  /**
   * Retourne la source contenant un fichier CID/XML correspondant à l'identifiant donnée, ayant un
   * contenu non vide
   *
   * @param firstSource    Première source de données
   * @param secondSource   Deuxième source de données
   * @param elementId      identifiant de l'élément
   * @param isTexteVersion indique, dans le cas où l'élément est un texte, si on veut le chemin vers le fichier
   *                       texte/version
   * @return Le chemin vers le fichier XML si trouvé, le chemin vers le fichier CID si trouvé alors
   * que le fichier XML n'existe pas, null sinon.
   */
  public static String findXmlOrCidFileSource(String firstSource, String secondSource,
                                              String elementId, boolean isTexteVersion) {

    Path file = findXmlOrCidFile(firstSource, elementId, isTexteVersion);
    if (file == null) {
      return secondSource;
    } else {
      return firstSource;
    }
  }

  /**
   * Recherche l'identifiant du texte LEGI correspondant à la date recherchée
   *
   * @param texteStructure objet contenant les données du texte
   * @param searchedDate   date recherchée
   * @return l'id du texte legi si la date recherchée correspond à une version
   */
  public static String findLegiIdByDate(TexteStructure texteStructure, Date searchedDate) {
    String textId = null;
    for (StructureVersion version : texteStructure.getVersions()) {
      if (LegifranceDateUtils.isDateBeetween(searchedDate, version.getDateDebut(),
        version.getDateFin())
        && !LegifranceDateUtils.isSameDay(searchedDate, version.getDateFin())
        && !EtatJuridique.INITIALE.name().equals(version.getVersion())) {
        textId = version.getId();
      }
    }

    return textId;
  }

  /**
   * Retourne le titre du conteneur du document XML
   *
   * @param document Document XML
   * @return Le titre du conteneur, si trouvé, null sinon
   */
  public static String getTitreConteneur(Document document, TypeElementEnum typeElement,
                                         FondsEnum fonds) {
    String idConteneur = null;
    String xPathId = null;

    try {
      if (TypeElementEnum.CONTENEUR.equals(typeElement) && FondsEnum.JORF.equals(fonds)) {
        xPathId = XPATH_TITRE_CONTENEUR_JO;
      }

      if (document != null && xPathId != null) {
        idConteneur = executerXPath(document, xPathId);
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la récupération du titre du conteneur");
    }

    return idConteneur;
  }

  /**
   * Retourne le chemin vers le fichier pdf de la circulaire
   *
   * @param document    document xml
   * @param typeElement type de l'élément
   * @param fonds       fonds de l'élément
   * @return le chemin vers le fichier pdf de la circulaire si le document donné est une
   * circulaire, null sinon
   */
  public static String getCheminFichierPdfCirculaire(Document document,
                                                     TypeElementEnum typeElement, FondsEnum fonds) {
    String xPath = null;
    String cheminFichierPdfCirculaire = null;

    if (!FondsEnum.CIRCULAIRE.equals(fonds)) {
      throw new IllegalArgumentException("L'élément donné n'est pas du fonds CIRCULAIRE");
    }

    try {
      if (TypeElementEnum.CIRCULAIRE.equals(typeElement)) {
        xPath = XPATH_FICHIER_PDF_CIRCULAIRE;
      }

      if (document != null && xPath != null) {
        cheminFichierPdfCirculaire = executerXPath(document, xPath);
      }
    } catch (Exception e) {
      logger.error(
        "== getCheminFichierPdfCirculaire == Erreur lors de la récupération du chemin vers le fichier pdf de la circulaire");
    }

    return cheminFichierPdfCirculaire;
  }

  /**
   * Retourne la valeur de la balise ETAT (ou assimilé) du document donné
   *
   * @param document Document XML
   * @return La valeur de la balise ETAT, null sinon
   */
  public static String getEtat(Document document, TypeElementEnum typeElement, FondsEnum fonds) {
    String state = null;
    String xPath = null;

    try {
      if (TypeElementEnum.CIRCULAIRE.equals(typeElement) && FondsEnum.CIRCULAIRE.equals(fonds)) {
        xPath = XPATH_ETAT_CIRCULAIRE;
      }

      if (document != null && xPath != null) {
        state = executerXPath(document, xPath);
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la récupération de l'état dans le document XML");
    }

    return state;
  }

  /**
   * Retourne le nom du fichier circulaire à partir du numéro de la circulaire
   *
   * @param number numéro de la circulaire
   * @return le nom du fichier de la circulaire si le numéro fourni n'est pas null, null sinon
   */
  public static String getFilenameFromCirculaireNumber(String number, String extension) {
    if (number != null) {
      if (extension == null) {
        extension = XML_EXTENSION;
      }

      return CIRCULAIRE_FILENAME_START + "_" + number + extension;
    }

    return null;
  }

  /**
   * Retourne l'id du fichier circulaire
   *
   * @param filename nom du fichier circulaire
   * @return l'id du fichier circulaire si le paramètre donné n'est pas null, null sinon
   */
  public static String getCirculaireIdFromCirculaireFilename(String filename) {
    if (filename != null) {
      if (filename.startsWith(CIRCULAIRE_FILENAME_START + "_")) {
        Matcher matcher = Pattern.compile(CIRCULAIRE_FILE_ID_REGEX).matcher(filename);
        String id = null;

        if (matcher.find()) {
          id = matcher.group(1);
        }

        return id;
      } else {
        return null;
      }
    } else {
      return null;
    }
  }

  /**
   * Récupère la date de début d'un élément.
   *
   * @param document    document dans lequel chercher la date
   * @param typeElement type de l'élément, permet de déterminer le chemin XPATH vers la balise
   * @param elementId   l'identifiant de l'élément pour tracer dans les logs
   * @return un optional avec la date de début si trouvée sinon un optional vide
   */
  public static Optional<Date> getDateDebut(Document document, TypeElementEnum typeElement,
                                            String elementId) {
    try {
      return extractDateVigueurFromXml(document, typeElement, XPATH_DATE_DEBUT_TAG);
    } catch (DeltaModeException e) {
      logger.error("Impossible de lire la date de début pour l'objet {} : {}", elementId,
        e.getMessage());
    }
    return Optional.empty();
  }

  /**
   * Récupère la date de fin d'un élément.
   *
   * @param document    document dans lequel chercher la date
   * @param typeElement type de l'élément, permet de déterminer le chemin XPATH vers la balise
   * @param elementId   l'identifiant de l'élément pour tracer dans les logs
   * @return un optional avec la date de fin si trouvée sinon un optional vide
   */
  public static Optional<Date> getDateFin(Document document, TypeElementEnum typeElement,
                                          String elementId) {
    try {
      return extractDateVigueurFromXml(document, typeElement, XPATH_DATE_FIN_TAG);
    } catch (DeltaModeException e) {
      logger.error("Impossible de lire la date de fin pour l'objet {} : {}", elementId,
        e.getMessage());
    }
    return Optional.empty();
  }

  /**
   * Extrait une date de vigueur d'un fichier XML.
   *
   * @param document    document dans lequel chercher la date
   * @param typeElement type de l'élément, permet de déterminer le chemin XPATH vers la balise
   * @param tagName     nom de la balise contenant la date
   * @return un optional avec la date si trouvée sinon un optional vide
   * @throws DeltaModeException si la balise existe et contient du texte mais le format de la date est incorrect
   *                            dans le XML
   */
  public static Optional<Date> extractDateVigueurFromXml(Document document,
                                                         TypeElementEnum typeElement, String tagName) throws DeltaModeException {
    switch (typeElement) {
      case ARTICLE:
        return executeXPathDateRequest(document, XPATH_DATE_VIGUEUR_ARTICLE_PATH + tagName);
      case SECTION_TA:
        return executeXPathDateRequest(document, XPATH_DATE_VIGUEUR_SECTION_PATH + tagName);
      case TEXTE:
        if (document != null && document.getDocumentElement() != null && XML_TEXTE_VERSION_ROOT_TAGNAME
          .equals(document.getDocumentElement().getTagName())) {
          return executeXPathDateRequest(document, XPATH_DATE_VIGUEUR_TEXTE_PATH + tagName);
        }
        break;
      default:
        break;
    }
    return Optional.empty();
  }

  /**
   * Extrait une date d'un fichier XML.
   *
   * @param document        document dans lequel chercher la date
   * @param xPathExpression requête XPATH menant à la date à extraire
   * @return un optional avec la date si trouvée sinon un optional vide
   * @throws DeltaModeException si la balise existe et contient du texte mais le format de la date est incorrect
   *                            dans le XML
   */
  public static Optional<Date> executeXPathDateRequest(Document document, String xPathExpression)
    throws DeltaModeException {
    Date extractedDate = null;
    String extractedDateAsString = executerXPath(document, xPathExpression);
    if (StringUtils.isNotBlank(extractedDateAsString)) {
      try {
        extractedDate = LegifranceDateUtils.asDate(extractedDateAsString);
      } catch (IllegalStateException e) {
        String error = String.format("La balise XML %s ne contient pas une date valide %s",
          xPathExpression, extractedDateAsString);
        throw new DeltaModeException(error, e);
      }
    }
    return Optional.ofNullable(extractedDate);
  }

  /**
   * Retourne un des ids texte KALI du document XML
   *
   * @param document    Document XML
   * @param typeElement Type de l'élément (texte, article, section,...)
   * @param fonds       Fonds de l'élément traité
   * @return Un des ids texte KALI
   */
  public static String getIdTexteKali(Document document, TypeElementEnum typeElement,
                                      FondsEnum fonds) {
    String idTexte = null;
    String xPathId = null;

    if (!FondsEnum.KALI.equals(fonds)) {
      throw new IllegalArgumentException("L'élément donné n'est pas du fonds KALI");
    }

    try {
      switch (typeElement) {
        case TEXTE:
          xPathId = XPATH_ELEMENT_ID;
          break;
        case SECTION_TA:
        case ARTICLE:
          xPathId = "/*/CONTEXTE/TEXTE/TITRE_TXT/@id_txt[starts-with(., 'KALI')]";
          break;
        default:
          break;
      }

      if (document != null && xPathId != null) {
        idTexte = executerXPath(document, xPathId);
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la récupération de l'id KALI");
    }

    return idTexte;
  }

}
