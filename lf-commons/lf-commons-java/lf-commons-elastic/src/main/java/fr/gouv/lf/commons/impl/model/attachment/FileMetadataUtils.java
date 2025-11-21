package fr.gouv.lf.commons.impl.model.attachment;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.PdfOrigin;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;

public class FileMetadataUtils {

  private static final String DATE_FORMAT = "yyyyMMdd";
  private static final String ANQUE_DIR_PREFIX = "anq";
  private static final String SENQUE_DIR_PREFIX = "seq";

  private FileMetadataUtils() {

  }

  public static FileMetadata createFileMetadateFromFileName(String fileName, String filePath) {
      FileMetadata fileMetadata = new FileMetadata();

      Pattern pattern = Pattern.compile("([\\D]*)_");
      Matcher matcher = pattern.matcher(fileName);
      if (matcher.find()) {
        String prefix = matcher.group(1);
        if ("TB".equals(prefix)) {
            fillFileMetaDateForTB(fileName, fileMetadata);
        } else if ("JO_NA".equals(prefix)) {
            fillFileMetaDataForJONA(fileName, fileMetadata);
        } else if ("joe".equals(prefix)) {
            fillFileMetaDateForJOEA(fileName, fileMetadata);
        } else if ("dae".equals(prefix)) {
            fillFileMetaDateForDAE(fileName, fileMetadata);
        } else if ("cir".equals(prefix)) {
            fillFileMetaDateForCIRC(fileName, fileMetadata);
        } else if (filePath.contains(PdfOrigin.JO_PAT.name())) {
            fillFileMetaDateForJOPAT(fileName, fileMetadata);
        } else if ("SENAT".equals(prefix) || "AN".equals(prefix)) {
          fillFileMetaDateForDebat(prefix, fileMetadata);
        } else if (ANQUE_DIR_PREFIX.equals(prefix) || SENQUE_DIR_PREFIX.equals(prefix)) {
          fillFileMetaDateForQE(prefix, fileMetadata, fileName);
        } else if(fileName.startsWith("boc") || fileName.startsWith("CCO")) {
          fillFileMetaDataForBocc(prefix, fileMetadata, fileName);
        }else if(fileName.startsWith("bdmr")) {
          fillFileMetaDataForBodmr(prefix, fileMetadata, fileName);
        }
    } else if (isLegiOfKaliPdf(fileName)) {
      if (fileName.startsWith(PdfOrigin.LEGI.name())) {
        genericFillFileMetaData(fileMetadata, "legi", PdfOrigin.LEGI.name(), fileName);
      } else if (fileName.startsWith(PdfOrigin.KALI.name())) {
        genericFillFileMetaData(fileMetadata, "kali", PdfOrigin.KALI.name(), fileName);
      }
    }

      return fileMetadata;
  }

  private static boolean isLegiOfKaliPdf(String fileName) {
    return StringUtils.isNotEmpty(fileName)
        && (fileName.startsWith(PdfOrigin.LEGI.name()) || fileName.startsWith(PdfOrigin.KALI.name()));
    }

  private static void fillFileMetaDateForDAE(String fileName, FileMetadata fileMetadata) {
      Pattern pattern = Pattern.compile("([\\D]*)_([\\d]{8})_([\\d]{4})_([\\d]{4})");
      Matcher matcher = pattern.matcher(fileName);
      if (matcher.find()) {
        fileMetadata.setType(matcher.group(1));
        fileMetadata.setDatePubli(LegifranceDateUtils.asDate(matcher.group(2), DATE_FORMAT));
        fileMetadata.setNum(StringUtils.leftPad(matcher.group(3), 4, "0"));
        fileMetadata.setComplementNumber(StringUtils.leftPad(matcher.group(4), 4, "0"));
        fileMetadata.setOrigine(PdfOrigin.DAE.name());
      }
  }


  private static void fillFileMetaDateForJOEA(String fileName, FileMetadata fileMetadata) {
      Pattern patternText = Pattern.compile("([\\D]*)_([\\d]{8})_([\\d]{4})_([\\d]{4})");
      Pattern patternJoEa = Pattern.compile("([\\D]*)_([\\d]{8})_([\\d]{4})_(p[\\d]{3})");
      Pattern patternJoInap = Pattern.compile("([\\D]*)_([\\d]{8})_([\\d]{1,4})_(c[\\d]{3})");
      Matcher matcher = patternText.matcher(fileName);
      if (matcher.find()) {
        fileMetadata.setType(matcher.group(1));
        fileMetadata.setDatePubli(LegifranceDateUtils.asDate(matcher.group(2), DATE_FORMAT));
        fileMetadata.setNum(StringUtils.leftPad(matcher.group(3), 4, "0"));
        fileMetadata.setComplementNumber(StringUtils.leftPad(matcher.group(4), 4, "0"));
        fileMetadata.setOrigine(PdfOrigin.JOE_TEXTE.name());
      } else {
        matcher = patternJoEa.matcher(fileName);
        if (matcher.find()) {
            fileMetadata.setType(matcher.group(1));
            fileMetadata.setDatePubli(LegifranceDateUtils.asDate(matcher.group(2), DATE_FORMAT));
            fileMetadata.setNum(StringUtils.leftPad(matcher.group(3), 4, "0"));
            fileMetadata.setOrigine(PdfOrigin.JOE.name());
        } else {
            matcher = patternJoInap.matcher(fileName);
            if (matcher.find()) {
              fileMetadata.setType(matcher.group(1));
              fileMetadata.setDatePubli(LegifranceDateUtils.asDate(matcher.group(2), DATE_FORMAT));
              fileMetadata.setNum(StringUtils.leftPad(matcher.group(3), 4, "0"));
              fileMetadata.setOrigine(PdfOrigin.JOE_INAP.name());
            }
        }
      }
  }

  private static void fillFileMetaDateForJOPAT(String fileName, FileMetadata fileMetadata) {
      Pattern pattern = Pattern.compile("([\\D]*)_([\\d]{8})_([\\d]{1,4})");
      Matcher matcher = pattern.matcher(fileName);
      if (matcher.find()) {
        fileMetadata.setType(matcher.group(1));
        fileMetadata.setDatePubli(LegifranceDateUtils.asDate(matcher.group(2), DATE_FORMAT));
        fileMetadata.setNum(StringUtils.leftPad(matcher.group(3), 4, "0"));
        fileMetadata.setOrigine(PdfOrigin.JO_PAT.name());
      }
  }

  private static void fillFileMetaDateForCIRC(String fileName, FileMetadata fileMetadata) {
      fileMetadata.setType("cir");
      fileMetadata.setOrigine(PdfOrigin.CIRC.name());
  }

  private static void fillFileMetaDataForJONA(String fileName, FileMetadata fileMetadata) {
      Pattern pattern = Pattern.compile("([\\D]*)_([\\d]{8})_([\\d]{1,4})_([\\d])");
      Matcher matcher = pattern.matcher(fileName);
      if (matcher.find()) {
        fileMetadata.setType(matcher.group(1));
        fileMetadata.setDatePubli(LegifranceDateUtils.asDate(matcher.group(2), DATE_FORMAT));
        fileMetadata.setNum(StringUtils.leftPad(matcher.group(3), 4, "0"));
        fileMetadata.setComplementNumber(StringUtils.leftPad(matcher.group(4), 4, "0"));
        fileMetadata.setOrigine(PdfOrigin.JO_PAT.name());
      }
  }

  private static void fillFileMetaDateForTB(String fileName, FileMetadata fileMetadata) {
      Pattern pattern = Pattern.compile("([\\D]*)_([\\d]{4})_([\\w]+)");
      Matcher matcher = pattern.matcher(fileName);
      if (matcher.find()) {
        fileMetadata.setDatePubli(LegifranceDateUtils.asDate(matcher.group(2), "yyyy"));
        fileMetadata.setType(matcher.group(3));
        fileMetadata.setOrigine(PdfOrigin.TB.name());
      }
  }

  /**
   *
   * @param fileName
   * @param fileMetadata
   */
  private static void fillFileMetaDateForDebat(String prefix, FileMetadata fileMetadata) {
    fileMetadata.setType(prefix);
    fileMetadata.setOrigine(PdfOrigin.DEBAT.name());
  }

  /**
   * Methode permettant de preciser l'origine et le type de PDF a recuperer pour les questions ecrites parlementaires.
   *
   * @param fileName Nom du document.
   * @param fileMetadata Metadonnees associees.
   */
  private static void fillFileMetaDateForQE(String prefix, FileMetadata fileMetadata, String fileName) {
    final String regexAnqueSenquePdfFileName = "([a-z]*)([_]{1})([0-9]*)([_]{1})([0-9]*)([_]{1})([a-z0-9]*)(.pdf)(.pdf)";
    fileMetadata.setType(prefix);
    fileMetadata.setOrigine(PdfOrigin.QE.name());
    // Pour le service de consultation du PDF : pas de valorisation du pathToFile pour le service de consultation/telechargement du PDF.
    if(!fileName.matches(regexAnqueSenquePdfFileName)) {
      // Pour l'indexation du PDF.
      String subDirQep = ANQUE_DIR_PREFIX.equals(prefix) ? "ANQUE" : "SENQUE";
      String dirArchiveName = FilenameUtils.getBaseName(fileName);
      String[] tokens = dirArchiveName.split("_");
      String treeSubDirs = subDirQep + File.separator + tokens[1] + File.separator + tokens[2] + File.separator
          + tokens[3];
      fileMetadata.setPathToFile("/ANQUE_SENQUE" + File.separator +  treeSubDirs + File.separator + dirArchiveName + File.separator + fileName);
    }
  }

  /**
   * Methode permettant de preciser l'origine et le type de PDF a recuperer pour les BOCC.
   *
   * @param prefix Prefixe du document.
   * @param fileName Nom du document.
   * @param fileMetadata Metadonnees associees.
   */
  private static void fillFileMetaDataForBocc(String prefix, FileMetadata fileMetadata, String fileName) {
    final String regexBoccPdfFileName = "([a-zA-Z]*)([_]{1})([0-9]*)([_]{1})([0-9]*)([_]{1})([a-z0-9]*)(.pdf)(.pdf)";
    fileMetadata.setType(prefix);
    fileMetadata.setOrigine(PdfOrigin.BOCC.name());

    if(!fileName.matches(regexBoccPdfFileName)) {
      StringBuilder dirTree = new StringBuilder();
      String[] tokens = FilenameUtils.getBaseName(fileName).split("_");
      if(tokens != null) {
        String treeSubDirs = "BOCC" + File.separator + tokens[1].substring(0, 4) + File.separator
            + tokens[1].substring(4, 8) + File.separator + "bocc" + File.separator + fileName;
        dirTree.append(File.separator)
        .append(treeSubDirs);
        fileMetadata.setPathToFile(dirTree.toString());
      }
    }
  }

  /**
   * Methode permettant de preciser l'origine et le type de PDF a recuperer pour les BODMR.
   *
   * @param prefix Prefixe du document.
   * @param fileName Nom du document.
   * @param fileMetadata Metadonnees associees.
   */
  private static void fillFileMetaDataForBodmr(String prefix, FileMetadata fileMetadata, String fileName) {
    final String regexBodmrPdfFileName = "([\\D]*)_([\\d]{8})_([\\d]{4})_([\\d]{4})";
    fileMetadata.setType(prefix);
    fileMetadata.setOrigine(PdfOrigin.BODMR.name());

    if(!fileName.matches(regexBodmrPdfFileName)) {
      StringBuilder dirTree = new StringBuilder();
      String[] tokens = FilenameUtils.getBaseName(fileName).split("_");
      if(tokens != null) {
        String treeSubDirs = "BODMR" + File.separator + tokens[1].substring(0, 4) + File.separator
            + tokens[1].substring(4, 8) + File.separator + fileName;
        dirTree.append(File.separator)
        .append(treeSubDirs);
        fileMetadata.setPathToFile(dirTree.toString());
        fileMetadata.setDatePubli(LegifranceDateUtils.asDate(tokens[1], DATE_FORMAT));
        fileMetadata.setNum(StringUtils.leftPad(tokens[2], 4, "0"));
      }
    }
  }

  /**
   *
   * @param fileMetadata
   * @param prefix
   * @param pdfOriginStr
   * @param fileName
   */
  private static void genericFillFileMetaData(FileMetadata fileMetadata, String prefix, String pdfOriginStr, String fileName) {
    final String regexPdfFileNameToDl = "([a-zA-Z0-9]*)(.pdf)(.pdf)";
    fileMetadata.setType(prefix);
    fileMetadata.setOrigine(pdfOriginStr);
    if(!fileName.matches(regexPdfFileNameToDl)) {
      fileMetadata.setPathToFile(createTreePath(fileName));
    }
  }

  /**
   * Methode permettant de creer l'arborescence de repertoires a partir du nom du fichier.
   *
   * @param fileName Nom du fichier PDF cible.
   * @return Arborescence de repertoires construite a partir du nom du fichier.
   */
  public static String createTreePath(String fileName) {
    StringBuilder computedTreePath =  new StringBuilder();
    if (StringUtils.isNotEmpty(fileName)) {
      // Suppression de l'extension.
      String fileNameNoExt = FilenameUtils.removeExtension(fileName);
      // Extraction du nom du repertoire root.
      String root = Fond.getRootElement(fileNameNoExt);
      if(StringUtils.isNotEmpty(root)) {
        computedTreePath.append(File.separator)
          .append(root);
        String childs = fileNameNoExt.substring(root.length(), fileNameNoExt.length());
        String firstChild = childs.substring(0, 4);
        computedTreePath.append(File.separator)
          .append(firstChild);
        childs = childs.substring(firstChild.length(), childs.length());
        // Ajout d'un delimiteur a chaque duo de caracteres.
        computedTreePath.append(File.separator)
          .append(addDelimiter(childs, "2", "/"))
          .append(fileNameNoExt)
          .append(File.separator)
          .append(fileName);
      }
    }
    return computedTreePath.toString();
  }

  /**
   * Methode permettant d'ajouter un delimiteur pour un interval donne dans une
   * chaine de caracteres.
   *
   * @param chain Chaine de caracteres cible.
   * @param interval Interval d'ajout du delimiteur.
   * @param delimiter Delimiteur cible (e.g /).
   * @return Chaine contenant un nombre donne de delimiteurs.
   */
  private static String addDelimiter(String chain, String interval, String delimiter) {
    return chain.replaceAll("(.{" + interval + "})", "$1" + delimiter).trim();
  }

}
