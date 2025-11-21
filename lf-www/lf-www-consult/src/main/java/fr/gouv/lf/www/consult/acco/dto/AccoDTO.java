package fr.gouv.lf.www.consult.acco.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.impl.model.accord.AdressePostale;
import fr.gouv.lf.commons.impl.model.accord.Syndicat;
import fr.gouv.lf.commons.impl.model.accord.Theme;
import fr.gouv.lf.commons.impl.model.attachment.Attachment;
import fr.gouv.lf.www.utils.CryptUtils;

public class AccoDTO {

  private String id;
  private String title;
  private String origine;
  private String url;
  private String nature;

  private String titreTexte;
  private String attachementUrl;
  private String fileSize;
  private String data;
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

  private List<Theme> themes = new ArrayList<>();
  private List<Syndicat> syndicats = new ArrayList<>();
  private List<String> signataires = new ArrayList<>();
  private List<AdressePostale> adressesPostales = new ArrayList<>();

  private Attachment attachment;
  private Boolean dereferenced;

  public String getListeSyndicats() {
      if ((syndicats != null) && (!syndicats.isEmpty())) {
        boolean premier = true;
        StringBuilder listeSyndicats = new StringBuilder();
        for (Syndicat syndicat : this.syndicats) {
            if (!premier) {
              listeSyndicats.append(" - ");
            }
            listeSyndicats.append(syndicat.getLibelle());
            premier = false;
        }
        return listeSyndicats.toString();
      }
      return null;
  }

  public String getTitreVersion() {
      if (conformeVersionIntegrale) {
        return getTitreTexte()+ " (Texte intégral)";
      } else {
        return getTitreTexte() + " (Extrait)";
      }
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

  public void setThemes(List<Theme> themes) {
      this.themes = themes;
  }

  public void setSyndicats(List<Syndicat> syndicats) {
      this.syndicats = syndicats;
  }

  public void setSignataires(List<String> signataires) {
      this.signataires = signataires;
  }

  public void setAdressesPostales(List<AdressePostale> adressesPostales) {
      this.adressesPostales = adressesPostales;
  }

  public String getDocumentsInfos() {
      StringBuilder builder = new StringBuilder();
      if (this.getAttachementUrl() != null) {
        String[] splitName = this.getAttachementUrl().split("\\.");
        builder.append(splitName[splitName.length - 1].toUpperCase());
        builder.append(" - ");
        builder.append(this.getFileSize());
      }
      return builder.toString();
  }

  public String buildIdForDownload() {
      if (this.getAttachementUrl() != null) {
        String[] splitName = this.getAttachementUrl().split("/");
        return CryptUtils.encryptSimple(splitName[splitName.length - 1]);
      } else {
        return "";
      }

  }

  public Boolean getDereferenced() {
      return dereferenced;
  }

  public void setDereferenced(Boolean dereferenced) {
      this.dereferenced = dereferenced;
  }

public String getTitle() {
  return title;
}

public void setTitle(String title) {
  this.title = title;
}
}
