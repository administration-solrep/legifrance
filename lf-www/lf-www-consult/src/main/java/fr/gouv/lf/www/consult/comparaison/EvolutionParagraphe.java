package fr.gouv.lf.www.consult.comparaison;

public enum EvolutionParagraphe {
  AJOUT("added"),
  SUPPRESSION("removed"),
  MODIFICATION("edited"),
  EGALITE("now");

  public String getTypeEvolution() {
      return typeEvolution;
  }

  private final String typeEvolution;

  EvolutionParagraphe(String type) {
      this.typeEvolution = type;
  }
}
