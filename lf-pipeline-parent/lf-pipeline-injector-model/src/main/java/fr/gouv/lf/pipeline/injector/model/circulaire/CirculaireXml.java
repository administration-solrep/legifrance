package fr.gouv.lf.pipeline.injector.model.circulaire;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CirculaireXml {

  // <ID_CIRCULAIRE>
  private String id;
  // <EMAIL_DEPOSANT>
  private String emailDeposant;
  // <UTILISATEUR_DEPOSANT_MINISTERE>
  private String utilisateurDeposantMinistere;
  private long utilisateurDeposantMinistereCode;
  // <NOM_FICHIER_PDF>
  private String attachmentUrl;
  // <TAILLE_FICHIER_PDF>
  private long tailleFichierPdf;
  // <ETAT>V</ETAT>
  private String etat;
  // <DATE_DEPOT>
  private Date dateDepot;
  // <DATE_EXPORT>
  private Date dateExport;
  // <LISTE_MINISTERES_DEPOSANTS /> <MINISTERE_DEPOSANT>
  private List<String> ministeresDeposants = new ArrayList<>();
  // <LISTE_DOMAINES> / <DOMAINE>
  private List<String> domaines = new ArrayList<>();
  // <TITRE>
  private String titre;
  // <NUMERO_NOR>
  private String nor;
  // <NUMERO_INTERNE>
  private String numeroInterne;
  // <REF_PUB_JO_BO />
  private String referencePublicationJoBo;
  // <DATE_SIGNATURE>
  private Date dateSignature;
  // <AUTEUR />
  private String auteur;
  // <DESTINATAIRE />
  private String destinataire;
  // <RESUME />
  private String resume;
  // <NOTA>
  private String nota;
  // <NOTA_HTML>
  private String notaHtml;
  // <TYPE_SERVICE />
  private String typeService;
  // <TYPE_GOUV />
  private String typeGouv;
  // <ANNEXES>
  private String annexes;
  // <NUMERO_CERFA />
  private String numeroCerfa;
  // <MOTS_CLES_LIBRE />
  private String motsClesLibres;
  private List<String> motsCles = new ArrayList<>();
  // <REMPLACE />
  private String remplace;
  // <SIGNATAIRE />
  private String signataire;
  // <DATE_MISE_EN_APPLICATION>
  private Date dateMiseApplication;
  // <TEXTES_DE_REFERENCE>
  // -- <TEXTE_REF>
  // -- <URL_TEXTE_REF>
  private List<TexteReferenceXml> textesReferences = new ArrayList<>();
  // <LISTE_CATEGORIES> <CATEGORIE>
  private List<String> categories = new ArrayList<>();
  // <OPPOSABLE>
  private String opposable;
  // <DATE_OPPOSABILITE>
  private Date dateOpposabilite;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getEmailDeposant() {
      return emailDeposant;
  }

  public void setEmailDeposant(String emailDeposant) {
      this.emailDeposant = emailDeposant;
  }

  public String getUtilisateurDeposantMinistere() {
      return utilisateurDeposantMinistere;
  }

  public void setUtilisateurDeposantMinistere(String utilisateurDeposantMinistere) {
      this.utilisateurDeposantMinistere = utilisateurDeposantMinistere;
  }

  public long getUtilisateurDeposantMinistereCode() {
      return utilisateurDeposantMinistereCode;
  }

  public void setUtilisateurDeposantMinistereCode(long utilisateurDeposantMinistereCode) {
      this.utilisateurDeposantMinistereCode = utilisateurDeposantMinistereCode;
  }

  public String getAttachmentUrl() {
      return attachmentUrl;
  }

  public void setAttachmentUrl(String attachmentUrl) {
      this.attachmentUrl = attachmentUrl;
  }

  public long getTailleFichierPdf() {
      return tailleFichierPdf;
  }

  public void setTailleFichierPdf(long tailleFichierPdf) {
      this.tailleFichierPdf = tailleFichierPdf;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public Date getDateDepot() {
      return dateDepot;
  }

  public void setDateDepot(Date dateDepot) {
      this.dateDepot = dateDepot;
  }

  public Date getDateExport() {
      return dateExport;
  }

  public void setDateExport(Date dateExport) {
      this.dateExport = dateExport;
  }

  public List<String> getMinisteresDeposants() {
      return ministeresDeposants;
  }

  public List<String> getDomaines() {
      return domaines;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

  public String getNumeroInterne() {
      return numeroInterne;
  }

  public void setNumeroInterne(String numeroInterne) {
      this.numeroInterne = numeroInterne;
  }

  public String getReferencePublicationJoBo() {
      return referencePublicationJoBo;
  }

  public void setReferencePublicationJoBo(String referencePublicationJoBo) {
      this.referencePublicationJoBo = referencePublicationJoBo;
  }

  public Date getDateSignature() {
      return dateSignature;
  }

  public void setDateSignature(Date dateSignature) {
      this.dateSignature = dateSignature;
  }

  public String getAuteur() {
      return auteur;
  }

  public void setAuteur(String auteur) {
      this.auteur = auteur;
  }

  public String getDestinataire() {
      return destinataire;
  }

  public void setDestinataire(String destinataire) {
      this.destinataire = destinataire;
  }

  public String getResume() {
      return resume;
  }

  public void setResume(String resume) {
      this.resume = resume;
  }

  public String getNota() { return nota; }

  public void setNota(String nota) { this.nota = nota; }

  public String getNotaHtml() { return notaHtml; }

  public void setNotaHtml(String notaHtml) { this.notaHtml = notaHtml; }

  public String getTypeService() {
      return typeService;
  }

  public void setTypeService(String typeService) {
      this.typeService = typeService;
  }

  public String getTypeGouv() {
      return typeGouv;
  }

  public void setTypeGouv(String typeGouv) {
      this.typeGouv = typeGouv;
  }

  public String getAnnexes() {
      return annexes;
  }

  public void setAnnexes(String annexes) {
      this.annexes = annexes;
  }

  public String getNumeroCerfa() {
      return numeroCerfa;
  }

  public void setNumeroCerfa(String numeroCerfa) {
      this.numeroCerfa = numeroCerfa;
  }

  public String getMotsClesLibres() {
      return motsClesLibres;
  }

  public void setMotsClesLibres(String motsClesLibres) {
      this.motsClesLibres = motsClesLibres;
  }

  public List<String> getMotsCles() {
      return motsCles;
  }

  public String getRemplace() {
      return remplace;
  }

  public void setRemplace(String remplace) {
      this.remplace = remplace;
  }

  public String getSignataire() {
      return signataire;
  }

  public void setSignataire(String signataire) {
      this.signataire = signataire;
  }

  public Date getDateMiseApplication() {
      return dateMiseApplication;
  }

  public void setDateMiseApplication(Date dateMiseApplication) {
      this.dateMiseApplication = dateMiseApplication;
  }

  public List<TexteReferenceXml> getTextesReferences() {
      return textesReferences;
  }

  public List<String> getCategories() {
      return categories;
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
