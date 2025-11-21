package fr.gouv.lf.www.consult.circulaire.dto;

import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.impl.model.circulaire.TexteReference;

public class CirculaireDTO {

  private String id;
  private String title;
  private String domaine;
  private Date dateSignature;
  private Date dateDepot;
  private Date dateMiseAppli;
  private String ministereDepot;
  private String autreMinistere;
  private String documentInfos;
  private String fileId;
  private String resume;
  private String nota;
  private Integer nbAnnexe;
  private String nor;
  private String numInterne;
  private String cerfa;
  private String refPubli;
  private String auteur;
  private String destinataires;
  private String signataire;
  private String typeGouvernement;
  private String typeService;
  private String remplace;
  private List<TexteReference> textRef;
  private List<String> categorie;
  private List<String> motsClefs;
  private String autresMotsCles;
  private Boolean dereferenced;
  private String opposable;
  private Date dateOpposabilite;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public String getDomaine() {
      return domaine;
  }

  public void setDomaine(String domaine) {
      this.domaine = domaine;
  }

  public Date getDateSignature() {
      return dateSignature;
  }

  public void setDateSignature(Date dateSignature) {
      this.dateSignature = dateSignature;
  }

  public Date getDateDepot() {
      return dateDepot;
  }

  public void setDateDepot(Date dateDepot) {
      this.dateDepot = dateDepot;
  }

  public Date getDateMiseAppli() {
      return dateMiseAppli;
  }

  public void setDateMiseAppli(Date dateMiseAppli) {
      this.dateMiseAppli = dateMiseAppli;
  }

  public String getMinistereDepot() {
      return ministereDepot;
  }

  public void setMinistereDepot(String ministereDepot) {
      this.ministereDepot = ministereDepot;
  }

  public String getAutreMinistere() {
      return autreMinistere;
  }

  public void setAutreMinistere(String autreMinistere) {
      this.autreMinistere = autreMinistere;
  }

  public String getResume() {
      return resume;
  }

  public void setResume(String resume) {
      this.resume = resume;
  }

  public String getNota() {
    return nota;
  }

  public void setNota(String nota) {
    this.nota = nota;
  }

  public Integer getNbAnnexe() {
      return nbAnnexe;
  }

  public void setNbAnnexe(Integer nbAnnexe) {
      this.nbAnnexe = nbAnnexe;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

  public String getNumInterne() {
      return numInterne;
  }

  public void setNumInterne(String numInterne) {
      this.numInterne = numInterne;
  }

  public String getCerfa() {
      return cerfa;
  }

  public void setCerfa(String cerfa) {
      this.cerfa = cerfa;
  }

  public String getRefPubli() {
      return refPubli;
  }

  public void setRefPubli(String refPubli) {
      this.refPubli = refPubli;
  }

  public String getAuteur() {
      return auteur;
  }

  public void setAuteur(String auteur) {
      this.auteur = auteur;
  }

  public String getDestinataires() {
      return destinataires;
  }

  public void setDestinataires(String destinataires) {
      this.destinataires = destinataires;
  }

  public String getSignataire() {
      return signataire;
  }

  public void setSignataire(String signataire) {
      this.signataire = signataire;
  }

  public String getTypeGouvernement() {
      return typeGouvernement;
  }

  public void setTypeGouvernement(String typeGouvernement) {
      this.typeGouvernement = typeGouvernement;
  }

  public String getTypeService() {
      return typeService;
  }

  public void setTypeService(String typeService) {
      this.typeService = typeService;
  }

  public String getRemplace() {
      return remplace;
  }

  public void setRemplace(String remplace) {
      this.remplace = remplace;
  }

  public List<TexteReference> getTextRef() {
      return textRef;
  }

  public void setTextRef(List<TexteReference> textRef) {
      this.textRef = textRef;
  }

  public List<String> getCategorie() {
      return categorie;
  }

  public void setCategorie(List<String> categorie) {
      this.categorie = categorie;
  }

  public List<String> getMotsClefs() {
      return motsClefs;
  }

  public void setMotsClefs(List<String> motsClefs) {
      this.motsClefs = motsClefs;
  }

  public String getDocumentInfos() {
      return documentInfos;
  }

  public void setDocumentInfos(String documentInfos) {
      this.documentInfos = documentInfos;
  }

  public String getFileId() {
      return fileId;
  }

  public void setFileId(String fileId) {
      this.fileId = fileId;
  }

  public String getAutresMotsCles() {
      return autresMotsCles;
  }

  public void setAutresMotsCles(String autresMotsCles) {
      this.autresMotsCles = autresMotsCles;
  }

  public Boolean getDereferenced() {
      return dereferenced;
  }

  public void setDereferenced(Boolean dereferenced) {
      this.dereferenced = dereferenced;
  }

  public String getOpposable() {
      return opposable;
  }

  public void setOpposable(String opposable) {
      this.opposable = opposable;
  }

  public Date getDateOpposabilite() {
      return dateOpposabilite;
  }

  public void setDateOpposabilite(Date dateOpposabilite) {
      this.dateOpposabilite = dateOpposabilite;
  }

}
