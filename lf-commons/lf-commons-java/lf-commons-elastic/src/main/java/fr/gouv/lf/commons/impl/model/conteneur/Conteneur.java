package fr.gouv.lf.commons.impl.model.conteneur;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet décrivant un conteneur")
public class Conteneur implements IIdentifiable, IMarqueES {

  // Meta conteneurs
  @Schema(example="JORFCONT000038052140",description="Identifiant du conteneur")
  private String id;

  @Schema(description="Ancien Identifiant")
  private String ancienId;

  @Schema(example="/eli/jo/2019/1/25/0021",description="Identifiant ELI")
  private String idEli;

  @Schema(example="JORF",description="Origine")
  private String origine;

  @Schema(example="conteneur/JORF/CONT/00/00/38/05/21/JORFCONT000038052140.xml",description="chemin vers le conteneur")
  private String url;

  @Schema(example="JO",description="Nature du conteneur")
  private String nature;

  @Schema(example="JORF n°0021 du 25 janvier 2019",description="Titre")
  private String titre;

  @Schema(description="Etat juridique du conteneur")
  private String etat;

  @Schema(example="0021",description="Numéro de JO")
  private String num;

  @Schema
  private String numero;

  @Schema(example="1548374400000",description="Date de publication")
  private Date datePubli;

  @Schema
  private Date relevantDate;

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

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getNumero() {
      return numero;
  }

  public void setNumero(String numero) {
      this.numero = numero;
  }

  public String getAncienId() {
      return ancienId;
  }

  public void setAncienId(String ancienId) {
      this.ancienId = ancienId;
  }

  public String getIdEli() {
      return idEli;
  }

  public void setIdEli(String idEli) {
      this.idEli = idEli;
  }

  public Date getDatePubli() {
      return datePubli;
  }

  public void setDatePubli(Date datePubli) {
      this.datePubli = datePubli;
  }

  public Date getRelevantDate() {
      return relevantDate;
  }

  public void setRelevantDate(Date relevantDate) {
      this.relevantDate = relevantDate;
  }

}
