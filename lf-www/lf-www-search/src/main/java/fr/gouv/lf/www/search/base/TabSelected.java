package fr.gouv.lf.www.search.base;

public enum TabSelected {

  ALL("all"),
  ACCO("acco"),
  CODE("code"),
  LAW("lois"),
  JORF("jorf"),
  JURI("juri"),
  CONSTIT("constit"),
  CETAT("cetat"),
  CNIL("cnil"),
  KALI("kali"),
  CIRC("circ");

  private String tabName;

  private TabSelected(String hash) {
      this.tabName = hash;
  }

  public String getTabName() {
      return tabName;
  }

}
