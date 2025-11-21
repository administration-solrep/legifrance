package fr.gouv.lf.pipeline.injector.core.reader.transformer.bocc;

import fr.gouv.lf.commons.core.enums.TypeDepartmentBocc;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.bocc.EsGlobalBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsTextBocc;
import fr.gouv.lf.pipeline.injector.core.exceptions.TransformationException;
import fr.gouv.lf.pipeline.injector.core.generated.bocc.*;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.XmlToEsTransformer;
import org.apache.commons.lang.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Transformer du mapping du fichier XML vers une liste d'objets {@link EsParutionBocc}.
 *
 * @author Sopra-Steria.
 */
public class BoccTransformer implements XmlToEsTransformer<PARUTIONJOBOCC, EsParutionBocc> {

  /** Logger. */
  private static final Logger logger = LoggerFactory.getLogger(BoccTransformer.class);
  /** Pattern de date pour le BOCC.*/
  private static final String DATE_BOCC_PATTERN = "ddMMyyyy";
  private static final String DATE_BOCC_PATTERN_WITH_DELIMITERS = "dd/MM/yyyy";
  private static final String DATE_TARGET_CONVERT_PATTERN = "yyyy-MM-dd HH:mm:ss.SSSZ";

  // Constructeur prive.
  private BoccTransformer() {

  }

  private static class BoccTransformerHolder {
    private static final BoccTransformer INSTANCE = new BoccTransformer();

    private BoccTransformerHolder() {
    }
  }

  /**
   * Methode permettant de recuperer une instance de {@link BoccTransformer}.
   *
   * @return Une instance de {@link BoccTransformer}.
   */
  public static BoccTransformer getInstance() {
    return BoccTransformerHolder.INSTANCE;
  }

  @Override
  public EsParutionBocc transform(PARUTIONJOBOCC mappedXml) {
    EsParutionBocc esBocc = new EsParutionBocc();
    EsGlobalBocc esGlobalBocc = new EsGlobalBocc();
    List<EsTextBocc> esBocctexts = new ArrayList<>();

    String dateParution = mappedXml.getDateparution();
    String numParution = mappedXml.getNumparution();

    if(StringUtils.isNotEmpty(numParution) && StringUtils.isNotEmpty(dateParution)) {
      esGlobalBocc.setDateParution(LegifranceDateUtils.asDate(changeDateFormat(dateParution)));
      esGlobalBocc.setNumParution(numParution);
      // Controle car pas de PDF global avant 2011.
      if(isAfter2011(dateParution)) {
        esGlobalBocc.setFileName("boc_" + numParution + "_0001_p000.pdf");
      }
      esBocc.setGlobalBocc(esGlobalBocc);
    }

    // Traitement du bloc reserve au ministere de l'agriculture (AGR).
    if (mappedXml.getAGR() != null && mappedXml.getAGR().getCONVAVENANTSACCORDS() != null
      && !mappedXml.getAGR().getCONVAVENANTSACCORDS().getANNONCEREF().isEmpty()) {
      List<ANNONCEREF> annoncesRefs = mappedXml.getAGR().getCONVAVENANTSACCORDS().getANNONCEREF();
      transformAnnoncesRefs(annoncesRefs, esBocctexts, Boolean.FALSE, Boolean.TRUE);
    }

    // Traitement du bloc reserve au ministere du travail (TRA).
    if (mappedXml.getTRA() != null && mappedXml.getTRA().getAVENANTSACCORDS() != null
      && !mappedXml.getTRA().getAVENANTSACCORDS().getANNONCEREF().isEmpty()) {
      List<ANNONCEREF> annoncesRefs = mappedXml.getTRA().getAVENANTSACCORDS().getANNONCEREF();
      transformAnnoncesRefs(annoncesRefs, esBocctexts, Boolean.TRUE, Boolean.FALSE);
    }

    esBocc.setTexts(esBocctexts);
    return esBocc;
  }

  /**
   * Methode permettant la transformation complete des blocs ANNONCESREFS dans les XMLs des BOCC.
   *
   * @param annoncesRefs Bloc contenant les elements des gestion, brochure etc
   * @param esBocctexts Liste de textes unitaires BOCC transformes.
   * @param isTra {@code true} si le texte BOCC cible est emis par le ministere du travail, {@code false} sinon.
   * @param isAgr {@code true} si le texte BOCC cible est emis par le ministere de l'agriculture, {@code true} sinon.
   */
  private void transformAnnoncesRefs(List<ANNONCEREF> annoncesRefs, List<EsTextBocc> esBocctexts, final boolean isTra, final boolean isAgr) {
    annoncesRefs.forEach(annonceRef -> {
      EsTextBocc esBocctext = transformToEsTextBocc(annonceRef, isTra, isAgr);
      if(esBocctext != null) {
        esBocctexts.add(esBocctext);
      }
    });
  }

  /**
   * Methode permettant de passer une date cible du format {@code "ddMMyyyy"} au format {@code yyyy-MM-dd HH:mm:ss.SSSZ}.
   *
   * @param dateParutionStr Date de parution au format {@code String}.
   * @return La date au format {@code yyyy-MM-dd HH:mm:ss.SSSZ}.
   */
  private String changeDateFormat(String dateParutionStr) {
    String formattedDateStr = null;
    if(StringUtils.isNotEmpty(dateParutionStr)) {
      SimpleDateFormat sdf = new SimpleDateFormat(DATE_BOCC_PATTERN);
      try {
        Date computedDate = sdf.parse(dateParutionStr);
        sdf.applyPattern(DATE_TARGET_CONVERT_PATTERN);
        formattedDateStr = sdf.format(computedDate).replaceAll("([+]{1})([0])([0-9]{3})", "+0000");
      } catch (ParseException e) {
        logger.error("Erreur survenue lors de la conversion en date de {} : ", dateParutionStr, e);
      }
    }
    return formattedDateStr;
  }

  /**
   * Methode permettant de mapper le contenu d'une {@link ANNONCEREF} -> {@link EsTextBocc}.
   *
   * @param annonceRef Objet contenant les infos d'un texte BOCC.
   * @param isTra {@code true} si le texte BOCC cible est emis par le ministere du travail, {@code false} sinon.
   * @param isAgr {@code true} si le texte BOCC cible est emis par le ministere de l'agriculture, {@code true} sinon.
   * @return Le contenu d'une {@link ANNONCEREF} mappe au format {@link EsTextBocc}.
   */
  private EsTextBocc transformToEsTextBocc(ANNONCEREF annonceRef, boolean isTra, boolean isAgr) {
    EsTextBocc esTextBocc = new EsTextBocc();

    // Traitement du bloc de gestion.
    GESTION gestionBlock = annonceRef.getGESTION();

    NOMHTML nomHtmlBlock = gestionBlock.getNOMHTML();
    if(nomHtmlBlock != null && StringUtils.isNotEmpty(nomHtmlBlock.getContent())) {
      esTextBocc.setFileName(nomHtmlBlock.getContent());
    }

    TEXTETITRE texteTitreBlock = gestionBlock.getTEXTETITRE();
    if(texteTitreBlock != null && StringUtils.isNotEmpty(texteTitreBlock.getContent())) {
      String extractedTitle = texteTitreBlock.getContent();
      // Suppression de certains caracteres presentant dans les vieux XML BOCC.
      if(extractedTitle.contains("�") || extractedTitle.contains("▒")) {
        extractedTitle = Normalizer.normalize(extractedTitle, Normalizer.Form.NFD).replaceAll( "[^\\p{ASCII}]", StringUtils.EMPTY);
      }
      byte[] b = extractedTitle.getBytes(StandardCharsets.UTF_8);
      extractedTitle = new String(b, StandardCharsets.UTF_8);
      esTextBocc.setTitle(extractedTitle);
    }

    // [ALM/948] : ajout du champ ENTETETITRE aux données a indexer
    ENTETETITRE texteEnteteTitreBlock = gestionBlock.getENTETETITRE();
    if(texteEnteteTitreBlock != null && StringUtils.isNotEmpty(texteEnteteTitreBlock.getContent())) {
      String extractedEnteteTitre = texteEnteteTitreBlock.getContent();
      // Suppression de certains caracteres presentant dans les vieux XML BOCC.
      if(extractedEnteteTitre.contains("�") || extractedEnteteTitre.contains("▒")) {
        extractedEnteteTitre = Normalizer.normalize(extractedEnteteTitre, Normalizer.Form.NFD).replaceAll( "[^\\p{ASCII}]", StringUtils.EMPTY);
      }
      byte[] b = extractedEnteteTitre.getBytes(StandardCharsets.UTF_8);
      extractedEnteteTitre = new String(b, StandardCharsets.UTF_8);
      esTextBocc.setEnteteTitle(extractedEnteteTitre);
    }

    TEXTEDATE texteDateBlock = gestionBlock.getTEXTEDATE();
    if(texteDateBlock != null && StringUtils.isNotEmpty(texteDateBlock.getContent())){
      String computedDate = computeTexteDate(texteDateBlock.getContent());
      if(StringUtils.isNotEmpty(computedDate)) {
        esTextBocc.setTexteDate(LegifranceDateUtils.asDate(computedDate));
      }
    }

    try {
      esTextBocc.setDepartment(computeTypeDepartmentBocc(isTra, isAgr, esTextBocc.getFileName()));
    } catch (TransformationException e) {
      // Si un texte unitaire BOCC ne comporte pas d'emetteur connu, il
      // ne peut pas etre affiche.
      logger.error("Le texte unitaire {} n'est pas ajouté à la liste des BOCC unitaires affichés", esTextBocc.getFileName());
      return null;
    }

    // [ALM/948] : ajout du champ NUMANN aux données a indexer
    String extractedNumAnn = gestionBlock.getNUMANN().getContent();
    if(StringUtils.isNotEmpty(extractedNumAnn)){
      esTextBocc.setNumAnn( Integer.parseInt(extractedNumAnn));
    }

    // Traitement du bloc de donnees.
    esTextBocc.setIdccs(extractIdccs(annonceRef));
    return esTextBocc;
  }

  /**
   * Methode permettant de valoriser l'emetteur du texte BOCC unitaire en fonction
   * du boolean indiquant la balise parente AGR ou TRA.
   *
   * @param isTra {@code true} si le texte BOCC unitaire est contenue dans une balise TRA.
   * @param isAgr {@code true} si le texte BOCC unitaire est contenue dans une balise AGR.
   * @return L'emetteur du texte BOCC unitaire.
   * @throws TransformationException
   */
  private String computeTypeDepartmentBocc(final boolean isTra, final boolean isAgr, String fileName) throws TransformationException {
    if(isTra) {
      return TypeDepartmentBocc.TRA.getLabel();
    } else if (isAgr) {
      return TypeDepartmentBocc.AGR.getLabel();
    } else {
      throw new TransformationException("Le type d'émetteur pour le texte unitaire BOCC "+ fileName +" n'est ni AGR, ni TRA : non autorisé.");
    }
  }

  /**
   * Methode permettant d'extraire les IDCCS contenus dans les brochures
   * des BOCC unitaires.
   *
   * @param annonceRef Objet contenant l'ensemble des donnees de GESTION et de DONNEES
   * pour des BOCC unitaires.
   * @return Liste des IDCCs lies a un texte unitaire BOCC.
   */
  private List<String> extractIdccs(ANNONCEREF annonceRef) {
    List<DONNEES> datasBlock = annonceRef.getDONNEES();
    List<String> idccs = new ArrayList<>();
    for(DONNEES datas : datasBlock) {
      if(datas.getBROCHURES() != null && !datas.getBROCHURES().getBROCHURE().isEmpty()) {
        for(BROCHURE brochure : datas.getBROCHURES().getBROCHURE()) {
          treatBrochure(brochure, idccs);
        }
      }
    }
    return idccs;
  }

  /**
   * Methode permettant de parcourir la structure de l'objet {@link BROCHURE}.
   *
   * @param brochure Objet {@link BROCHURE} cible.
   * @param idccs Liste des IDCCs a remplir.
   */
  private void treatBrochure(BROCHURE brochure, List<String> idccs) {
    for(Object objBrochure : brochure.getNUMBROCOrENTETEBROCOrAUTRES()) {
      if(objBrochure instanceof CONVENTIONS) {
        CONVENTIONS conventions = (CONVENTIONS) objBrochure;
        if(!conventions.getSECTEURAndCONVENTION().isEmpty()) {
          treatConventions(conventions, idccs);
        }
      }
    }
  }

  /**
   * Methode permettant de parcourir la structure de l'objet {@link CONVENTIONS}
   * afin de completer la liste des IDCCs.
   *
   * @param conventions Objet {@link CONVENTIONS} cible.
   * @param idccs Liste des IDCCs a remplir.
   */
  private void treatConventions(CONVENTIONS conventions, List<String> idccs) {
    for(Object objConventions : conventions.getSECTEURAndCONVENTION()) {
      if(objConventions instanceof CONVENTION) {
        CONVENTION convention = (CONVENTION) objConventions;
        if(convention.getIDCC() != null && StringUtils.isNotEmpty(convention.getIDCC().getContent())) {
          // Ajout et suppression des espaces.
          idccs.add(convention.getIDCC().getContent().replaceAll("\\s+",""));
        }
      }
    }
  }

  /**
   * Methode permettant de verifier qu'un BOCC date d'avant ou apres 2011.
   * Controle necessaire car il n'existe pas de PDF global avant 2011.
   *
   * @param dateParution Date de parution d'un BOCC au format yyyyMMdd.
   * @return {@code true} si la date de parution est apres 2011, {@code false} sinon.
   */
  public boolean isAfter2011(String dateParution) {
    SimpleDateFormat sdf = new SimpleDateFormat(DATE_BOCC_PATTERN);
    Date boccParutionDate;
    try {
      boccParutionDate = sdf.parse(dateParution);
      Date targetDate = sdf.parse("01012011");
      return boccParutionDate.after(targetDate);
    } catch (ParseException e) {
      logger.error("Erreur survenue lors de la verification post 2011 du BOCC : ", e);
    }
    return false;
  }

  /**
   * Methode permettant de calculer la date du texte BOCC selon le format {@code yyyy-MM-dd HH:mm:ss.SSSZ}
   * a partir de la date fournie dans les fichiers XML (qui est complete au sens litteral, e.g 18 Fevrier 2004).
   *
   * @param dateStr Date extraite du texte BOCC.
   * @return La date du texte BOCC selon le format {@code yyyy-MM-dd HH:mm:ss.SSSZ}
   * @throws UnsupportedEncodingException
   */
  private String computeTexteDate(String dateStr) {

    String computedTexteDate = null;
    if (StringUtils.isNotEmpty(dateStr)) {
      // Suppression du premier espace dans la chaine (si present).
      dateStr = dateStr.replaceFirst("^ *", StringUtils.EMPTY);
      // Pour gerer le cas du premier jour du mois.
      if (dateStr.startsWith("1er")) {
        dateStr = dateStr.replace("1er", "1");
      }
      // Gestion des non parutions, pour lesquels le contenu de la balise <DATE_TEXTE>
      // sera vide ou contiendra un espace.
      String[] dateAsArray = StringUtils.isNotBlank(dateStr) ? dateStr.split(" ") : null;
      if (dateAsArray != null) {
        try {
          // Extraction du jour, du mois et de l'annee.
          String day = dateAsArray[0];
          String extractedMonth = dateAsArray[1];
          String month = getTargetMonth(extractedMonth);
          String year =  dateAsArray[2];
          month = generateMonth(month, extractedMonth);

          ZonedDateTime computedDate = LocalDate.of(Integer.parseInt(year), Integer.parseInt(month), Integer.parseInt(day))
            .atStartOfDay(ZoneOffset.UTC);

          computedTexteDate = DateTimeFormatter.ofPattern(DATE_TARGET_CONVERT_PATTERN)
            .format(computedDate)
            .replaceAll("([+]{1})([0])([0-9]{3})", "+0000");

        } catch (DateTimeParseException e) {
          logger.error("Erreur survenue lors de la conversion en date de {} : ", dateStr, e);
        }
      } else {
        logger.info("Cas d'une non parution : pas de DATE_TEXTE");
      }
    }
    return computedTexteDate;
  }

  /**
   * Methode permettant de calculer la date si celle presente dans le fichier XML contient des caracteres indesirables.
   *
   * @param month Mois calcule (peut etre nul si des caracteres indesirables sont presents dans la date du fichier XML.
   * @param extractedMonth Mois extraite de la date presente dans le fichier XML.
   * @return Date au format {@code dd/MM/YYYY}.
   */
  private String generateMonth(String month, String extractedMonth) {
    if (StringUtils.isEmpty(month)) {
    // Necessaire afin de gerer le contenu de certains vieux BOCC.
    if (extractedMonth.contains("�")) {
      extractedMonth = extractedMonth.startsWith("ao") ?
        extractedMonth.replaceAll("[^\\x00-\\x7F]", "û") :
        extractedMonth.replaceAll("[^\\x00-\\x7F]", "é");
      month = getTargetMonth(extractedMonth);
    } else if (extractedMonth.contains("▒")) {
      extractedMonth = extractedMonth.replace("▒", "?");
      month = getMonthIntFromIncompleteMonth(extractedMonth);
    }
    }
    return month;
  }

  /**
   * Methode permettant de retourner le numero du mois correspondant au libelle fourni.
   *
   * @param extractedMonth Libelle du mois present dans la date presente dans le fichier XML.
   * @return Le numero du mois correspondant au libelle fourni.
   */
  private String getTargetMonth(String extractedMonth) {
    String targetMonth = Strings.EMPTY;
    if (StringUtils.isNotEmpty(extractedMonth)) {
      for (Month month : Month.values()) {
        // Choix du style FULL car les dates sont affichees au complet dans les XML des BOCC.
        // Si correspondance avec le libelle du mois, on retourne son numero.
        if (month.getDisplayName(TextStyle.FULL, Locale.FRANCE).equals(extractedMonth)) {
          return String.valueOf(month.getValue());
        }
      }
    }
    return targetMonth;
  }

  /**
   * Methode permettant de fournir un numero de mois avec un libelle de mois incomplet.
   *
   * @param incompleteMonthLabel Libelle de mois incomplet.
   * @return Libelle de mois incomplet.
   */
  private String getMonthIntFromIncompleteMonth(String incompleteMonthLabel) {
    int monthInt = 0;
    if ("d?cembre".equalsIgnoreCase(incompleteMonthLabel)) {
      monthInt = 12;
    } else if ("f?vrier".equalsIgnoreCase(incompleteMonthLabel)) {
      monthInt = 2;
    } else if ("ao?t".equalsIgnoreCase(incompleteMonthLabel)) {
      monthInt = 8;
    }
    return String.valueOf(monthInt);
  }

}
