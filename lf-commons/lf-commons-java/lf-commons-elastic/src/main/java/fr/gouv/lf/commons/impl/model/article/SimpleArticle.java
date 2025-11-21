package fr.gouv.lf.commons.impl.model.article;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Définition simple d'un article")
public class SimpleArticle implements IIdentifiable, IMarqueES {

  @Schema(description="Identifiant de l'article", example="LEGIARTI000006307920")
  private String id;

  @Schema(description="Identifiant du texte")
  private String idTexte;

  @Schema(description="Type", example="AUTONOME")
  private String type;

  @Schema(description="Contenu textuel de l'article")
  private String texte;

  @Schema(description="Contenu HTML de l'article")
  private String texteHtml;

  @Schema(description="Numéro de l'article", example="156")
  private String num;

  @Schema(description="Origine", example="LEGI")
  private String origine;

  @Schema(description="Nature", example="Article")
  private String nature;

  @Schema(description="Version", example="28.0")
  private String versionArticle;

  @Schema(description="Etat juridique", example="MODIFIE_MORT_NE")
  private String etat;

  @Schema(description="Date de début", example="1104537600000")
  private Date dateDebut;

  @Schema(description="Date de fin", example="1104451200000")
  private Date dateFin;

  @Schema(description="Date de début si extension", example="32472144000000")
  private Date dateDebutExtension;

  @Schema(description="Date de fin si extension", example="32472144000000")
  private Date dateFinExtension;

  @Schema(description="INAP")
  private String inap; // on n'indexe pas quand INAP=1

  @Schema(description="Numéro d'ordre permettant le tri des articles dans leur élément parent.", example="644235")
  private long ordre;

  @Schema(description="Contexte de l'article")
  private Context context = new Context();

  @Schema(description="Chronical ID", example="LEGIARTI000006307893")
  private String cid;

  @Schema(description="Chronical ID du texte")
  private String cidTexte;

  @Schema(description="Chronical ID de la section parente", example="LEGISCTA000006191588")
  private String sectionParentCid;

  @Schema(description="Identifiant technique de la section parente", example="LEGISCTA000006191588")
  private String sectionParentId;

  @Schema(description="Titre de la section parente", example="I : Revenu imposable")
  private String sectionParentTitre;

  @Schema(description="Concaténation de l'ensemble des titres de la chaine parente")
  private String fullSectionsTitre;

  @Schema(description="Référence technique permettant d'identifier la date d'injection")
  private String refInjection;

  @Schema(description="Identifiant technique de l'élément injecté")
  private String idTechInjection;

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

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public String getTexte() {
      return texte;
  }

  public void setTexte(String texte) {
      this.texte = texte;
  }

  public String getTexteHtml() {
      return texteHtml;
  }

  public void setTexteHtml(String texteHtml) {
      this.texteHtml = texteHtml;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getVersionArticle() {
      return versionArticle;
  }

  public void setVersionArticle(String versionArticle) {
      this.versionArticle = versionArticle;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public String getInap() {
      return inap;
  }

  public void setInap(String inap) {
      this.inap = inap;
  }

  public Context getContext() {
      return context;
  }

  public void setContext(Context context) {
      this.context = context;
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

  public Date getDateDebutExtension() {
      return dateDebutExtension;
  }

  public void setDateDebutExtension(Date dateDebutExtension) {
      this.dateDebutExtension = dateDebutExtension;
  }

  public Date getDateFinExtension() {
      return dateFinExtension;
  }

  public void setDateFinExtension(Date dateFinExtension) {
      this.dateFinExtension = dateFinExtension;
  }

  public long getOrdre() {
      return ordre;
  }

  public void setOrdre(long ordre) {
      this.ordre = ordre;
  }

  public String getSectionParentCid() {
      return sectionParentCid;
  }

  public void setSectionParentCid(String sectionParentCid) {
      this.sectionParentCid = sectionParentCid;
  }

  public String getSectionParentId() {
      return sectionParentId;
  }

  public void setSectionParentId(String sectionParentId) {
      this.sectionParentId = sectionParentId;
  }

  public String getSectionParentTitre() {
      return sectionParentTitre;
  }

  public void setSectionParentTitre(String sectionParentTitre) {
      this.sectionParentTitre = sectionParentTitre;
  }

  public String getFullSectionsTitre() {
      return fullSectionsTitre;
  }

  public void setFullSectionsTitre(String fullSectionsTitre) {
      this.fullSectionsTitre = fullSectionsTitre;
  }

  public String getIdTexte() {
      return idTexte;
  }

  public void setIdTexte(String idTexte) {
      this.idTexte = idTexte;
  }

  public String getCidTexte() {
      return cidTexte;
  }

  public void setCidTexte(String cidTexte) {
      this.cidTexte = cidTexte;
  }

}
