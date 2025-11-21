package fr.gouv.lf.commons.impl.model.structure;

public class StructureLienSection extends StructureLien {

  private String cid;
  private String titre;
  private Long ordre;
  private String commentaire;
  private String renvoi;
  private String renvoiNum;

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public Long getOrdre() {
      return ordre;
  }

  public void setOrdre(Long ordre) {
      this.ordre = ordre;
  }

  public String getCommentaire() {
    return commentaire;
  }

  public void setCommentaire(String commentaire) {
    this.commentaire = commentaire;
  }

    public String getRenvoi() {
        return renvoi;
    }

    public void setRenvoi(String renvoi) {
        this.renvoi = renvoi;
    }

    public String getRenvoiNum() {
        return renvoiNum;
    }

    public void setRenvoiNum(String renvoiNum) {
        this.renvoiNum = renvoiNum;
    }
}
