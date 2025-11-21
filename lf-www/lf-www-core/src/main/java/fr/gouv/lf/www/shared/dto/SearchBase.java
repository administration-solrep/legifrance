package fr.gouv.lf.www.shared.dto;

import java.util.List;

import fr.gouv.lf.commons.core.search.enums.AdvancedSearchSort;
import com.google.common.collect.Lists;

public enum SearchBase {

  CODE(
        "select-filter-content-codes",
        "code",
        "searchbar.searchIn.optionCode",
        "/search/code",
        "type-codes",
        Lists.newArrayList(AdvancedSearchSort.PERTINENCE)),
  LODA(
        "select-filter-content-lois",
        "lawarticledecree",
        "searchbar.searchIn.optionLaw",
        "/search/lois",
        "type-lois",
        Lists.newArrayList(AdvancedSearchSort.PERTINENCE, AdvancedSearchSort.SIGNATURE_DATE_DESC,
              AdvancedSearchSort.SIGNATURE_DATE_ASC, AdvancedSearchSort.PUBLICATION_DATE_DESC,
              AdvancedSearchSort.PUBLICATION_DATE_ASC)),
  JORF(
        "select-filter-content-JORF",
        "jorf",
        "searchbar.searchIn.optionJorf",
        "/search/jorf",
        "type-JORF",
        Lists.newArrayList(AdvancedSearchSort.PERTINENCE, AdvancedSearchSort.SIGNATURE_DATE_DESC,
              AdvancedSearchSort.SIGNATURE_DATE_ASC, AdvancedSearchSort.PUBLICATION_DATE_DESC,
              AdvancedSearchSort.PUBLICATION_DATE_ASC)),
  CIRC(
        "select-filter-content-CIRC",
        "circ",
        "searchbar.searchIn.optionCirc",
        "/search/circ",
        "type-circulaire",
        Lists.newArrayList(
        AdvancedSearchSort.PERTINENCE, AdvancedSearchSort.SIGNATURE_DATE_DESC,
              AdvancedSearchSort.SIGNATURE_DATE_ASC
              , AdvancedSearchSort.PUBLICATION_DATE_DESC, AdvancedSearchSort.PUBLICATION_DATE_ASC)),
  CONSTIT(
        "select-filter-content-jurisprudence-constitutionnelle",
        "constit",
        "searchbar.searchIn.optionConstit",
        "/search/constit",
        "type-jurisprudence",
        Lists.newArrayList(AdvancedSearchSort.PERTINENCE, AdvancedSearchSort.DATE_DESC,
              AdvancedSearchSort.DATE_ASC)),
  CETAT(
        "select-filter-content-jurisprudence-administrative",
        "cetat",
        "searchbar.searchIn.optionCetat",
        "/search/cetat",
        "type-jurisprudence",
        Lists.newArrayList(AdvancedSearchSort.PERTINENCE, AdvancedSearchSort.DATE_DESC,
              AdvancedSearchSort.DATE_ASC)),
  JURI(
        "select-filter-content-jurisprudence-judiciaire",
        "juri",
        "searchbar.searchIn.optionJuri",
        "/search/juri",
        "type-jurisprudence",
        Lists.newArrayList(AdvancedSearchSort.PERTINENCE, AdvancedSearchSort.DATE_DESC,
              AdvancedSearchSort.DATE_ASC)),
  JUFI(
    "select-filter-content-jurisprudence-financiere",
    "jufi",
    "searchbar.searchIn.optionJufi",
    "/search/jufi",
    "type-jurisprudence",
    Lists.newArrayList(AdvancedSearchSort.PERTINENCE, AdvancedSearchSort.DATE_DESC,
                AdvancedSearchSort.DATE_ASC)),
  KALI(
        "select-filter-content-accords",
        "kali",
        "searchbar.searchIn.optionKali",
        "/search/kali",
        "type-collectif",
        Lists.newArrayList(AdvancedSearchSort.PERTINENCE)),
  ACCO(
        "select-filter-content-ACCO",
        "acco",
        "searchbar.searchIn.optionAcco",
        "/search/acco",
        "type-collectif",
        Lists.newArrayList(AdvancedSearchSort.PERTINENCE, AdvancedSearchSort.SIGNATURE_DATE_DESC,
              AdvancedSearchSort.SIGNATURE_DATE_ASC)),
  CNIL(
        "select-filter-content-CNIL",
        "cnil",
        "searchbar.searchIn.optionCnil",
        "/search/cnil",
        "type-CNIL",
        Lists.newArrayList(AdvancedSearchSort.PERTINENCE)),
  ALL(
        "select-filter-content-all",
        "all",
        "searchbar.searchIn.optionAll",
        "/search/all",
        null,
        Lists.newArrayList(AdvancedSearchSort.PERTINENCE));

  private String id;
  private String value;
  private String label;
  private String url;
  private String dataIcon;
  private List<AdvancedSearchSort> lstAvailableSort;

  private SearchBase(String id, String value, String label, String url, String dataIcon,
        List<AdvancedSearchSort> lstAvailableSort) {
      this.id = id;
      this.value = value;
      this.url = url;
      this.dataIcon = dataIcon;
      this.label = label;
      this.lstAvailableSort = lstAvailableSort;
  }

  public String getValue() {
      return value;
  }

  public String getUrl() {
      return url;
  }

  public String getDataIcon() {
      return dataIcon;
  }

  public String getLabel() {
      return label;
  }

  public String getId() {
      return id;
  }

  public static SearchBase getEnumFormValue(String value) {
      SearchBase foundBase = null;

      for (SearchBase base : SearchBase.values()) {
        if (base.getValue().equals(value)) {
            foundBase = base;
        }
      }

      return foundBase;
  }

  public List<AdvancedSearchSort> getLstAvailableSort() {
      return lstAvailableSort;
  }

}
