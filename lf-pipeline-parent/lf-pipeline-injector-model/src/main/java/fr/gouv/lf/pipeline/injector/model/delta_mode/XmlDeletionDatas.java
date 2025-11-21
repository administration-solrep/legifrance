package fr.gouv.lf.pipeline.injector.model.delta_mode;

import java.util.HashSet;

public class XmlDeletionDatas extends XmlDatas {

  /**
   * id de la version "CURRENT" du texte
   */
  private String currentTextId;

  private boolean stockFileManquant=false;

  public boolean isStockFileManquant() {
      return stockFileManquant;
  }

  public void setStockFileManquant(boolean stockFileManquant) {
      this.stockFileManquant = stockFileManquant;
  }

  /**
   * Constructeur
   */
  public XmlDeletionDatas() {
      this.computedIdentifiers = new HashSet<>();
  }

  /**
   * @return the currentTextId
   */
  public String getCurrentTextId() {
      return currentTextId;
  }

  /**
   * @param currentTextId
   *           the currentTextId to set
   */
  public void setCurrentTextId(String currentTextId) {
      this.currentTextId = currentTextId;
  }

  /**
   * Ajoute un identifiant calculé dans la liste. L'identifiant ne doit pas être null.
   *
   * @param computedIdentifier
   *           identifiant ajouté
   */
  public void addComputedIdentifier(String computedIdentifier) {
      if (computedIdentifier != null) {
        this.computedIdentifiers.add(computedIdentifier);
      }
  }

  /**
   * Supprimer un identifiant calculé dans la liste. L'identifiant ne doit pas être null.
   *
   * @param computedIdentifier
   */
  public void removeComputedIdentifier(String computedIdentifier) {
      if (computedIdentifier != null) {
        this.computedIdentifiers.remove(computedIdentifier);
      }
  }
}
