package fr.gouv.lf.pipeline.injector.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.impl.model.article.Context;
import fr.gouv.lf.commons.impl.model.article.DetailLectureChrono;
import fr.gouv.lf.commons.impl.model.article.LecteurChrono;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class SectionXml implements LecteurChrono {

  private List<StructureLienArticleXml> liensArticle = new ArrayList<>();
  private List<StructureLienSectionXml> liensSection = new ArrayList<>();
  private List<LienXml> liensModification = new ArrayList<>();

  private String id = "";
  private String titre = "";
  private String commentaire;
  private Date dateDebut;
  private Date dateFin;
  private String cid = "";
  private String versionPrecedente;
  private String etatJuridique = "";
  private String renvoi = "";
  private String renvoiNum = "";
  private long numeroOrdre;
  private String nota;
  private String notaHtml;

  private Context context = new Context();

  public List<StructureLienArticleXml> getLiensArticle() {
      return liensArticle;
  }

  public List<StructureLienSectionXml> getLiensSection() {
      return liensSection;
  }

  public List<LienXml> getLiensModification() {
      return liensModification;
  }

  public String getId() {
      return id;
  }

  public String getTitre() {
      return titre;
  }

  public void setId(String id) {
      this.id = id;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getCommentaire() {
      return commentaire;
  }

  public void setCommentaire(String commentaire) {
      this.commentaire = commentaire;
  }

  public DetailLectureChrono detailLectureChrono() {
      // On transforme la liste des liens
      List<LienModification> lienModifications = new ArrayList<>();
      for (LienXml lienCourant : getLiensModification()) {
        LienModification nouveauLienCourant = new LienModification(lienCourant.getTextCid(),
              lienCourant.getTextTitle(), lienCourant.getLinkType(),
              lienCourant.getLinkOrientation(), lienCourant.getArticleNum(),
              lienCourant.getArticleId(), lienCourant.getNatureText());
        nouveauLienCourant.setDateDebutCible(lienCourant.getDateDebutCible());
        lienModifications.add(nouveauLienCourant);
      }

      DetailLectureChrono dlc = new DetailLectureChrono();
      dlc.setDateDebut(this.getDateDebut());
      dlc.setDateFin(this.getDateFin());
      dlc.setContext(this.getContext());
      dlc.setId(this.getId());
      dlc.setCid(this.getCid());
      dlc.setNum(this.getTitre());
      dlc.setEtatJuridique(this.getEtatJuridique());
      dlc.setLienModifications(lienModifications);
      dlc.setVersionPrecedente(this.getVersionPrecedente());
      return dlc;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

  public Date getDateFin() {
      return dateFin;
  }

  public void setDateFin(Date dateFin) {
      this.dateFin = dateFin;
  }

  public Context getContext() {
      return context;
  }

  public void setContext(Context context) {
      this.context = context;
  }

  public String getVersionPrecedente() {
      return versionPrecedente;
  }

  public void setVersionPrecedente(String versionPrecedente) {
      this.versionPrecedente = versionPrecedente;
  }

  public String getEtatJuridique() {
      return etatJuridique;
  }

  public void setEtatJuridique(String etatJuridique) {
      this.etatJuridique = etatJuridique;
  }

  public long getNumeroOrdre() {
      return numeroOrdre;
  }

  public void setNumeroOrdre(long numeroOrdre) {
      this.numeroOrdre = numeroOrdre;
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

  public String getNota() {
      return nota;
  }

  public void setNota(String nota) {
      this.nota = nota;
  }

  public String getNotaHtml() {
      return notaHtml;
  }

  public void setNotaHtml(String notaHtml) {
      this.notaHtml = notaHtml;
  }
}
