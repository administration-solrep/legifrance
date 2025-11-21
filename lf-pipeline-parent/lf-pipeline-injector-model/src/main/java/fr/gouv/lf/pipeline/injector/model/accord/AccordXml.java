package fr.gouv.lf.pipeline.injector.model.accord;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AccordXml {

  private String id;
  private String origine;
  private String url;
  private String nature;

  private String titreTexte;
  private String attachementUrl;
  private String numero;
  private String siret;
  private String codeUniteSignataire;

  private Date dateMaj;
  private Date dateDepot;
  private Date dateTexte;
  private Date dateEffet;
  private Date dateFin;
  private Date dateDiffusion;

  private String codeApe;
  private String codeIdcc;

  private String raisonSociale;
  private boolean conformeVersionIntegrale;
  private String secteur;

  private List<ThemeXml> themes = new ArrayList<>();
  private List<SyndicatXml> syndicats = new ArrayList<>();
  private List<String> signataires = new ArrayList<>();
  private List<AdressePostaleXml> adressesPostales = new ArrayList<>();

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

  public List<ThemeXml> getThemes() {
      return themes;
  }

  public List<SyndicatXml> getSyndicats() {
      return syndicats;
  }

  public List<String> getSignataires() {
      return signataires;
  }

  public List<AdressePostaleXml> getAdressesPostales() {
      return adressesPostales;
  }

}
