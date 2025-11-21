package fr.gouv.lf.www.search.dto;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;

public class HashFacetLoader {
  private EnumFacet facet;
  private FondRecherche fonds;

  public HashFacetLoader(EnumFacet facet, FondRecherche fonds) {
      super();
      this.facet = facet;
      this.fonds = fonds;
  }

  public FondRecherche getFonds() {
      return fonds;
  }

  public void setFonds(FondRecherche fonds) {
      this.fonds = fonds;
  }

  public EnumFacet getFacet() {
      return facet;
  }

  public void setFacet(EnumFacet facet) {
      this.facet = facet;
  }

  @Override
  public int hashCode() {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((facet == null) ? 0 : facet.hashCode());
      result = prime * result + ((fonds == null) ? 0 : fonds.hashCode());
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
      HashFacetLoader other = (HashFacetLoader) obj;
      if (facet == null) {
        if (other.facet != null)
            return false;
      } else if (!facet.equals(other.facet))
        return false;
      if (fonds != other.fonds)
        return false;
      return true;
  }

}
