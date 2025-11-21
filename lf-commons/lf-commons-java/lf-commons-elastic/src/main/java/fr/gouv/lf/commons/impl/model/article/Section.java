package fr.gouv.lf.commons.impl.model.article;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import fr.gouv.lf.commons.impl.model.structure.StructureLienArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLienSection;

public class Section implements IIdentifiable, IMarqueES {

  private List<StructureLienArticle> liensArticle = new ArrayList<>();
  private List<StructureLienSection> liensSection = new ArrayList<>();
  private List<Lien> liensModification = new ArrayList<>();

  private String id = "";
  private String titre = "";
  private String commentaire;
  private Date dateDebut;
  private Date dateFin;
  private String cid = "";
  private String refInjection;
  private String idTechInjection;
  private String nota;
  private String notaHtml;

  public String getRefInjection() {
      return refInjection;
  }

  public void setRefInjection(String refInjection) {
      this.refInjection = refInjection;
  }

  public String getIdTechInjection() {
      return idTechInjection;
  }

  public void setIdTechInjection(String idTechInjection) {
      this.idTechInjection = idTechInjection;
  }

  private Context context = new Context();

  @Override
  public String getId() {
      return id;
  }

  @Override
  public void setId(String id) {
      this.id = id;
  }

  public String getTitre() {
      return titre;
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

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public Context getContext() {
      return context;
  }

  public void setContext(Context context) {
      this.context = context;
  }

  public List<StructureLienArticle> getLiensArticle() {
      return liensArticle;
  }

  public List<StructureLienSection> getLiensSection() {
      return liensSection;
  }

  public List<Lien> getLiensModification() {
      return liensModification;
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
