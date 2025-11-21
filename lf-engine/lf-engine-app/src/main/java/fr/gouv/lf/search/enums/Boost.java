package fr.gouv.lf.search.enums;

import fr.gouv.lf.search.util.BoostConfiguration;

public enum Boost {

  // 5
  SEARCH_ALL_WORDS_COMMON_TERM,
  // 10
  SEARCH_ALL_WORDS_MATCH_PHRASE,
  // 1000
  SUGGEST_TITLE_NATURE_NUMBER,
  // 2
  SUGGEST_NUMS_WITH_NUM,
  // 4
  SUGGEST_NUMS_WITH_LETTER_NUM,

  SUGGEST_PATH_TITLE_AUTO_COMPIITION_TIT,

  SUGGEST_PATH_TITLE_AUTO_COMPIITION_ART,

  SUGGEST_PATH_TITLE_AUTO_COMPIITION_SEC
  ;

  private Float weight;

  public float getWeight() {
      if(weight == null) {
        weight = BoostConfiguration.getWeight(this.name());
      }
      return weight;
  }

}
