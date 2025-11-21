package fr.gouv.lf.pipeline.injector.core.reader;

public enum ConstitNature {

  // Contrôle des normes
  DC01("Traité (DC)", "Contrôle des normes", "Contrôle de constitutionnalité"),
  DC02("Règlements des Assemblées (DC)", "Contrôle des normes", "Contrôle de constitutionnalité"),
  DC03("Loi organique (DC)", "Contrôle des normes", "Contrôle de constitutionnalité"),
  DC04("Loi ordinaire (DC)", "Contrôle des normes", "Contrôle de constitutionnalité"),
  QPC("Dispositions promulguées (QPC)", "Contrôle des normes", "Contrôle de constitutionnalité"),
  RIP("Referendum d'initiative partagée (RIP)", "Contrôle des normes", "Contrôle de constitutionnalité"),
  DC05("Loi du pays (LP)", "Contrôle des normes", "Contrôle de constitutionnalité"),
  LOM("Compétences outre-mer (LOM)", "Contrôle des normes", "Contrôle de constitutionnalité"),
  L("Délégalisation (L)", "Contrôle des normes", "Autres types"),
  FNR("Fin de non recevoir (FNR)", "Contrôle des normes", "Autres types"),

  // Contentieux électoral
  AN("Election à l’Assemblée Nationale", "Contentieux électoral"),
  PDR("Election du Président de la République", "Contentieux électoral"),
  REF("Référendum", "Contentieux électoral"),
  SEN("Election du Sénat", "Contentieux électoral"),
  ELEC("Autres décisions du contentieux électoral", "Contentieux électoral"),

  // Autres décisions
  AR16("Avis sur circonstances exceptionnelles", "Autres décisions"),
  D("Déchéance parlementaire", "Autres décisions"),
  I("Incompatibilité", "Autres décisions"),
  ORGA("Décision d’organisation interne", "Autres décisions"),
  OF("Obligations fiscales", "Autres décisions");

  private final String natureQualifiee;
  private final String typeDecision;
  private final String typeControleNormes;

  private ConstitNature(String natureQualifiee, String typeDecision) {
      this.natureQualifiee = natureQualifiee;
      this.typeDecision = typeDecision;
      this.typeControleNormes = null;
  }

  private ConstitNature(String natureQualifiee, String typeDecision, String typeControleNormes) {
      this.natureQualifiee = natureQualifiee;
      this.typeDecision = typeDecision;
      this.typeControleNormes = typeControleNormes;
  }

  public String getNatureQualifiee() {
      return natureQualifiee;
  }

  public String getTypeDecision() {
      return typeDecision;
  }

  public String getTypeControleNormes() {
      return typeControleNormes;
  }
}
