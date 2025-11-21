package fr.gouv.lf.commons.impl.model.da;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet représentant un document administratif")
public class DocumentAdministratif implements IIdentifiable, IMarqueES {

  @Schema(example="DOCATEXT000037511083",description="Identifiant unique")
  private String id;

  @Schema(description="Ancien ID")
  private String ancienId;

  @Schema(example="DOCA",description="Origine")
  private String origine = "DOCA";

  @Schema(description="Chemin vers le fichier xml")
  private String url;

  @Schema(description="Nature")
  private String nature;

  @Schema(description="Chemin vers le fichier attaché")
  private String attachmentUrl;

  @Schema(example="dae_20170630_0003_0001.pdf.sig",description="Nom du fichier")
  private String attachmentName;

  @Schema(example="918,4 Ko",description="Taille du fichier avec son unité")
  private String displaySize;

  @Schema(example="Publication simplifiée des comptes de campagne",description="Titre")
  private String titre;

  @Schema(example="Élections partielles de l’année 2016",description="Sous-titre")
  private String sousTitre;

  @Schema(example="CCCJ1718194V",description="Numéro NOR")
  private String nor;

  @Schema(example="1498780800000",description="Date du document")
  private Date dateDocument;

  @Schema(example="1498780800000",description="Date du JO")
  private Date dateJO;

  @Schema(example="0003",description="Numéro")
  private String numero;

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

  @Override
  public String getId() {
      return this.id;
  }

  @Override
  public void setId(String id) {
      this.id = id;
  }

  public String getAncienId() {
      return ancienId;
  }

  public void setAncienId(String ancienId) {
      this.ancienId = ancienId;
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

  public String getAttachmentUrl() {
      return attachmentUrl;
  }

  public void setAttachmentUrl(String attachmentUrl) {
      this.attachmentUrl = attachmentUrl;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getSousTitre() {
      return sousTitre;
  }

  public void setSousTitre(String sousTitre) {
      this.sousTitre = sousTitre;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

  public Date getDateDocument() {
      return dateDocument;
  }

  public void setDateDocument(Date dateDocument) {
      this.dateDocument = dateDocument;
  }

  public Date getDateJO() {
      return dateJO;
  }

  public void setDateJO(Date dateJO) {
      this.dateJO = dateJO;
  }

  public String getNumero() {
      return numero;
  }

  public void setNumero(String numero) {
      this.numero = numero;
  }

  public String getAttachmentName() {
      return attachmentName;
  }

  public void setAttachmentName(String attachmentName) {
      this.attachmentName = attachmentName;
  }

  public String getDisplaySize() {
      return displaySize;
  }

  public void setDisplaySize(String displaySize) {
      this.displaySize = displaySize;
  }



}
