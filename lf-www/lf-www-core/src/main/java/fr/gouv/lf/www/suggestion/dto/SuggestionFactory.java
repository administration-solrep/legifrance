package fr.gouv.lf.www.suggestion.dto;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestValue;
import fr.gouv.lf.engine.api.model.response.suggest.acco.SuggestAccoResponse;
import fr.gouv.lf.engine.api.model.response.suggest.acco.SuggestAccoValue;
import fr.gouv.lf.www.shared.dto.Base;
import fr.gouv.lf.www.shared.dto.URLBuilder;
import org.apache.commons.lang3.StringUtils;

public class SuggestionFactory {

  private SuggestionFactory() {
  }

  public static List<SuggestionDTO> convertMapSuggestionToDTO(SuggestResponse response) {
      List<SuggestionDTO> lstSuggest = new ArrayList<>();
      if (response.getResults() != null) {

        List<SuggestValue> suggests = response.getResults();

        if(!suggests.isEmpty()) {
            DateFormat dateFormat = new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT);
            fillListSuggestion(lstSuggest, suggests, false, dateFormat);
        }

      }

      return lstSuggest;
  }

  private static void fillListSuggestion(List<SuggestionDTO> lstSuggest,
                                         List<SuggestValue> suggest, boolean isArticleOuSection, DateFormat dateFormat) {
      for (SuggestValue suggestValue : suggest) {
        SuggestionDTO suggestDTO = new SuggestionDTO();
        if (suggestValue != null) {
            suggestDTO.setIcon(suggestValue.getCategorie().getIconPath());
            suggestDTO.setDisplayLabel(suggestValue.getLabel());
            suggestDTO.setInputLabel(suggestValue.getLabel().replaceAll("<strong>", "")
                  .replaceAll("</strong>", ""));
            suggestDTO.setClassName(getClassNameForOriginAndNature(suggestValue.getOrigin(),
              suggestValue.getNature()));
            suggestDTO.setValue(convertSuggestToURL(suggestValue, isArticleOuSection, true, dateFormat));
            lstSuggest.add(suggestDTO);
        }
      }
  }

  private static String getClassNameForOriginAndNature(String origin, String nature) {
      String className;
      switch (origin) {
      case "LEGI":
        if ("CODE".equalsIgnoreCase(nature)) {
            className = "type-codes";
        } else {
            className = "type-lois";
        }
        break;
      case "JORF":
        className = "type-JORF";
        break;
      case "JURI":
      case "JUFI":
      case "CETAT":
      case "CONSTIT":
        className = "type-jurisprudence";
        break;
      case "KALI":
      case "ACCO":
        className = "type-collectif";
        break;
      case "CNIL":
        className = "type-CNIL";
        break;
      case "CIRC":
        className = "type-circulaire";
        break;
      default:
        className = "";
      }

      return className;
  }

  private static String convertSuggestToURL(SuggestValue value, boolean isArticleOuSection, boolean isSuggest, DateFormat dateFormat) {
      if (("JORF".equals(value.getOrigin())) && isArticleOuSection) {
        return URLBuilder.buildURLJORFByID(value.getId(), isSuggest);
      } else if (("LEGI".equals(value.getOrigin())) && isArticleOuSection) {
        return URLBuilder.buildURLLEGIByIDetDate(value.getId(), value.getDateVersion(),
                  value.getNature(), isSuggest, dateFormat);
      } else {
        return URLBuilder.defineTextUrlForVersion(value.getId(),
              Base.getBaseFromString(value.getOrigin(), value.getId()), value.getNature(),
              value.getDateVersion(), isSuggest, dateFormat);
      }
  }

  public static List<SupplyFilter> convertLstString(List<String> lstSelectedTabs) {
      List<SupplyFilter> lstFilter = new ArrayList<>();

      for (String tabs : lstSelectedTabs) {

        lstFilter.addAll(convertStringToSupplyFilter(tabs));

      }

      return lstFilter;
  }

  private static List<SupplyFilter> convertStringToSupplyFilter(String tabs) {
      List<SupplyFilter> filters = new ArrayList<>();

      switch (tabs) {
      case "all":
        filters.add(SupplyFilter.ALL_SUGGEST);
        break;

      case "code":
        filters.add(SupplyFilter.CODE_RELEASE_DATE_SUGGEST);
        break;

      case "lawarticledecree":
        filters.add(SupplyFilter.LODA_RELEASE_DATE_SUGGEST);
        break;

      case "cetat":
        filters.add(SupplyFilter.CETAT);
        break;
      case "jufi":
          filters.add(SupplyFilter.JUFI);
          break;
      case "constit":
        filters.add(SupplyFilter.CONSTIT);
        break;
      case "juri":
        filters.add(SupplyFilter.JURI);
        break;

      case "kali":
        filters.add(SupplyFilter.KALI_TEXT);
        break;

      case "jorf":
        filters.add(SupplyFilter.JORF_SUGGEST);
        break;

      case "cnil":
        filters.add(SupplyFilter.CNIL);
        break;

      case "acco":
        filters.add(SupplyFilter.ACCO);
        break;
      case "circ":
        filters.add(SupplyFilter.CIRC);
        break;
      default:
        break;
      }

      return filters;
  }

  public static List<SuggestionDTO> convertAccoMapSuggestionToDTO(SuggestAccoResponse response) {
      List<SuggestionDTO> lstSuggest = new ArrayList<>();
      if (response.getResults() != null) {
        List<SuggestAccoValue> values = response.getResults();
        for (SuggestAccoValue value : values) {
            SuggestionDTO suggestion = new SuggestionDTO();
            String key = StringUtils.join(new String[] { value.getSiret(), value.getRaisonSociale() }, " ");

            suggestion.setDisplayLabel(key);
            suggestion.setInputLabel(key);
            suggestion.setIcon("");
            suggestion.setClassName("");
            suggestion.setValue(key);
            lstSuggest.add(suggestion);
        }
      }

      return lstSuggest;
  }
}
