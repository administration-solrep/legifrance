package fr.gouv.lf.www.cms.domain;

import fr.gouv.lf.www.utils.ConstantsValuesProvider;

public enum CmsLayoutResources {

  MENU_STANDARD("menu.html"),
  MENU_MOBILE("menu-mobile.html"),
  ENTETE_STANDARD("en-tete.html"),
  ENTETE_MOBILE("en-tete-mobile.html"),
  FOOTER_STANDARD("pied-de-page.html"),
  BLOCK_HOMEPAGE("homepage.html"),
  LOGO_STANDARD("logo.svg"),
  LOGO_SIMPLIFIE("logo-simplifie.svg"),
  LOGO_RF("logo-rf.svg"),
  LOGO_SIMPLIFIE_RF("logo-simplifie-rf.svg"),
  LOGO_MOBILE("logo-mobile.svg"),
  LOGO_MOBILE_RF("logo-mobile-rf.svg");

  private String filename;

  private CmsLayoutResources(String filename) {
      this.filename = filename;
  }

  public String getFilename() {
      return filename;
  }

  public String getRelativePathToFile() {
      return ConstantsValuesProvider.CMS_CONTENT_PATH + "/" + getFilename();
  }

}
