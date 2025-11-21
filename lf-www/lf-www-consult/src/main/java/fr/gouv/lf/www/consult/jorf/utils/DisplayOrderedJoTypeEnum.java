package fr.gouv.lf.www.consult.jorf.utils;

public enum DisplayOrderedJoTypeEnum {

  JORF(true),
  JOEF(true),
  JODEF(true),
  BOFFL(false),
  JOFL(false),
  JOFC(false),
  JOHCFA(false),
  JORFA(false),
  JOP(false),
  JORF_NC(false),
  JORF_NA(false),
  UNKNOWN(false);

  private final Boolean withSummary;

  private DisplayOrderedJoTypeEnum(Boolean withSummary) {
      this.withSummary = withSummary;
  }

  public static DisplayOrderedJoTypeEnum getJoRegroupementFromJoType(DisplayOrderedJoTypeEnum joType) {
      switch(joType) {
      case JORF:
      case JOP:
      case JORF_NA:
      case JORF_NC:
        return JORF;
      default:
        return joType;
      }
  }

  public Boolean isWithSummary() {
      return withSummary;
  }
}
