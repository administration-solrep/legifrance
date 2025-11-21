package fr.gouv.lf.commons.impl.model.accord;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import fr.gouv.lf.commons.impl.model.attachment.Attachment;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Schema(description = "Objet représentant un accord d'entreprise")
public class Accord implements IIdentifiable, IMarqueES {

  @Schema(description="Identifiant", example="ACCOTEXT000037731479")
  private String id;

  @Schema(description="Origine", example="ACCO")
  private String origine;

  @Schema(description="Chemin vers le fichier xml")
  private String url;

  @Schema(description="Nature", example="ACCORD")
  private String nature;

  @Schema(description="Titre du texte", example="Un Protocole d'Accord relatif à l'Organisation de la Négociation Annuelle Obligatoire")
  private String titreTexte;

  @Schema(description="Chemin vers le fichier attaché")
  private String attachementUrl;

  @Schema(description="Taille du fichier attaché avec son unité", example="17,5 Ko")
  private String fileSize;

  @Schema(description="Contenu du fichier attaché en base64")
  private String data;

  @Schema(description="Numéro de l'accord", example="T04418002188")
  private String numero;

  @Schema(description="SIRET", example="87280278000025")
  private String siret;

  @Schema(description="Code du signataire", example="05")
  private String codeUniteSignataire;

  @Schema(description="Date de mise à jour", example="1542672000000")
  private Date dateMaj;

  @Schema(description="Date de dépôt", example="1542326400000")
  private Date dateDepot;

  @Schema(description="Date du texte", example="1539820800000")
  private Date dateTexte;

  @Schema
  private Date relevantDate;

  @Schema(description="Date d'effet de l'accord", example="1539820800000")
  private Date dateEffet;

  @Schema(description="Date de fin", example="1543276800000")
  private Date dateFin;

  @Schema(description="Date de diffusion", example="1543968000000")
  private Date dateDiffusion;

  @Schema(description="Code APE", example="2910Z")
  private String codeApe;

  @Schema(description="IDCC")
  private String codeIdcc;

  @Schema(description="Raison sociale", example="SAS G.P - GROUPE PILOTE")
  private String raisonSociale;

  @Schema(description="Indique si l'accord consulté est conforme à la version intégrale", example="true")
  private boolean conformeVersionIntegrale;

  @Schema(description="Secteur d'activité", example="Construction de véhicules automobiles")
  private String secteur;

  @Schema(description="Liste des thèmes")
  private List<Theme> themes = new ArrayList<>();

  @Schema(description="Liste des syndicats")
  private List<Syndicat> syndicats = new ArrayList<>();

  @Schema(description="Liste des signataires", example="[\"01\"]")
  private List<String> signataires = new ArrayList<>();

  @Schema(description="Liste des addresses postales")
  private List<AdressePostale> adressesPostales = new ArrayList<>();

  @Schema(description="Référence technique permettant d'identifier la date d'injection")
  private String refInjection;

  @Schema(description="Identifiant technique de l'élément injecté")
  private String idTechInjection;

  @Schema(description="Détail du fichier attaché")
  private Attachment attachment;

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

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
  }

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getTitreTexte() {
      return titreTexte;
  }

  public void setTitreTexte(String titreTexte) {
      this.titreTexte = titreTexte;
  }

  public String getAttachementUrl() {
      return attachementUrl;
  }

  public void setAttachementUrl(String attachementUrl) {
      this.attachementUrl = attachementUrl;
  }


  public String getFileSize() {
      return fileSize;
  }

  public void setFileSize(String fileSize) {
      this.fileSize = fileSize;
  }

  public String getData() {
      return data;
  }

  public void setData(String data) {
      this.data = data;
  }

  public String getNumero() {
      return numero;
  }

  public void setNumero(String numero) {
      this.numero = numero;
  }

  public String getSiret() {
      return siret;
  }

  public void setSiret(String siret) {
      this.siret = siret;
  }

  public String getCodeUniteSignataire() {
      return codeUniteSignataire;
  }

  public void setCodeUniteSignataire(String codeUniteSignataire) {
      this.codeUniteSignataire = codeUniteSignataire;
  }

  public Date getDateMaj() {
      return dateMaj;
  }

  public void setDateMaj(Date dateMaj) {
      this.dateMaj = dateMaj;
  }

  public Date getDateDepot() {
      return dateDepot;
  }

  public void setDateDepot(Date dateDepot) {
      this.dateDepot = dateDepot;
  }

  public Date getDateTexte() {
      return dateTexte;
  }

  public void setDateTexte(Date dateTexte) {
      this.dateTexte = dateTexte;
  }

  public Date getRelevantDate() {
      return relevantDate;
  }

  public void setRelevantDate(Date relevantDate) {
      this.relevantDate = relevantDate;
  }

  public Date getDateEffet() {
      return dateEffet;
  }

  public void setDateEffet(Date dateEffet) {
      this.dateEffet = dateEffet;
  }

  public Date getDateFin() {
      return dateFin;
  }

  public void setDateFin(Date dateFin) {
      this.dateFin = dateFin;
  }

  public Date getDateDiffusion() {
      return dateDiffusion;
  }

  public void setDateDiffusion(Date dateDiffusion) {
      this.dateDiffusion = dateDiffusion;
  }

  public String getCodeApe() {
      return codeApe;
  }

  public void setCodeApe(String codeApe) {
      this.codeApe = codeApe;
  }

  public String getCodeIdcc() {
      return codeIdcc;
  }

  public void setCodeIdcc(String codeIdcc) {
      this.codeIdcc = codeIdcc;
  }

  public String getRaisonSociale() {
      return raisonSociale;
  }

  public void setRaisonSociale(String raisonSociale) {
      this.raisonSociale = raisonSociale;
  }

  public boolean isConformeVersionIntegrale() {
      return conformeVersionIntegrale;
  }

  public void setConformeVersionIntegrale(boolean conformeVersionIntegrale) {
      this.conformeVersionIntegrale = conformeVersionIntegrale;
  }

  public String getSecteur() {
      return secteur;
  }

  public void setSecteur(String secteur) {
      this.secteur = secteur;
  }

  public List<Theme> getThemes() {
      return themes;
  }

  public List<Syndicat> getSyndicats() {
      return syndicats;
  }

  public List<String> getSignataires() {
      return signataires;
  }

  public Attachment getAttachment() {
      return attachment;
  }

  public void setAttachment(Attachment attachment) {
      this.attachment = attachment;
  }

  public List<AdressePostale> getAdressesPostales() {
      return adressesPostales;
  }

}
