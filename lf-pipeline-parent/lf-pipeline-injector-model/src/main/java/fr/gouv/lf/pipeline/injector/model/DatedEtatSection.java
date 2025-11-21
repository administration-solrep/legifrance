/**
 *
 */
package fr.gouv.lf.pipeline.injector.model;

import java.util.Date;

/**
 *
 */
public class DatedEtatSection {
  private EtatCourant etat;
  private Date dateDebut;

  public DatedEtatSection(EtatCourant etat, Date dateDebut) {
      super();
      this.etat = etat;
      this.dateDebut = dateDebut;
  }

  public boolean isMoreCurrentThan(DatedEtatSection other) {
      boolean moreCurrentState = etat.isMoreCurrentThan(other.etat);
      if (moreCurrentState) {
        return true;
      } else if (etat == other.etat && etat == EtatCourant.VIGUEUR_DIFFEREE) {
        if (dateDebut.before(other.dateDebut)) {
            return true;
        } else {
            return false;
        }
      } else {
        return false;
      }
  }

  public boolean isValid() {
      if (etat != null && etat != EtatCourant.UNHANDLED) {
        return true;
      } else {
        return false;
      }
  }

  @Override
  public int hashCode() {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((dateDebut == null) ? 0 : dateDebut.hashCode());
      result = prime * result + ((etat == null) ? 0 : etat.hashCode());
      return result;
  }

  @Override
  public boolean equals(Object obj) {
      if (this == obj)
        return true;
      if (obj == null)
        return false;
      if (getClass() != obj.getClass())
        return false;
      DatedEtatSection other = (DatedEtatSection) obj;
      if (dateDebut == null) {
        if (other.dateDebut != null)
            return false;
      } else if (!dateDebut.equals(other.dateDebut))
        return false;
      if (etat != other.etat)
        return false;
      return true;
  }

}
