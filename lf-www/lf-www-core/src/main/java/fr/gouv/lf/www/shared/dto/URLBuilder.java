package fr.gouv.lf.www.shared.dto;

import org.apache.commons.lang3.StringUtils;

import java.text.DateFormat;
import java.util.Date;

public class URLBuilder {
  private static final String SLASH = "/";
  private static final String LODA_DISPLAY_URL = "/loda/id/";
  private static final String JORF_DISPLAY_URL = "/jorf/id/";
  private static final String CETAT_DISPLAY_URL = "/ceta/id/";
  private static final String CONSTIT_DISPLAY_URL = "/cons/id/";
  private static final String JUFI_DISPLAY_URL = "/jufi/id/";
  private static final String JURI_DISPLAY_URL = "/juri/id/";
  private static final String CNIL_DISPLAY_URL = "/cnil/id/";
  private static final String CODE_DISPLAY_URL = "/codes/texte_lc/";
  private static final String SECTION_CODE_DISPLAY_URL = "/codes/section_lc/";
  private static final String LODA_DISPLAY_ID_URL = "/loda/id/";
  private static final String CODE_DISPLAY_ID_URL = "/codes/id/";
  private static final String CODE_ARTICLE_LC_URL = "/codes/article_lc/";
  private static final String JORF_DISPLAY_ID_URL = "/jorf/id/";
  private static final String CIRC_DISPLAY_ID_URL = "/circulaire/id/";
  private static final String ACCO_DISPLAY_ID_URL = "/acco/id/";
  private static final String KALI_DISPLAY_ID_URL = "/conv_coll/id/";
  private static final String KALI_CONT_DISPLAY_IDCC_URL = "/conv_coll/";
  private static final String IS_SUGGEST_TRUE = "?isSuggest=true";

  private URLBuilder() {
    // classe helper pas besoin d'accéder au constructeur
  }

  public static String defineTextUrlForVersion(String id, Base origin, String nature,
                                               Date dateVersion, DateFormat dateFormat) {
    return defineTextUrlForVersion(id, origin, nature,
      dateVersion, false, dateFormat);
  }

  public static String defineTextUrlForVersion(String id, Base origin, String nature,
                                               Date dateVersion, boolean isSuggest, DateFormat dateFormat) {
    String dateVersionStr = dateVersion != null ? dateFormat.format(dateVersion) : StringUtils.EMPTY;
    return defineTextUrlForVersion(id, origin, nature, isSuggest, dateVersionStr,
      !(StringUtils.equals(dateFormat.format(new Date()), dateVersionStr)));
  }

  public static String defineTextUrlForVersion(String id, Base origin, String nature,
                                               boolean isSuggest, String dateVersion, boolean isDateVersionSameDayAsToday) {
    String dateText = StringUtils.EMPTY;
    String url;

    if (StringUtils.isBlank(id) || origin == null) {
      return "";
    }

    if (StringUtils.isNotBlank(dateVersion) && isDateVersionSameDayAsToday) {
      dateText = dateVersion;
    }

    switch (origin) {
      case CETAT:
        url = CETAT_DISPLAY_URL + id;
        break;
      case CNIL:
        url = CNIL_DISPLAY_URL + id;
        break;
      case CONSTIT:
        url = CONSTIT_DISPLAY_URL + id;
        break;
      case JORF:
        url = JORF_DISPLAY_URL + id;
        break;
      case JUFI:
        url = JUFI_DISPLAY_URL + id;
        break;
      case JURI:
        url = JURI_DISPLAY_URL + id;
        break;
      case CIRC:
        url = CIRC_DISPLAY_ID_URL + id;
        break;
      case ACCO:
        url = ACCO_DISPLAY_ID_URL + id;
        break;
      case KALI:
        url = buildURLKaliElemByID(id);
        break;
      case LEGI:
        if ("CODE".equalsIgnoreCase(nature)) {
          url = CODE_DISPLAY_URL + id;
        } else {
          url = LODA_DISPLAY_URL + id;
        }
        if (StringUtils.isNotEmpty(dateText)) {
          url += SLASH + dateText;
        }
        break;
      default:
        url = "";
        break;
    }
    if (isSuggest) {
      url += IS_SUGGEST_TRUE;
    }

    return url;
  }

  public static String defineSectionUrl(String idSection, Base sectionOrigin, String nature,
                                        String idText, Date dateVersion, DateFormat dateFormat) {
    String dateVersionStr = dateVersion != null ? dateFormat.format(dateVersion) : StringUtils.EMPTY;
    return defineSectionUrl(idSection, sectionOrigin, nature,
      idText, dateVersionStr);
  }

  public static String defineSectionUrl(String idSection, Base sectionOrigin, String nature,
                                        String idText, String dateVersion) {
    String url;

    if (StringUtils.isBlank(idSection) || StringUtils.isBlank(idText) || sectionOrigin == null) {
      return "";
    }

    // [ALM-694] ne plus afficher la date au niveau des liens pour tout article en vigueur
    // N'a plus lieu d'être

    switch (sectionOrigin) {

      case JORF:

        url = JORF_DISPLAY_URL + idText + "#" + idSection;
        break;

      case KALI:
        url = buildURLKaliElemByID(idSection);
        break;
      case LEGI:
        if ("CODE".equalsIgnoreCase(nature)) {
          if (StringUtils.isNotBlank(dateVersion)) {
            url = SECTION_CODE_DISPLAY_URL + idText + "/" + idSection + SLASH + dateVersion;
          } else {
            url = SECTION_CODE_DISPLAY_URL + idText + "/" + idSection;
          }

        } else {
          if (StringUtils.isNotBlank(dateVersion)) {
            url = LODA_DISPLAY_URL + idText + SLASH + dateVersion;
          } else {
            url = LODA_DISPLAY_URL + idText;
          }
        }
        url += "#" + idSection;
        break;
      default:
        url = "";
        break;
    }

    return url;
  }

  public static String defineArticleUrlMortNe(String idArticle, Base articleOrigin, String nature, Date dateVersion, DateFormat dateFormat) {
    String url = "";

    if (idArticle != null && dateVersion != null) {

      url = CODE_ARTICLE_LC_URL + idArticle + "/" + dateFormat.format(dateVersion);
    }

    return url;

  }

  public static String defineArticleUrl(String idArticle, Base articleOrigin, String nature,
                                        String idText, String idSection, Date dateVersion, DateFormat dateFormat) {
    Date dateText;
    String url;

    if (StringUtils.isBlank(idArticle) || StringUtils.isBlank(idText) || articleOrigin == null) {
      return "";
    }

    // [ALM-694] ne plus afficher la date au niveau des liens pour tout article en vigueur
    dateText = dateVersion;

    switch (articleOrigin) {

      case JORF:

        url = JORF_DISPLAY_ID_URL + idArticle;
        break;

      case KALI:
        url = buildURLKaliElemByID(idArticle);
        break;
      case LEGI:
        if ("CODE".equalsIgnoreCase(nature)) {
          if (StringUtils.isNotBlank(idSection)) {
            url = SECTION_CODE_DISPLAY_URL + idText + SLASH + idSection;
            if (dateVersion != null) {
              url += SLASH + dateFormat.format(dateText);
            }
            url += "#" + idArticle;
          } else {
            url = CODE_DISPLAY_ID_URL + idArticle;
            if (dateVersion != null) {
              url += SLASH + dateFormat.format(dateText);
            }
          }
        } else {
          if (dateText != null) {
            url = LODA_DISPLAY_ID_URL + idArticle + SLASH + dateFormat.format(dateText) + "#" + idArticle;
          } else {
            url = LODA_DISPLAY_ID_URL + idArticle + "#" + idArticle;
          }
        }
        break;
      default:
        url = "";
        break;
    }

    return url;
  }

  public static String defineArticleUrl(String idArticle) {
    return LODA_DISPLAY_ID_URL + idArticle + "#" + idArticle;
  }

  public static String defineArticleUrl(String idArticle, Date dateVersion, DateFormat dateFormat) {
    Date dateText;
    if (dateVersion == null) {
      dateText = new Date();
    } else {
      dateText = dateVersion;
    }
    return LODA_DISPLAY_ID_URL + idArticle + SLASH + dateFormat.format(dateText) + "#" + idArticle;
  }

  public static String buildUrlNavigationChrono(String type, String cidText, String cidSection,
                                                String date, String dateDuJour) {
    StringBuilder url = new StringBuilder();
    Base base = Base.LEGI;

    switch (type) {
      case "CODE":
        if (StringUtils.isNotBlank(cidSection)) {
          url.append(defineSectionUrl(cidSection, base, type, cidText, date));
        } else {
          url.append(defineTextUrlForVersion(cidText, base, type, false, date, !(StringUtils.equals(date, dateDuJour))));
        }
        break;
      case "LODA", "JORF":
        url.append(defineTextUrlForVersion(cidText, base, type, false, date, !(StringUtils.equals(date, dateDuJour))));
        break;
      case "KALI":
        url.append(buildURLKaliElemByID(cidSection));
        break;
      default:
        break;
    }

    return url.toString();
  }

  public static String buildURLLEGIByIDetDate(String id, Date dateDebut, String nature, DateFormat dateFormat) {
    return buildURLLEGIByIDetDate(id, dateDebut, nature, false, dateFormat);
  }

  public static String buildURLLEGIByIDetDate(String id, Date dateDebut, String nature, boolean isSuggest, DateFormat dateFormat) {
    String dateDebutURL = dateFormat.format(dateDebut);
    if ("CODE".equalsIgnoreCase(nature)) {
      return CODE_DISPLAY_ID_URL + id + SLASH + dateDebutURL + (isSuggest ? IS_SUGGEST_TRUE : "");
    } else {
      return LODA_DISPLAY_ID_URL + id + SLASH + dateDebutURL + (isSuggest ? IS_SUGGEST_TRUE : "");
    }
  }

  public static String buildURLJORFByID(String id) {
    return buildURLJORFByID(id, false);
  }

  public static String buildURLJORFByID(String id, boolean isSuggest) {
    if (StringUtils.isNotBlank(id)) {
      return JORF_DISPLAY_ID_URL + id + (isSuggest ? IS_SUGGEST_TRUE : "");
    }
    return null;
  }

  public static String buildURLKaliElemByID(String elemId) {
    return buildURLKaliElemByID(elemId, null);
  }

  public static String buildURLKaliElemByID(String elemId, String contId) {

    String url = null;
    if (StringUtils.isNotBlank(elemId)) {
      if (StringUtils.isNotBlank(contId)) {
        url = KALI_DISPLAY_ID_URL + elemId + "?idConteneur=" + contId;
      } else {
        url = KALI_DISPLAY_ID_URL + elemId;
      }
    }

    return url;

  }

  public static String buildURLKaliByIdcc(String numIdcc) {

    return KALI_CONT_DISPLAY_IDCC_URL + numIdcc;
  }
}
