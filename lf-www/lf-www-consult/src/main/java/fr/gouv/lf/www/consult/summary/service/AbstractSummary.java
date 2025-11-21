package fr.gouv.lf.www.consult.summary.service;

import fr.gouv.lf.commons.core.enums.SummaryFund;
import fr.gouv.lf.www.consult.commons.dto.JSONResult;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * Classe abstraite pour la construction du sommaire de documents.
 *
 * @author Sopra-Steria.
 */
public abstract class AbstractSummary {

  private static final String REF_REQUEST_SUMMARY_FUND = "summaryFund";
  public static final String REF_REQUEST_CID = "cid";
  public static final String REF_REQUEST_TEXTCID = "textCid";
  public static final String REF_REQUEST_ID = "id";
  public static final String REF_REQUEST_SEARCHED_STRING = "searchedString";
  public static final String REF_REQUEST_TEXTID = "textId";
  public static final String REF_REQUEST_DATECODE = "dateCode";
  public static final String REF_REQUEST_SCTCID = "sctCid";
  public static final String REF_REQUEST_ID_CONTAINER = "idConteneur";
  public static final String REF_REQUEST_IS_ABROGATED = "isAbrogated";
  public static final String REF_REQUEST_NUM_RENVOI = "numRenvoi";

  /**
   * Methode permettant de recuperer un parametre dans la map issue d'une requete HTTP
   * a partir de son libelle.
   *
   * @param params Ensemble de parametres contenus dans la requete HTTP.
   * @param label Libelle du parametre cible.
   * @return La valeur du parametre cible.
   */
  protected String getParamValueFromRequest(Map<String, String[]> params, String label) {
    if (MapUtils.isNotEmpty(params) && !params.containsKey(label)) {
      return StringUtils.EMPTY;
    } else {
      return params.get(label)[0];
    }
  }

  /**
   * Methode permettant de recuperer le fonds cible.
   *
   * @param params Ensemble de parametres contenus dans la requete HTTP.
   * @return Le fonds cible.
   */
  protected SummaryFund getSummaryFund(Map<String, String[]> params) {
    return SummaryFund.getSummaryFundFromLabel(getParamValueFromRequest(params, REF_REQUEST_SUMMARY_FUND));
  }

  /**
   * Methode permettant de mettre a jour l'objet contenant les elements
   * relatifs au calcul du sommaire.
   *
   * @param jsonResult Objet portant l'ensemble du sommaire calcule.
   * @param dto Objet contenant les donnees.
   * @param htmlContent Contenu HTML de la page cible.
   */
  protected void computeDefaultJsonResult(JSONResult jsonResult, TextDTO dto, String htmlContent) {
    if(dto != null) {
      jsonResult.setTitle(dto.getTitle());
      if (StringUtils.isNotEmpty(htmlContent)) {
        jsonResult.setContent(htmlContent);
      }
      jsonResult.setCid(dto.getCid());
    }

  }

}
