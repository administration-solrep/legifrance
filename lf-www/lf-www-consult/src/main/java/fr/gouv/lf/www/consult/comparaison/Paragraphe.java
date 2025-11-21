package fr.gouv.lf.www.consult.comparaison;

public class Paragraphe {
  private String gauche = "";

  private String droite = "";

  private EvolutionParagraphe evolutionParagraphe;

  public Paragraphe(String gauche, String droite, EvolutionParagraphe evolutionParagraphe) {
      this.gauche = gauche;
      this.droite = droite;
      this.evolutionParagraphe = evolutionParagraphe;
  }

  public String getGauche() {
      return gauche;
  }

  public void setGauche(String gauche) {
      this.gauche = gauche;
  }

  public String getDroite() {
      return droite;
  }

  public void setDroite(String droite) {
      this.droite = droite;
  }

  public EvolutionParagraphe getEvolutionParagraphe() {
      return evolutionParagraphe;
  }

  public void setEvolutionParagraphe(EvolutionParagraphe evolutionParagraphe) {
      this.evolutionParagraphe = evolutionParagraphe;
  }

  /*****
   * Fonction de récupération de la classe CSS du paragraphe de gauche, en fonction de l'évolution
   * @return String cssClassGauche : la classe CSS pour le paragraphe de gauche
   */
  public String getCssClassGauche() {
    String cssClassGauche = "";

    switch(evolutionParagraphe) {
        case AJOUT:
          cssClassGauche = "now";
          break;
        case SUPPRESSION:
          cssClassGauche = "removed";
          break;
        case MODIFICATION:
          cssClassGauche = "now";
          break;
        case EGALITE:
          cssClassGauche = "now";
          break;
        default:
          cssClassGauche = "now";
    }

    return cssClassGauche;
  }

  /*****
   * Fonction de récupération de la classe CSS du paragraphe de droite, en fonction de l'évolution
   * @return string : la classe CSS pour le paragraphe de droite
   */
  public String getCssClassDroite() {
    String cssClassDroite = "";

    switch(evolutionParagraphe) {
        case AJOUT:
          cssClassDroite = "added";
          break;
        case SUPPRESSION:
          cssClassDroite = "now";
          break;
        case MODIFICATION:
          cssClassDroite = "edited";
          break;
        case EGALITE:
          cssClassDroite = "now";
          break;
        default:
          cssClassDroite = "added";
    }

    return cssClassDroite;
  }

}
