package fr.gouv.lf.pipeline.injector.core.tools.nettoieImages;

public class TokenImage {
  public static final int CONTENU_GENERAL = 0;

  public static final int P_OUVRANT = 1;

  public static final int P_OUVRANT_IMAGE = 2;

  public static final int P_FERMANT = 3;

  private String contenu;

  private int typeContenu;

  private boolean aSupprimer = false;

  public TokenImage(String token) {
      this.contenu = token;
      this.typeContenu = definieTypeContenu(token);
  }

  /**
   * Défini le type de contenu qui correspond au token courant
   * 0 : contenu qui ne correspond pas à une balise
   * 1 : p ouvrant ne correspondant pas à une image
   * 2 : p ouvrant qui correspond à une image
   * 3 : p fermant
   *
   * @param contenu
   * @return
   */
  private int definieTypeContenu(String contenu) {
      // On a du contenu
      if (contenu != null) {
          // C'est un p ouvrant
          if (contenu.startsWith("<p")) {
              if ((contenu.contains("class=\"cliche\"")) || (contenu.contains("class='cliche'"))) {
                  // Il correspond à une balise image
                  return P_OUVRANT_IMAGE;
              } else {
                  // Ce n'est pas une balise image
                  return P_OUVRANT;
              }
          }
          // C'est un p fermant
          if (contenu.startsWith("</p")) {
              return P_FERMANT;
          }
      }

      return CONTENU_GENERAL;
  }

  public String getContenu() {
      return contenu;
  }

  public void setContenu(String contenu) {
      this.contenu = contenu;
  }

  public int getTypeContenu() {
      return typeContenu;
  }

  public void setTypeContenu(int typeContenu) {
      this.typeContenu = typeContenu;
  }

  public boolean isaSupprimer() {
      return aSupprimer;
  }

  public void setaSupprimer(boolean aSupprimer) {
      this.aSupprimer = aSupprimer;
  }
}
