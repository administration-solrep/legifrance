package fr.gouv.lf.commons.core.search.enums;

public enum TargetType {

  // Dans tous les champs
  ALL("target.type.all", RuleType.ALL),
  // Dans les titres
  TITLE("target.type.title", RuleType.ALL),
  // Dans les tables des matières
  TABLE("target.type.table", RuleType.ALL),
  // Dans les NOR
  NOR("target.type.nor", RuleType.ALL),
  // Dans les numéros de textes
  NUM("target.type.num", RuleType.ALL),
  // Dans les id de textes
  ADVANCED_TEXTE_ID("target.type.id", RuleType.ALL),
  // Dans les numéros de Deliberation
  NUM_DELIB("target.type.numDelib", RuleType.ALL),
  // Dans les numéros de textes
  NUM_DEC("target.type.numDec", RuleType.ALL),
  // Dans les numéros d’articles
  NUM_ARTICLE("target.type.numArticle", RuleType.ALL),
  // Dans les articles
  ARTICLE("target.type.article", RuleType.ALL),
  // Dans les noms de ministères
  MINISTERE("target.type.ministere", RuleType.ALL),
  // Dans les visas
  VISA("target.type.visa", RuleType.ALL),
  // Dans les notices
  NOTICE("target.type.notice", RuleType.ALL),
  // Dans les visas et les notices
  VISA_NOTICE("target.type.visaNotice", RuleType.ALL),
  // Dans les travaux préparatoire
  TRAVAUX_PREP("target.type.travaux", RuleType.ALL),
  SIGNATURE("target.type.signature", RuleType.ALL),
  // Dans les nota
  NOTA("target.type.nota", RuleType.ALL),
  // Dans les numéros d’affaires
  NUM_AFFAIRE("target.type.numAffaire", RuleType.ALL),
  // Dans les abstracts
  ABSTRATS("target.type.abstrats", RuleType.ALL),
  // Dans les résumés
  RESUMES("target.type.resumes", RuleType.ALL),
  // Dans les textes
  TEXTE("target.type.texte", RuleType.ALL),
  // Dans les ECLI
  ECLI("target.type.ecli", RuleType.ALL),
  NUM_LOI_DEF("target.type.numLoiDef", RuleType.ALL),
  TYPE_DECISION("target.type.decision", RuleType.ALL),
  NUMERO_INTERNE("target.type.numInterne", RuleType.ALL),
  REF_PUBLI("target.type.refPubli", RuleType.ALL),
  RESUME_CIRC("target.type.resumes", RuleType.ALL),
  TEXTE_REF("target.type.texteRef", RuleType.ALL),
  TITRE_LOI_DEF("target.type.titreLoiDef", RuleType.ALL),
  RAISON_SOCIALE("target.type.raisonSociale", RuleType.ALL),
  // Dans les mots clés
  MOTS_CLES("target.type.motsCles", RuleType.ALL),
  IDCC("target.type.idcc", RuleType.ALL);

  private String targetLabel;
  private RuleType defaultRule;

  private TargetType(String targetLabel, RuleType defaultRule) {
      this.targetLabel = targetLabel;
      this.defaultRule = defaultRule;
  }

  public String getTargetLabel() {
      return targetLabel;
  }

  public RuleType getDefaultRule() {
      return defaultRule;
  }

}
