/**
 *
 */
package fr.gouv.lf.commons.core.enums;

/**
 *
 */
public enum ModificationType {
  CREATION("CREATION", "CREE", "A créé", "Créé par", "créée", "Crée", false),
  CODIFICATION("CODIFICATION", "CODIFIE", "A codifié", "Codifié par", "codifiée", "Codifie", false),
  MODIFICATION("MODIFICATION", "MODIFIE", "A modifié", "Modifié par", "modifiée", "Modifie", false),
  TRANSFERT("TRANSFERT", "TRANSFERE", "A  transféré", "Transféré par", "transférée", "Transfert", true),
  ABROGATION("ABROGATION", "ABROGE", "A abrogé", "Abrogé par", "abrogée", "Abroge", true),
  ANNULATION("ANNULATION", "ANNULE", "A annulé", "Annulé par", "annulée", "Annule", true),
  PEREMPTION("PEREMPTION", "PERIME", "A périmé", "Périmé par", "périmée", "Périme", true),
  DISJONCTION("DISJONCTION", "DISJOINT", "A disjoint", "Disjoint par", "disjointe", "Disjoint", false),
  RECTIFICATION("RECTIFICATION", "RECTIFIE", "A rectifié", "Rectifié par", "rectifiée", "Rectifie", false),
  SUBSTITUTION("SUBSTITUTION", "SUBSTITUE", "A substitué", "Substitué par", "substituée", "Substitue", false),
  DEPLACE("DEPLACEMENT", "DEPLACE", "A déplacé", "Déplacé par", "déplacée", "Déplace", false),
  VERSEMENT("VERSEMENT", "VERSE", "Versement", "Versé depuis", "versé", "Verse", false),
  DENONCIATION("DENONCIATION", "DENONCE", "Dénonciation", "Dénoncé par", "dénoncé", "Dénonce", false),
  REMPLACEMENT("REMPLACEMENT", "REMPLACE", "A remplacé", "Remplacé par", "remplacé", "Remplace", false),
  EXTENSION("EXTENSION","ETEND", "Extension", "Etendu par", "étendu", "Etend", false),
  ELARGISSEMENT("ELARGISSEMENT", "ELARGIT", "Elargissement", "Elargit par", "Elargit", "Elargit", false);

  private ModificationType(String type, String reverseType, String actionText,
        String actionTextInverse, String actionVersion, String actionArticleModificateur,
        Boolean isEndEvent) {
      this.type = type;
      this.reverseType = reverseType;
      this.actionText = actionText;
      this.actionTextInverse = actionTextInverse;
      this.actionVersion = actionVersion;
      this.actionArticleModificateur = actionArticleModificateur;
      this.isEndEvent = isEndEvent;
  }

  private String type;
  private String reverseType;
  private String actionText;
  private String actionTextInverse;
  private String actionVersion;
  private final String actionArticleModificateur;
  private Boolean isEndEvent;

  public String getType() {
      return type;
  }

  public String getReverseType() {
      return reverseType;
  }

  public String getActionText() {
      return actionText;
  }

  public String getActionTextInverse() {
      return actionTextInverse;
  }

  public void setActionTextInverse(String actTextInverse) {
      this.actionTextInverse = actTextInverse;
  }

  public String getActionVersion() {
      return actionVersion;
  }

  public String getActionArticleModificateur() {
      return actionArticleModificateur;
  }

  public Boolean getIsEndEvent() {
      return isEndEvent;
  }

  public static ModificationType fromTargetLinkType(String linkType) {
      for (ModificationType modifType : ModificationType.values()) {
        if (modifType.reverseType.equals(linkType)) {
            return modifType;
        }
      }
      throw new IllegalArgumentException(
            "Aucun type connu ne correspond à ce type de lien : " + linkType);
  }

  public static ModificationType getTypePeuImporteSens(String linkType) {
      for (ModificationType modifType : ModificationType.values()) {
        if ((modifType.reverseType.equals(linkType)) || (modifType.type.equals(linkType))) {
            return modifType;
        }
      }
      throw new IllegalArgumentException(
            "Aucun type connu ne correspond à ce type de lien : " + linkType);
  }

  public static boolean isModification(String linkType) {
      for (ModificationType modifType : ModificationType.values()) {
        if (modifType.type.equals(linkType) || modifType.reverseType.equals(linkType)) {
            return true;
        }
      }
      return false;
  }

  public static boolean isTargetModification(String linkType) {
      for (ModificationType modifType : ModificationType.values()) {
        if (modifType.reverseType.equals(linkType)) {
            return true;
        }
      }
      return false;
  }
}
