package fr.gouv.lf.commons.impl.model.dl;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Schema(description = "Objet représentant un dossier législatif")
public class DossierLegislatif implements IIdentifiable,Comparable<DossierLegislatif>, IMarqueES {

  @Schema(example="JORFDOLE000028196681",description="Identifiant du dossier")
  private String id;

  @Schema(example="JORFDOLE000028196699",description="Ancien ID")
  private String ancienId;

  @Schema(example="JORF",description="Origine")
  private String origine;

  @Schema(description="chemin relatif vers le fichier xml")
  private String url;

  @Schema(description="nature")
  private String nature;

  @Schema(example="LOI n° 2013-1279 du 29 décembre 2013 de finances rectificative pour 2013",description="Titre du dossier legislatif")
  private String titre;

  @Schema(example="LOI_PUBLIEE",description="type")
  private String type;

  @Schema(example="1388361600000",description="Date de création")
  private Date dateCreation;

  @Schema(example="1391990400000",description="Date de dernière modification")
  private Date dateDerniereModification;

  @Schema(description="Législature")
  private Legislature legislature;

  @Schema(description="Echéancier")
  private String echeancier;

  @Schema(example="1391990400000",description="Date de dernière modification de l'échéancier")
  private Date dateMajEcheancier;

  @Schema(description="Texte html des motifs")
  private String exposeMotif;

  @Schema(description="Arborescence")
  private Arborescence arborescence;

  @Schema(description="Liste des dossiers")
  private List<Dossier> dossiers = new ArrayList<>();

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

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public Date getDateCreation() {
      return dateCreation;
  }

  public void setDateCreation(Date dateCreation) {
      this.dateCreation = dateCreation;
  }

  public Date getDateDerniereModification() {
      return dateDerniereModification;
  }

  public void setDateDerniereModification(Date dateDerniereModification) {
      this.dateDerniereModification = dateDerniereModification;
  }

  public Legislature getLegislature() {
      return legislature;
  }

  public void setLegislature(Legislature legislature) {
      this.legislature = legislature;
  }

  public String getEcheancier() {
      return echeancier;
  }

  public void setEcheancier(String echeancier) {
      this.echeancier = echeancier;
  }

  public Date getDateMajEcheancier() {return dateMajEcheancier;}

  public void setDateMajEcheancier(Date dateMajEcheancier) {this.dateMajEcheancier = dateMajEcheancier;}

  public String getExposeMotif() {
      return exposeMotif;
  }

  public void setExposeMotif(String exposeMotif) {
      this.exposeMotif = exposeMotif;
  }

  public Arborescence getArborescence() {
      return arborescence;
  }

  public void setArborescence(Arborescence arborescence) {
      this.arborescence = arborescence;
  }

  public List<Dossier> getDossiers() {
      return dossiers;
  }

  @Override
  public int compareTo(DossierLegislatif o) {
      if(o == null) {
        return -1;
      }
      if(this.equals(o)) {
        return 0;
      }
      if(this.getDateDerniereModification() == null) {
        return 1;
      }
      if(o.getDateDerniereModification() == null) {
        return -1;
      }
      if(this.dateDerniereModification.after(o.getDateDerniereModification())) {
        return -1;
      }
      return 1;
  }

}
