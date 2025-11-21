package fr.gouv.lf.engine.api.model.response.consult;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;

public abstract class ConsultSubPart extends ConsultResponse implements Comparable<ConsultSubPart> {
  protected static final String DATES_TIMEZONE = "UTC";
  protected static final String DAY_DATE_PATTERN = "yyyy-MM-dd";
  /**
   * Identifiant de l'élément
   */
  @Schema(example="LEGISCTA000006092887",description="Identifiant")
  protected String id;

  @Schema(example="LEGISCTA000006092887",description="Chronical ID")
  protected String cid;

  /**
   * Définis l'ordre d'affichage des éléments
   */
  @Schema(example="3",description="Numéro indiquant l'ordre d'affichage")
  private long intOrdre;

  @Schema(example="VIGUEUR",description="Etat juridique")
  private String etat;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public long getIntOrdre() {
      return intOrdre;
  }

  @JsonAlias({"ordre"})
  public void setIntOrdre(long intOrdre) {
      this.intOrdre = intOrdre;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  @Override
  public int compareTo(ConsultSubPart arg0) {
      int orderComparison = compareOrders(this.intOrdre, arg0.intOrdre);
      if (orderComparison != 0) {
        return orderComparison;
      } else {
        int typeComparison = compareTypes(this, arg0);
        if (typeComparison != 0) {
            return typeComparison;
        } else {
            int cidComparison = compareCIDs(this.cid, arg0.cid);
            if (cidComparison != 0) {
              return cidComparison;
            } else {
              return compareIDs(this.id, arg0.id);
            }
        }
      }
  }

  private int compareOrders(Long ordre1, Long ordre2) {
      if (ordre1 != null && ordre2 != null) {
        return ordre1.compareTo(ordre2);
      } else if (ordre1 != null) {
        return -1;
      } else if (ordre2 != null) {
        return 1;
      } else {
        // Both null
        return 0;
      }
  }

  private int compareTypes(ConsultSubPart consultSubPart, ConsultSubPart arg0) {
      if (consultSubPart instanceof ConsultArticle && arg0 instanceof ConsultArticle
            || consultSubPart instanceof ConsultSection && arg0 instanceof ConsultSection) {
        return 0;
      } else if (consultSubPart instanceof ConsultArticle && arg0 instanceof ConsultSection) {
        return -1;
      } else if (consultSubPart instanceof ConsultSection && arg0 instanceof ConsultArticle) {
        return 1;
      } else {
        return 0;
      }
  }

  private int compareCIDs(String cid1, String cid2) {
      if (cid1 != null && cid2 != null) {
        return cid1.compareTo(cid2);
      } else if (cid1 != null) {
        return -1;
      } else if (cid2 != null) {
        return 1;
      } else {
        // Both null
        return 0;
      }
  }

  private int compareIDs(String id1, String id2) {
      if (id1 != null && id2 != null) {
        return id1.compareTo(id2);
      } else if (id1 != null) {
        return -1;
      } else if (id2 != null) {
        return 1;
      } else {
        // Both null
        return 0;
      }
  }

  @Override
  public int hashCode() {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((id == null) ? 0 : id.hashCode());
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
      ConsultSubPart other = (ConsultSubPart) obj;
      if (id == null) {
        return other.id == null;
      } else return id.equals(other.id);
  }

}
