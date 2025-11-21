package fr.gouv.lf.www.search.base;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.search.enums.TargetType;

public enum SearchTab {

  ALL(
        "all",
        "allResultList",
        "nbAllResults",
        "nbAllArtiResults",
        "nbAllResults",
        "resultPageAll",
        false,
        "search.tab.label.all",
        TargetType.ALL,
        true),
  CODE(
        "code",
        "codeResultList",
        "nbCodeResults",
        "nbCodeArtiResults",
        "nbCodeResultsAffiner",
        "resultPageCode",
        true,
        "search.tab.label.code",
        TargetType.ALL,
        true),
  LAW(
        "lois",
        "lawResultList",
        "nbLawResults",
        "nbLawArtiResults",
        "nbLawResultsAffiner",
        "resultPageLODA",
        false,
        "search.tab.label.law",
        TargetType.ALL,
        true),
  KALI(
        "kali",
        "kaliResultList",
        "nbKaliResults",
        "nbKaliArtiResults",
        "nbKaliResults",
        "resultPageKali",
        false,
        "search.tab.label.kali",
        TargetType.ALL,
        true),
  CONSTIT(
        "constit",
        "constitResultList",
        "nbConstitResults",
        "nbConstitArtiResults",
        "nbConstitResultsAffiner",
        "resultPageConstit",
        false,
        "search.tab.label.constit",
        TargetType.ALL,
        true),
  CETAT(
        "cetat",
        "cetatResultList",
        "nbCetatResults",
        "nbCetatArtiResults",
        "nbCetatResultsAffiner",
        "resultPageCetat",
        false,
        "search.tab.label.cetat",
        TargetType.ALL,
        true),
  JURI(
        "juri",
        "juriResultList",
        "nbJuriResults",
        "nbJuriArtiResults",
        "nbJuriResults",
        "resultPageJuri",
        false,
        "search.tab.label.juri",
        TargetType.ALL,
        true),
  JUFI(
    "jufi",
    "jufiResultsList",
    "nbJufiResults",
    "nbJufiArtiResults",
    "nbJufiResults",
    "resultPageJufi",
    false,
    "search.tab.label.jufi",
    TargetType.ALL,
    true),
  JORF(
        "jorf",
        "joResultList",
        "nbJoResults",
        "nbJoArtiResults",
        "nbJoResultsAffiner",
        "resultPageJO",
        false,
        "search.tab.label.jorf",
        TargetType.ALL,
        true),
  CNIL(
        "cnil",
        "cnilResultList",
        "nbCnilResults",
        "nbCnilArtiResults",
        "nbCnilResults",
        "resultPageCnil",
        true,
        "search.tab.label.cnil",
        TargetType.ALL,
        false),
  CIRC(
        "circ",
        "circResultList",
        "nbCircResults",
        "nbCircArtiResults",
        "nbCircResults",
        "resultPageCirc",
        false,
        "search.tab.label.circ",
        TargetType.ALL,
        true),
  ACCO(
        "acco",
        "accoResultList",
        "nbAcooResults",
        "nbAcooArtiResults",
        "nbAccoResults",
        "resultPageAcco",
        false,
        "search.tab.label.acco",
        TargetType.ALL,
        true);

  private String tabName;
  private String resultListVarName;
  private String resultNumberVarName;
  private String resultNumberVarArticleName;
  private String resultFilterVarName;
  private String resultPageName;
  private boolean smallTab;
  private String labelForList;
  private TargetType defaultTarget;
  private boolean hasFilter;

  private SearchTab(String hash, String listVarName, String numberVarName, String numberVarArticleName, String filterVarName,
        String resultPage, boolean smallTab, String labelForList, TargetType defaultTarget,
        boolean hasFilter) {
      this.tabName = hash;
      resultListVarName = listVarName;
      resultFilterVarName = filterVarName;
      resultNumberVarName = numberVarName;
      resultNumberVarArticleName = numberVarArticleName;
      this.smallTab = smallTab;
      this.resultPageName = resultPage;
      this.labelForList = labelForList;
      this.defaultTarget = defaultTarget;
      this.hasFilter = hasFilter;
  }

  private SearchTab(String hash, String listVarName, String numberVarName, String numberVarArticleName, String filterVarName,
        boolean smallTab, String labelForList, TargetType defaultTarget, boolean hasFilter) {
      this.tabName = hash;
      resultListVarName = listVarName;
      resultFilterVarName = filterVarName;
      resultNumberVarName = numberVarName;
      resultNumberVarArticleName = numberVarArticleName;
      this.smallTab = smallTab;
      this.labelForList = labelForList;
      this.resultPageName = "resultPage";
      this.defaultTarget = defaultTarget;
      this.hasFilter = hasFilter;

  }

  public String getTabName() {
      return tabName;
  }

  public String getResultListVarName() {
      return resultListVarName;
  }

  public String getResultNumberVarName() {
      return resultNumberVarName;
  }

  public String getResultNumberVarArticleName() {
  return resultNumberVarArticleName;
  }

  public String getResultFilterVarName() {
      return resultFilterVarName;
  }

  public boolean isSmallTab() {
      return smallTab;
  }

  public String getResultPageName() {
      return resultPageName;
  }

  public String getLabelForList() {
      return labelForList;
  }

  public TargetType getDefaultTarget() {
      return defaultTarget;
  }

  public boolean hasFilter() {
      return hasFilter;
  }

  public static SearchTab getTabName(String tabName) {
      SearchTab tabFound = null;

      if (StringUtils.isNotBlank(tabName)) {
        for (SearchTab tab : SearchTab.values()) {
            if (tabName.equals(tab.getTabName())) {
              tabFound = tab;
            }
        }
      }

      return tabFound;
  }

}
