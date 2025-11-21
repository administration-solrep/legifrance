package fr.gouv.lf.commons.impl.model.circulaire;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import fr.gouv.lf.commons.impl.model.attachment.Attachment;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Schema(description = "Objet représentant une circulaire")
public class Circulaire implements IIdentifiable, IMarqueES {

  @Schema(description="Identifiant", example="44128")
  private String id;

  @Schema(description="Email déposant")
  private String emailDeposant;

  @Schema(description="Code du ministère déposant", example="7")
  private long utilisateurDeposantMinistereCode;

  @Schema(description="Nom du ministère déposant", example="MEN - Education nationale")
  private String utilisateurDeposantMinistere;

  @Schema(description="Chemin vers le fichier PDF")
  private String attachmentUrl;

  @Schema(description="Nom du fichier PDF lié", example="cir_44128.pdf")
  private String attachmentName;

  @Schema(description="Contenu du fichier en base64")
  private String data;

  @Schema(description="Taille du fichier PDF en octets", example="644810")
  private long tailleFichierPdf;

  @Schema(description="Taille du fichier PDF avec son unité", example="629,7 Ko")
  private String sizeToDisplay;

  @Schema(description="Etat", example="V")
  private String etat;

  @Schema(description="Date de dépôt", example="1543449600000")
  private Date dateDepot;

  @Schema(description="Date d'export", example="1543536000000")
  private Date dateExport;

  @Schema(description="Liste des ministères déposants")
  private List<String> ministeresDeposants = new ArrayList<>();

  @Schema(description="Liste des domaines", example="[\"Jeunesse, sports, vie associative\"]")
  private List<String> domaines = new ArrayList<>();

  @Schema(description="Titre de la circulaire", example="Instruction relative à la mise en oeuvre du Plan mercredi")
  private String titre;

  @Schema(description="Numéro NOR", example="MENV1829930J")
  private String nor;

  @Schema(description="Numéro interne", example="2018-139")
  private String numeroInterne;

  @Schema(description="Référence de publication", example="7293")
  private String referencePublicationJoBo;

  @Schema(description="Date de signature", example="1543190400000")
  private Date dateSignature;

  @Schema
  private Date relevantDate;

  @Schema(description="Auteur", example="Le ministre de l'éducation nationale et de la jeunesse")
  private String auteur;

  @Schema(description="Destinataire")
  private String destinataire;

  @Schema(description="Résumé")
  private String resume;

  @Schema(description="Nota")
  private String nota;

  @Schema(description="Texte HTML des notas")
  private String notaHtml;

  @Schema(example="oui")
  private String typeService;

  @Schema(example="oui")
  private String typeGouv;

  @Schema(description="Annexes", example="4")
  private String annexes;

  @Schema(description="Numéro CERFA")
  private String numeroCerfa;

  @Schema(description="Liste des mots clés libres", example="périscolaire ; accueils collectifs de mineurs ; Plan mercredi")
  private String motsClesLibres;

  @Schema(description="Liste des mots clés", example="[\"Enseignement, Education  et Sciences et techniques\"]")
  private List<String> motsCles = new ArrayList<>();

  @Schema(example="À compter du 15 décembre 2017 : Instruction n° 225/DEF/TM/T du 29 mars 1995 (BOC, p. 1661 ; BOEM 404.3.3).")
  private String remplace;

  @Schema(description="Signataire", example="A LAURENT, SG-MCAS, JP VINQUANT, DGCS et A BURSTIN, Directrice de la CNSA")
  private String signataire;

  @Schema(description="Date de mise en application")
  private Date dateMiseApplication;

  @Schema(description="Liste des textes de référence")
  private List<TexteReference> textesReferences = new ArrayList<>();

  @Schema(description="Liste des catégories")
  private List<String> categories = new ArrayList<>();

  @Schema(description="Origine", example="CIRC")
  private String origine = "CIRC";

  @Schema(description="Référence technique permettant d'identifier la date d'injection")
  private String refInjection;

  @Schema(description="Identifiant technique de l'élément injecté")
  private String idTechInjection;

  @Schema(description="Indique si la circulaire est opposable", example="O")
  private String opposable;

  @Schema(description="Date de déclaration d'opposabilité", example="1543190400000")
  private Date dateOpposabilite;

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

  private Attachment attachment;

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

  public String getAttachmentName() {
      return attachmentName;
  }

  public void setAttachmentName(String attachmentName) {
      this.attachmentName = attachmentName;
  }

  public String getData() {
      return data;
  }

  public void setData(String data) {
      this.data = data;
  }

  public long getTailleFichierPdf() {
      return tailleFichierPdf;
  }

  public void setTailleFichierPdf(long tailleFichierPdf) {
      this.tailleFichierPdf = tailleFichierPdf;
  }

  public String getSizeToDisplay() {
      return sizeToDisplay;
  }

  public void setSizeToDisplay(String sizeToDisplay) {
      this.sizeToDisplay = sizeToDisplay;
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

  public void setMinisteresDeposants(List<String> ministeresDeposants) {
        this.ministeresDeposants= ministeresDeposants;
    }

  public List<String> getDomaines() {
      return domaines;
  }

  public void setDomaines(List<String> domaines) {
        this.domaines = domaines;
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

  public Date getRelevantDate() {
      return relevantDate;
  }

  public void setRelevantDate(Date relevantDate) {
      this.relevantDate = relevantDate;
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

  public String getNota() {
    return nota;
  }

  public void setNota(String nota) {
    this.nota = nota;
  }

  public String getNotaHtml() {
      return notaHtml;
  }

  public void setNotaHtml(String notaHtml) {
      this.notaHtml = notaHtml;
  }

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
  public void setMotsCles(List<String> motsCles) {
        this.motsCles = motsCles;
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

  public List<TexteReference> getTextesReferences() {
      return textesReferences;
  }

  public void setTextesReferences(List<TexteReference> texteReferences) {
        this.textesReferences = texteReferences;
    }

  public List<String> getCategories() {
      return categories;
  }

  public void setCategories(List<String> categories) {
        this.categories = categories;
    }

  public Attachment getAttachment() {
      return attachment;
  }

  public void setAttachment(Attachment attachment) {
      this.attachment = attachment;
  }

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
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
