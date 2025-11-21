package fr.gouv.lf.commons.impl.enums;

public enum EsAnalyzerEnum {

  SEARCH("custom_search"),
  SEARCH_NO_LF_CHAR_FILTER("custom_search_no_lf_charfilter"),
  SEARCH_STOP("custom_search_stop"),
  SEARCH_STOP_NO_LF_CHAR_FILTER("custom_search_stop_no_lf_charfilter"),
  EDGE_NGRAM("custom_edge_ngram"),
  DOCUMENTS_DITS("custom_documents_dits");

  private String name;

  public String getName() {
      return name;
  }

  private EsAnalyzerEnum(String name) {
      this.name = name;
  }

}
