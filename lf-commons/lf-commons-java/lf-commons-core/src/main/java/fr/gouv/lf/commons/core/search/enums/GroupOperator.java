package fr.gouv.lf.commons.core.search.enums;

public enum GroupOperator {

  AND("group.operator.and", "&&", Operateur.ET),
  OR("group.operator.or", "||",Operateur.OU);

  private String operatorLabel;
  private String representation;
  private Operateur operator;

  private GroupOperator(String operatorLabel, String representation,Operateur operator) {
      this.operatorLabel = operatorLabel;
      this.representation = representation;
      this.operator = operator;
  }

  public String getOperatorLabel() {
      return operatorLabel;
  }

  public String getRepresentation() {
      return representation;
  }

  public Operateur getOperator() {
      return operator;
  }

  public static GroupOperator getOperatorByRepresentation(String representation) {
      GroupOperator foundOperator = null;
      if (representation != null) {
        for (GroupOperator operator : GroupOperator.values()) {
            if (operator.getRepresentation().equals(representation.trim())) {
              foundOperator = operator;
            }
        }
      }

      return foundOperator;
  }

}
