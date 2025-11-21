package fr.gouv.lf.commons.impl.model.texte;

import fr.gouv.lf.commons.core.enums.ConteneurTypeTexte;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import fr.gouv.lf.commons.impl.model.article.Conteneur;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.commons.impl.model.nomenclature.Titrage;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Schema(description = "Objet représentant un texte simple")
public class TexteSimple implements IIdentifiable, IMarqueES {

  @Schema(example="JURITEXT000037999394",description="Identifiant du texte")
  private String id;

  @Schema(description="Lien ELI")
  private String idEli;

  @Schema(description="Alias ELI")
  private String idEliAlias;

  @Schema(example="JURI",description="Origine du texte")
  private String origine;

  @Schema(example="ARRET",description="Nature du texte")
  private String nature;

  @Schema(description="Chronical ID du texte")
  private String cid;

  @Schema(description="Numéro du texte")
  private String num;

  @Schema(description="Numéro BO")
  private String numeroBo;

  @Schema(description="Numéro de parution")
  private String numParution;

  @Schema(example="Cour d'appel de Nancy",description="Juridiction")
  private String juridiction;

  @Schema(example="Cour d'appel",description="Nature de la juridiction")
  private String natureJuridiction;

  @Schema(description="Solution")
  private String solution;

  @Schema(example="[\"17/030701\",\"17/030702\"]",description="Liste des numéros d'affaire")
  private List<String> numeroAffaire = new ArrayList<>();

  @Schema(description="Numéro de séquence")
  private String numsequence;

  @Schema(description="Numéro NOR")
  private String nor;

  @Schema(description="Nature qualifiée")
  private String natureQualifiee;

  @Schema(example="AUTORISATION DE TRANSFERTS",description="Nature de la délibération")
  private String natureDelib;

  @Schema(example="1546819200000",description="Date de publication")
  private Date datePubli;

  @Schema(example="1546819200000",description="Date de publication si la date est valide, vide autrement (elle vaut null si la date du texte est null ou >= 2222-01-01)")
  private Date datePubliComputed;

  @Schema(example="1546819200000",description="Date du texte")
  private Date dateTexte;

  @Schema(example="1546819200000",description="Date du texte si la date est valide, vide autrement (elle vaut null si la date du texte est null ou >= 2222-01-01)")
  private Date dateTexteComputed;

  @Schema(example="1546819200000",description="Date de dernière modification")
  private Date dateDerniereModif;

  @Schema(description="Origine de la publication")
  private String originePubli;

  @Schema(example="C",description="Indique la publication au recueil Lebon")
  private String publicationRecueil;

  @Schema(example="JX",description="formation")
  private String formation;

  @Schema(example="CAPP",description="provenance")
  private String provenance;

  @Schema(description="Décision attaquée")
  private DecisionAttaquee decisionAttaquee;

  @Schema(example="NANCY",description="Siège d'appel")
  private String siegeAppel;

  @Schema(description="Président")
  private String president;

  @Schema(description="Avocat général")
  private String avocatGl;

  @Schema(description="Avocats")
  private String avocats;

  @Schema(description="Rapporteur")
  private String rapporteur;

  @Schema(description="Commissaire")
  private String commissaire;

  @Schema(description="ECLI")
  private String ecli;

  @Schema(description="Version")
  private String version;

  @Schema(description="Titre du texte")
  private String titre;

  @Schema(description="Titre long du texte")
  private String titreLong;

  @Schema(description="Titre du JO lié")
  private String titreJo;

  @Schema(description="Lien vers le JO")
  private String lienJo;

  @Schema(description="Numéro du texte JO")
  private String numTexteJo;

  @Schema(description="Identifiant du JO")
  private String idTexteJo;

  @Schema(description="Numéro du JO")
  private String numJo;

  @Schema(description="Date du JO")
  private Date dateJo;

  @Schema(description="Identifiant du conteneur")
  private String idConteneur;

  @Schema(description="Chemin vers la convention collective")
  private String urlCC;

  @Schema(description="Etat juridique")
  private String etat;

  @Schema(description="Date de début")
  private Date dateDebut;

  @Schema(description="Date de fin")
  private Date dateFin;

  @Schema(description="Autorité")
  private String autorite;

  @Schema(description="Ministere")
  private String ministere;

  @Schema(description="Emetteur")
  private String emetteur;

  @Schema(example="NATIONAL",description="Portée géographique")
  private String appliGeo;

  @Schema(description="Liste des codes de nomenclature")
  private List<String> codesNomenclatures = new ArrayList<>();

  @Schema(description="Renvoi")
  private String renvoi;

  @Schema(description="Visas")
  private String visas;

  @Schema(description="Texte HTML des visas")
  private String visasHtml;

  @Schema(description="Signataires")
  private String signataires;

  @Schema(description="Texte HTML des signataires")
  private String signatairesHtml;

  @Schema(description="Signataire convention collective")
  private SignataireKali signataireKali;

  @Schema(description="Travaux préparatoires")
  private String travauxPreparatoires;

  @Schema(description="Texte HTML des travaux préparatoires")
  private String travauxPreparatoiresHtml;

  @Schema(description="Notas")
  private String nota;

  @Schema(description="Texte HTML des notas")
  private String notaHtml;

  @Schema(description="Contenu du texte")
  private String texte;

  @Schema(description="Texte au format HTML")
  private String texteHtml;

  @Schema(description="Liste des éléments de sommaire")
  private List<TexteSommaire> sommaire = new ArrayList<>();

  @Schema(description="Liste des éléments de titrage")
  private List<String> titrages = new ArrayList<>();

  @Schema(description="Liste des éléments de titrage")
  private List<Titrage> titragesKey = new ArrayList<>();

  @Schema()
  private String natureNumero;

  @Schema(description="Date de versement")
  private Date dateVersement;

  @Schema(description="Citations jurisprudentielles")
  private String citationJp;

  @Schema(description="Texte HTML des citations jurisprudentielles")
  private String citationJpHtml;

  @Schema(description="Liste de liens vers d'autres textes")
  private List<TexteLien> liens = new ArrayList<>();

  @Schema(description="Année de publication au bulletin")
  private String annePublicationBulletin;

  @Schema(description="Numéro de publication au bulletin")
  private String numeroPublicationBulletin;

  @Schema(description="Type de publication")
  private String typePublicationBulletin;

  @Schema(description="Notice")
  private String notice;

  @Schema(description="Texte HTML de la notice")
  private String noticeHtml;

  @Schema(description="INAP")
  private Boolean inap;

  @Schema(example="TEXTE_BASE",description="Type de texte")
  private ConteneurTypeTexte typeTexte;

  @Schema(description="Liste des mots clés")
  private List<String> motsCles = new ArrayList<>();

  @Schema(description="Liste des appellations non officielles")
  private List<String> appellations = new ArrayList<>();

  @Schema(description="Liste des dossiers législatifs")
  private List<DossierLegislatif> dossiersLegislatifs = new ArrayList<>();

  @Schema(example="1546819200000",description="Contient la date du texte si elle existe (!= null && != 2999-01-01) sinon contient la date de publication  pour les texte")
  private Date relevantDate;

  @Schema(description="Type de décision")
  private String typeDecision;

  @Schema(example="Contrôle de constitutionnalité",description="Type de contrôle")
  private String typeControleNormes;

  @Schema(example="2001-419",description="Numéro de la loi déférée")
  private String numLoiDef;

  @Schema(description="Date de signature de la loi déférée")
  private Date dateLoiDef;

  @Schema(description="Titre de la loi déférée")
  private String titreLoiDef;

  @Schema(example="Juridictions d'appel",description="Juridiction judiciaire")
  private String juridictionJudiciaire;

  @Schema(example="Le présent avenant entrera en vigueur le premier jour du mois suivant la date de parution du Journal officiel de son arrêté d'extension.",
    description="Condition de différé")
  private String conditionDiffere;

  @Schema(description="Liste des conteneurs")
  protected List<Conteneur> conteneurs = new ArrayList<>();

  @Schema(description="référence permettant le suivi d'injection du mode delta")
  private String refInjection;

  @Schema(description="Identifiant technique permettant le suivi d'injection du mode delta")
  private String idTechInjection;

  @Schema(description="Résumé d'une directive européenne")
  private String resume;

  @Schema(description="Texte HTML des résumés de directive européenne")
  private String resumeHtml;

  @Schema(description="Rectificatif d'une directive européenne")
  private String rectificatif;

  @Schema(description="Observations d'une directive européenne")
  private String observations;

  private String ancienId;

  @Schema(description = "Demandeur du texte")
  private String demandeur;

  @Schema(description="Numéro de pdf")
  private String pagePdf;

  @Schema(description="Informations restructuration de branche")
  private String infosRestructurationBranche;

  @Schema(description="Texte HTML des informations restructuration de branche")
  private String infosRestructurationBrancheHtml;

  @Schema(description="Description de fusion")
  private String descriptionFusion;

  @Schema(description="Texte HTML de la description de fusion")
  private String descriptionFusionHtml;

  @Schema(description="Informations complémentaires")
  private String infosComplementaires;

  @Schema(description="Texte HTML des informations complémentaires")
  private String infosComplementairesHtml;

  @Schema(description="Texte HTML des informations complémentaires")
  private List<String> notaSectionsAafficher;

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

  public String getIdEli() {
      return idEli;
  }

  public void setIdEli(String idEli) {
      this.idEli = idEli;
  }

  public String getIdEliAlias() {
      return idEliAlias;
  }

  public void setIdEliAlias(String idEliAlias) {
      this.idEliAlias = idEliAlias;
  }

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getJuridiction() {
      return juridiction;
  }

  public void setJuridiction(String juridiction) {
      this.juridiction = juridiction;
  }

  public String getNatureJuridiction() {
      return natureJuridiction;
  }

  public void setNatureJuridiction(String natureJuridiction) {
      this.natureJuridiction = natureJuridiction;
  }

  public String getSolution() {
      return solution;
  }

  public void setSolution(String solution) {
      this.solution = solution;
  }

  public List<String> getNumeroAffaire() {
      return numeroAffaire;
  }

  public void setNumeroAffaire(List<String> numeroAffaire) {
      this.numeroAffaire = numeroAffaire;
  }

  public String getNumsequence() {
      return numsequence;
  }

  public void setNumsequence(String numsequence) {
      this.numsequence = numsequence;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

  public String getNatureQualifiee() {
      return natureQualifiee;
  }

  public void setNatureQualifiee(String natureQualifiee) {
      this.natureQualifiee = natureQualifiee;
  }

  public String getNatureDelib() {
      return natureDelib;
  }

  public void setNatureDelib(String natureDelib) {
      this.natureDelib = natureDelib;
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

  public Date getDateDerniereModif() {
      return dateDerniereModif;
  }

  public void setDateDerniereModif(Date dateDerniereModif) {
      this.dateDerniereModif = dateDerniereModif;
  }

  public String getOriginePubli() {
      return originePubli;
  }

  public void setOriginePubli(String originePubli) {
      this.originePubli = originePubli;
  }

  public String getPublicationRecueil() {
      return publicationRecueil;
  }

  public void setPublicationRecueil(String publicationRecueil) {
      this.publicationRecueil = publicationRecueil;
  }

  public String getFormation() {
      return formation;
  }

  public void setFormation(String formation) {
      this.formation = formation;
  }

  public String getProvenance() {
      return provenance;
  }

  public void setProvenance(String provenance) {
      this.provenance = provenance;
  }

  public DecisionAttaquee getDecisionAttaquee() {
      return decisionAttaquee;
  }

  public void setDecisionAttaquee(DecisionAttaquee decisionAttaquee) {
      this.decisionAttaquee = decisionAttaquee;
  }

  public String getSiegeAppel() {
      return siegeAppel;
  }

  public void setSiegeAppel(String siegeAppel) {
      this.siegeAppel = siegeAppel;
  }

  public String getPresident() {
      return president;
  }

  public void setPresident(String president) {
      this.president = president;
  }

  public String getAvocatGl() {
      return avocatGl;
  }

  public void setAvocatGl(String avocatGl) {
      this.avocatGl = avocatGl;
  }

  public String getAvocats() {
      return avocats;
  }

  public void setAvocats(String avocats) {
      this.avocats = avocats;
  }

  public String getRapporteur() {
      return rapporteur;
  }

  public void setRapporteur(String rapporteur) {
      this.rapporteur = rapporteur;
  }

  public String getCommissaire() {
      return commissaire;
  }

  public void setCommissaire(String commissaire) {
      this.commissaire = commissaire;
  }

  public String getEcli() {
      return ecli;
  }

  public void setEcli(String ecli) {
      this.ecli = ecli;
  }

  public String getVersion() {
      return version;
  }

  public void setVersion(String version) {
      this.version = version;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getTitreJo() {
      return titreJo;
  }

  public void setTitreJo(String titreJo) {
      this.titreJo = titreJo;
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

  public String getAutorite() {
      return autorite;
  }

  public void setAutorite(String autorite) {
      this.autorite = autorite;
  }

  public String getMinistere() {
      return ministere;
  }

  public void setMinistere(String ministere) {
      this.ministere = ministere;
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

  public String getRenvoi() {
    return renvoi;
  }

  public void setRenvoi(String renvoi) {
    this.renvoi = renvoi;
  }

  public String getVisas() {
      return visas;
  }

  public void setVisas(String visas) {
      this.visas = visas;
  }

  public String getVisasHtml() {
      return visasHtml;
  }

  public void setVisasHtml(String visasHtml) {
      this.visasHtml = visasHtml;
  }

  public String getSignataires() {
      return signataires;
  }

  public void setSignataires(String signataires) {
      this.signataires = signataires;
  }

  public String getSignatairesHtml() {
      return signatairesHtml;
  }

  public void setSignatairesHtml(String signatairesHtml) {
      this.signatairesHtml = signatairesHtml;
  }

  public SignataireKali getSignataireKali() {
      return signataireKali;
  }

  public void setSignataireKali(SignataireKali signataireKali) {
      this.signataireKali = signataireKali;
  }

  public String getTravauxPreparatoires() {
      return travauxPreparatoires;
  }

  public void setTravauxPreparatoires(String travauxPreparatoires) {
      this.travauxPreparatoires = travauxPreparatoires;
  }

  public String getTravauxPreparatoiresHtml() {
      return travauxPreparatoiresHtml;
  }

  public void setTravauxPreparatoiresHtml(String travauxPreparatoiresHtml) {
      this.travauxPreparatoiresHtml = travauxPreparatoiresHtml;
  }

  public String getNota() {
      return nota;
  }

  public void setNota(String nota) {
      this.nota = nota;
  }

  public String getTexte() {
      return texte;
  }

  public void setTexte(String texte) {
      this.texte = texte;
  }

  public String getTexteHtml() {
      return texteHtml;
  }

  public void setTexteHtml(String texteHtml) {
      this.texteHtml = texteHtml;
  }

  public List<TexteSommaire> getSommaire() {
      return sommaire;
  }

  public List<Titrage> getTitragesKey() {
      return titragesKey;
  }

  public List<String> getTitrages() {
      return titrages;
  }

  public String getNatureNumero() {
      return natureNumero;
  }

  public void setNatureNumero(String natureNumero) {
      this.natureNumero = natureNumero;
  }

  public Date getDateVersement() {
      return dateVersement;
  }

  public void setDateVersement(Date dateVersement) {
      this.dateVersement = dateVersement;
  }

  public String getNumParution() {
      return numParution;
  }

  public void setNumParution(String numParution) {
      this.numParution = numParution;
  }

  public void setCitationJp(String citationJp) {
      this.citationJp = citationJp;
  }

  public String getCitationJp() {
      return citationJp;
  }

  public List<TexteLien> getLiens() {
      return liens;
  }

  public String getAnnePublicationBulletin() {
      return annePublicationBulletin;
  }

  public void setAnnePublicationBulletin(String annePublicationBulletin) {
      this.annePublicationBulletin = annePublicationBulletin;
  }

  public String getNumeroPublicationBulletin() {
      return numeroPublicationBulletin;
  }

  public void setNumeroPublicationBulletin(String numeroPublicationBulletin) {
      this.numeroPublicationBulletin = numeroPublicationBulletin;
  }

  public String getTypePublicationBulletin() {
      return typePublicationBulletin;
  }

  public void setTypePublicationBulletin(String typePublicationBulletin) {
      this.typePublicationBulletin = typePublicationBulletin;
  }

  public String getNotice() {
      return notice;
  }

  public void setNotice(String notice) {
      this.notice = notice;
  }

  public String getNoticeHtml() {
      return noticeHtml;
  }

  public void setNoticeHtml(String noticeHtml) {
      this.noticeHtml = noticeHtml;
  }

  public String getEmetteur() {
      return emetteur;
  }

  public void setEmetteur(String emetteur) {
      this.emetteur = emetteur;
  }

  public String getNotaHtml() {
      return notaHtml;
  }

  public void setNotaHtml(String notaHtml) {
      this.notaHtml = notaHtml;
  }

  public ConteneurTypeTexte getTypeTexte() {
      return typeTexte;
  }

  public void setTypeTexte(ConteneurTypeTexte typeTexte) {
      this.typeTexte = typeTexte;
  }

  public String getTitreLong() {
      return titreLong;
  }

  public void setTitreLong(String titreLong) {
      this.titreLong = titreLong;
  }

  public List<String> getMotsCles() {
      return motsCles;
  }

  public List<String> getAppellations() {
      return appellations;
  }

  public void setAppellations(List<String> appellations) {
      this.appellations = appellations;
  }

  public List<DossierLegislatif> getDossiersLegislatifs() {
      return dossiersLegislatifs;
  }

  public String getLienJo() {
      return lienJo;
  }

  public void setLienJo(String lienJo) {
      this.lienJo = lienJo;
  }

  public String getNumTexteJo() {
      return numTexteJo;
  }

  public void setNumTexteJo(String numTexteJo) {
      this.numTexteJo = numTexteJo;
  }

  public String getIdTexteJo() {
      return idTexteJo;
  }

  public void setIdTexteJo(String idTexteJo) {
      this.idTexteJo = idTexteJo;
  }

  public String getNumJo() {
      return numJo;
  }

  public void setNumJo(String numJo) {
      this.numJo = numJo;
  }

  public Date getDateJo() {
      return dateJo;
  }

  public void setDateJo(Date dateJo) {
      this.dateJo = dateJo;
  }

  public String getUrlCC() {
      return urlCC;
  }

  public void setUrlCC(String urlCC) {
      this.urlCC = urlCC;
  }

  public String getIdConteneur() {
      return idConteneur;
  }

  public void setIdConteneur(String idConteneur) {
      this.idConteneur = idConteneur;
  }

  public Date getRelevantDate() {
      return relevantDate;
  }

  public void setRelevantDate(Date relevantDate) {
      this.relevantDate = relevantDate;
  }

  public Boolean getInap() {
      return inap;
  }

  public void setInap(Boolean inap) {
      this.inap = inap;
  }

  public String getTypeDecision() {
      return typeDecision;
  }

  public void setTypeDecision(String typeDecision) {
      this.typeDecision = typeDecision;
  }

  public String getTypeControleNormes() {
      return typeControleNormes;
  }

  public void setTypeControleNormes(String typeControleNorme) {
      this.typeControleNormes = typeControleNorme;
  }

  public String getNumLoiDef() {
      return numLoiDef;
  }

  public void setNumLoiDef(String numLoiDef) {
      this.numLoiDef = numLoiDef;
  }

  public Date getDateLoiDef() {
      return dateLoiDef;
  }

  public void setDateLoiDef(Date dateLoiDef) {
      this.dateLoiDef = dateLoiDef;
  }

  public String getTitreLoiDef() {
      return titreLoiDef;
  }

  public void setTitreLoiDef(String titreLoiDef) {
      this.titreLoiDef = titreLoiDef;
  }

  public String getJuridictionJudiciaire() {
      return juridictionJudiciaire;
  }

  public void setJuridictionJudiciaire(String juridictionJudiciaire) {
      this.juridictionJudiciaire = juridictionJudiciaire;
  }

  public String getNumeroBo() {
      return numeroBo;
  }

  public void setNumeroBo(String numeroBo) {
      this.numeroBo = numeroBo;
  }

  public String getConditionDiffere() {
      return conditionDiffere;
  }

  public void setConditionDiffere(String conditionDiffere) {
      this.conditionDiffere = conditionDiffere;
  }

  public List<Conteneur> getConteneurs() {
      return conteneurs;
  }

  public String getCitationJpHtml() {
      return citationJpHtml;
  }

  public void setCitationJpHtml(String citationJpHtml) {
      this.citationJpHtml = citationJpHtml;
  }

  public String getResume() {
      return resume;
  }

  public String getResumeHtml() {
      return resumeHtml;
  }

  public void setResumeHtml(String resumeHtml) {
      this.resumeHtml = resumeHtml;
  }

  public void setResume(String resume) {
      this.resume = resume;
  }

  public String getRectificatif() {
      return rectificatif;
  }

  public void setRectificatif(String rectificatif) {
      this.rectificatif = rectificatif;
  }

  public String getObservations() {
      return observations;
  }

  public void setObservations(String observations) {
      this.observations = observations;
  }

public String getAncienId() {
  return ancienId;
}

public void setAncienId(String ancienId) {
  this.ancienId = ancienId;
}

public String getDemandeur() {
  return demandeur;
}

public void setDemandeur(String demandeur) {
  this.demandeur = demandeur;
}

  public String getPagePdf() {
      return pagePdf;
  }

  public void setPagePdf(String pagePdf) {
      this.pagePdf = pagePdf;
  }

  public String getInfosRestructurationBranche() { return infosRestructurationBranche; }

  public void setInfosRestructurationBranche(String infosRestructurationBranche) { this.infosRestructurationBranche = infosRestructurationBranche; }

  public String getInfosRestructurationBrancheHtml() { return infosRestructurationBrancheHtml; }

  public void setInfosRestructurationBrancheHtml(String infosRestructurationBrancheHtml) { this.infosRestructurationBrancheHtml = infosRestructurationBrancheHtml; }

  public String getDescriptionFusion() { return descriptionFusion; }

  public void setDescriptionFusion(String descriptionFusion) { this.descriptionFusion = descriptionFusion; }

  public String getDescriptionFusionHtml() { return descriptionFusionHtml; }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) { this.descriptionFusionHtml = descriptionFusionHtml; }

  public String getInfosComplementaires() { return infosComplementaires; }

  public void setInfosComplementaires(String infosComplementaires) { this.infosComplementaires = infosComplementaires; }

  public String getInfosComplementairesHtml() { return infosComplementairesHtml; }

  public void setInfosComplementairesHtml(String infosComplementairesHtml) { this.infosComplementairesHtml = infosComplementairesHtml; }

  public List<String> getNotaSectionsAafficher() { return notaSectionsAafficher; }

  public void setNotaSectionsAafficher(List<String> notaSectionsAafficher) { this.notaSectionsAafficher = notaSectionsAafficher; }

}
