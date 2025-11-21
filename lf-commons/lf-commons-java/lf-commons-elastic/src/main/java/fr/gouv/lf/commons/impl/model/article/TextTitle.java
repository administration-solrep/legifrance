package fr.gouv.lf.commons.impl.model.article;

import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Schema(description = "Objet représentant les métadonnées d'une version d'un texte")
public class TextTitle {

  @Schema(description="Identifiant")
  private String id;

  @Schema(description="Titre")
  private String titre;

  @Schema(description="Titre long")
  private String titreLong;

  @Schema(description="Etat juridique")
  private String etat;

  @Schema(description="Date de début")
  private Date dateDebut;

  @Schema(description="Date de fin")
  private Date dateFin;

  @Schema(description="Chronical ID")
  private String cid;

  @Schema(description="Date de publication")
  private Date datePubli;

  @Schema(description="Date de publication de la version courante")
  private Date datePubliComputed;

  @Schema(description="Date du texte")
  private Date dateTexte;

  @Schema(description="Date de la version courante du texte")
  private Date dateTexteComputed;

  @Schema(description="Nature du texte")
  private String nature;

  @Schema(description="Numéro NOR")
  private String nor;

  @Schema(description="Numéro du texte")
  private String num;

  @Schema(description="Numéro de parution")
  private String numParution;

  @Schema(description="Origine de la publication")
  private String originePubli;

  @Schema(description="Portée Géographique")
  private String appliGeo;

  @Schema(description="Liste des code de nomenclature")
  private List<String> codesNomenclatures = new ArrayList<>();

  @Schema(description="Visas")
  private String visas;

  @Schema(description="Nota")
  private String nota;

  @Schema(description="Notice")
  private String notice;

  @Schema(description="Travaux préparatoires")
  private String travauxPreparatoires;

  @Schema(description="Signataires")
  private String signataires;

  @Schema(description="Liste des dossiers législatifs")
  private List<DossierLegislatif> dossiersLegislatifs = new ArrayList<>();

  @Schema(description = "ID référençant le code lié à l'article cible.")
  private String ancienId;

  @Schema(description = "Appellations")
  private List<String> appellations;



  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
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

  public Date getDatePubli() {
      return datePubli;
  }

  public void setDatePubli(Date datePubli) {
      this.datePubli = datePubli;
  }

  public Date getDatePubliComputed() {
      return datePubliComputed;
  }

  public void setDatePubliComputed(Date datePubliComputed) {
      this.datePubliComputed = datePubliComputed;
  }

  public Date getDateTexte() {
      return dateTexte;
  }

  public void setDateTexte(Date dateTexte) {
      this.dateTexte = dateTexte;
  }

  public Date getDateTexteComputed() {
      return dateTexteComputed;
  }

  public void setDateTexteComputed(Date dateTexteComputed) {
      this.dateTexteComputed = dateTexteComputed;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getAppliGeo() {
      return appliGeo;
  }

  public void setAppliGeo(String appliGeo) {
      this.appliGeo = appliGeo;
  }

  public List<String> getCodesNomenclatures() {
      return codesNomenclatures;
  }

  public void setCodesNomenclatures(List<String> codesNomenclatures) {
      this.codesNomenclatures = codesNomenclatures;
  }

  public String getTitreLong() {
      return titreLong;
  }

  public void setTitreLong(String titreLong) {
      this.titreLong = titreLong;
  }

  public String getVisas() {
      return visas;
  }

  public void setVisas(String visas) {
      this.visas = visas;
  }

  public String getNota() {
      return nota;
  }

  public void setNota(String nota) {
      this.nota = nota;
  }

  public String getNotice() {
      return notice;
  }

  public void setNotice(String notice) {
      this.notice = notice;
  }

  public List<DossierLegislatif> getDossiersLegislatifs() {
      return dossiersLegislatifs;
  }

  public void setDossiersLegislatifs(List<DossierLegislatif> dossiersLegislatifs) {
      this.dossiersLegislatifs = dossiersLegislatifs;
  }

  public String getNumParution() {
      return numParution;
  }

  public void setNumParution(String numParution) {
      this.numParution = numParution;
  }

  public String getOriginePubli() {
      return originePubli;
  }

  public void setOriginePubli(String originePubli) {
      this.originePubli = originePubli;
  }

  public String getTravauxPreparatoires() {
      return travauxPreparatoires;
  }

  public void setTravauxPreparatoires(String travauxPreparatoires) {
      this.travauxPreparatoires = travauxPreparatoires;
  }

  public String getSignataires() {
      return signataires;
  }

  public void setSignataires(String signataires) {
      this.signataires = signataires;
  }

  public String getAncienId() {
    return ancienId;
  }

  public void setAncienId(String ancienId) {
    this.ancienId = ancienId;
  }

  public List<String> getAppellations() {
      return appellations;
  }

  public void setAppellations(List<String> appellations) {
      this.appellations = appellations;
  }

}
