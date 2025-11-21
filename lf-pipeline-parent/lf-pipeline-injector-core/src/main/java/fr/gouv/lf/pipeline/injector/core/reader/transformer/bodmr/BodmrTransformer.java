package fr.gouv.lf.pipeline.injector.core.reader.transformer.bodmr;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.bodmr.EsBodmrText;
import fr.gouv.lf.commons.impl.model.bodmr.EsGlobalBodmr;
import fr.gouv.lf.pipeline.injector.core.generated.bodmr.BDMRTextes;
import fr.gouv.lf.pipeline.injector.core.generated.bodmr.TTexteBDMR;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.XmlToEsTransformer;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class BodmrTransformer implements XmlToEsTransformer<BDMRTextes, EsGlobalBodmr>  {


  /** Logger. */
  private static final Logger logger = LoggerFactory.getLogger(BodmrTransformer.class);
  private static final String DATE_BODMR_PATTERN = "yyyyMMdd";
  private static final String REGEX_DATE_BODMR_PATTERN = "^\\d{8}";
  private static final Pattern patternDate = Pattern.compile(REGEX_DATE_BODMR_PATTERN);
  private static final String DATE_TARGET_CONVERT_PATTERN = "yyyy-MM-dd HH:mm:ss.SSSZ";

  private static class BodmrTransformerHolder {
    private static final BodmrTransformer INSTANCE = new BodmrTransformer();

    private BodmrTransformerHolder() {
    }
  }

  /**
   * Methode permettant de recuperer une instance de {@link BodmrTransformer}.
   *
   * @return Une instance de {@link BodmrTransformer}.
   */
  public static BodmrTransformer getInstance() {
    return BodmrTransformerHolder.INSTANCE;
  }


  @Override
  public EsGlobalBodmr transform(BDMRTextes mappedXml) {

    EsGlobalBodmr esGlobalBodmr = new EsGlobalBodmr();
    EsBodmrText esBodmrText = new EsBodmrText();

    TTexteBDMR texteBDMR = mappedXml.getTexteBDMR();

    if(texteBDMR != null) {

      esBodmrText.setDateBodmr(LegifranceDateUtils.asDate(changeDateFormat(texteBDMR.getDateBDMR())));

      try {
        esBodmrText.setNumber(String.valueOf(texteBDMR.getNumeroBDMR()));
      } catch (Exception e) {
        String errorMsg = "Erreur lors de la transformation du BODMR , la valeur présente au niveau de l'XML ne respecte pas le format attendu au niveau de la balise NumeroBDMR, Valeur trouvée : " + texteBDMR.getNumeroBDMR();
        logger.error(errorMsg);
        throw new IllegalArgumentException(errorMsg);
      }
      try {
        esBodmrText.setPdfName(texteBDMR.getPdfJoint());
      } catch (Exception e) {
        String errorMsg = "Erreur lors de la transformation du BODMR , la valeur présente au niveau de l'XML ne respecte pas le format attendu au niveau de la balise pdfJoint, Valeur trouvée : " + texteBDMR.getPdfJoint();
        logger.error(errorMsg);
        throw new IllegalArgumentException(errorMsg);
      }

      if (texteBDMR.getBDMR() == null) {
        String errorMsg = "Erreur lors de la transformation du BODMR , la valeur présente au niveau de l'XML ne respecte pas la valeur attendu au niveau de la balise BDMR, Valeur trouvée : " + texteBDMR.getBDMR();
        logger.error(errorMsg);
        throw new IllegalArgumentException(errorMsg);
      }
      esBodmrText.setTypeOfBodmr(texteBDMR.getBDMR().name());

      logger.info("Transformation du bodmr n°{} , avec DateBDMR : {} , pdfJoint: {}, BDMR : {}", esBodmrText.getNumber(), esBodmrText.getDateBodmr(), esBodmrText.getPdfName(), esBodmrText.getTypeOfBodmr());
      esGlobalBodmr.setBodmrTexts(esBodmrText);
    }

    return esGlobalBodmr;
  }

  /**
   * Methode permettant de passer une date cible du format {@code "yyyyMMdd"} au format {@code yyyy-MM-dd HH:mm:ss.SSSZ}.
   *
   * @param dateBDMR Date de BODMR au format {@code String}.
   * @return La date au format {@code yyyy-MM-dd HH:mm:ss.SSSZ}.
   */
  private String changeDateFormat(String dateBDMR) {
    String formattedDateStr = null;
    if(StringUtils.isNotEmpty(dateBDMR)) {
      Matcher matcher = patternDate.matcher(dateBDMR);
      if(!matcher.matches()){
        String errorMsg = "Erreur lors de la transformation du BODMR , la date de la balise dateBDMR présente au niveau de l'XML ne respecte pas le format attendu yyyyMMDD, Valeur trouvée : " + dateBDMR;
        logger.error(errorMsg);
        throw new IllegalArgumentException(errorMsg);
      }
      SimpleDateFormat sdf = new SimpleDateFormat(DATE_BODMR_PATTERN);
      try {
        Date computedDate = sdf.parse(dateBDMR);
        sdf.applyPattern(DATE_TARGET_CONVERT_PATTERN);
        formattedDateStr = sdf.format(computedDate).replaceAll("([+]{1})([0])([0-9]{3})", "+0000");
      } catch (ParseException e) {
        logger.error("Erreur survenue lors de la conversion en date de {} : {}", dateBDMR, e);
      }
    }
    return formattedDateStr;
  }


}
