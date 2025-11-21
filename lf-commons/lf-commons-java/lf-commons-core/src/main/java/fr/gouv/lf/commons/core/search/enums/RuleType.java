package fr.gouv.lf.commons.core.search.enums;

public enum RuleType {

  ALL("rule.type.all", true, "t", TypeRecherche.TOUS_LES_MOTS_DANS_UN_CHAMP),
  EXACT("rule.type.exact", false, "e",TypeRecherche.EXACTE),
  ONE("rule.type.search", false, "u",TypeRecherche.UN_DES_MOTS),
  EXCEPT("rule.type.except", false, "s",TypeRecherche.AUCUN_DES_MOTS),
  EXACTEXCEPT("rule.type.exact.except", false, "r",TypeRecherche.AUCUNE_CORRESPONDANCE_A_CETTE_EXPRESSION);

  private String ruleLabel;
  private String representation;
  private boolean proximityEnable;
  private TypeRecherche typeAPI;

  private RuleType(String ruleLabel, boolean proximityEnable, String representation, TypeRecherche typeAPI) {
      this.ruleLabel = ruleLabel;
      this.proximityEnable = proximityEnable;
      this.representation = representation;
      this.typeAPI = typeAPI;
  }

  public String getRuleLabel() {
      return ruleLabel;
  }

  public boolean getProximityEnable() {
      return proximityEnable;
  }

  public String getRepresentation() {
      return representation;
  }


  public TypeRecherche getTypeAPI() {
      return typeAPI;
  }

  public static RuleType getRuleTypeByRepresentation(String representation) {
      RuleType foundType = null;
      if (representation != null) {
        for (RuleType type : RuleType.values()) {
            if (type.getRepresentation().equals(representation.trim())) {
              foundType = type;
            }
        }
      }

      return foundType;
  }

}
