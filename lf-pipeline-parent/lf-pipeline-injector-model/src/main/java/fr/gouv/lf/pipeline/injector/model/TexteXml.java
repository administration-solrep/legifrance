package fr.gouv.lf.pipeline.injector.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.google.common.collect.Maps;

import fr.gouv.lf.commons.core.enums.ConteneurTypeTexte;
import fr.gouv.lf.pipeline.injector.model.article.ArticleConteneurXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteDecisionAttaqueeXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteLienXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteSignataireKaliXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteSommaireXml;

public class TexteXml {

  private String id;
  private String ancienId;
  private String idEli;
  private String idEliAlias;
  private String origine;
  private String nature;
  private String cid;
  private String num;
  private String numeroBo;
  private String numParution;
  private String juridiction;
  private String natureJuridiction;
  private String solution;
  private List<String> numeroAffaire = new ArrayList<>();
  private String numsequence;
  private String nor;
  private String typeDecision;
  private String natureQualifiee;
  private String natureDelib;
  private Date datePubli;
  private Date dateTexte;
  private Date dateDerniereModif;
  private String originePubli;
  private String publicationRecueil;
  private String formation;
  private String provenance;
  private TexteDecisionAttaqueeXml decisionAttaquee;
  private String siegeAppel;
  private String president;
  private String avocatGl;
  private String avocats;
  private String rapporteur;
  private String commissaire;
  private String ecli;
  private String version;
  private String titre;
  private String titreLong;
  private String titreJo;
  private String lienJo;
  private String numTexteJo;
  private String idTexteJo;
  private String numJo;
  private Date dateJo;
  private String idConteneur;
  private String urlCC;
  private String etat;
  private Date dateDebut;
  private Date dateFin;
  private String autorite;
  private String ministere;
  private String emetteur;
  private String appliGeo;
  private List<String> codesNomenclatures = new ArrayList<>();
  private String renvoi;
  private String visas;
  private String visasHtml;
  private String signataires;
  private String signatairesHtml;
  private TexteSignataireKaliXml signataireKali;
  private String travauxPreparatoires;
  private String travauxPreparatoiresHtml;
  private String nota;
  private String notaHtml;
  private String texte;
  private String texteHtml;
  private Map<String, TexteSommaireXml> sommaire = Maps.newLinkedHashMap();
  private List<String> titrages = new ArrayList<>();
  private String natureNumero;
  private Date dateVersement;
  private String citationJp;
  private String citationJpHtml;
  private List<TexteLienXml> liens = new ArrayList<>();
  private String annePublicationBulletin;
  private String numeroPublicationBulletin;
  private String typePublicationBulletin;
  private String notice;
  private String noticeHtml;
  private Boolean inap;
  private ConteneurTypeTexte typeTexte;
  private List<String> motsCles = new ArrayList<>();
  private List<String> appellations = new ArrayList<>();
  private String versionPrecedente;
  private List<String> dossiersLegislatifsIds = new ArrayList<>();
  private String typeControleNormes;
  private String numLoiDef;
  private Date dateLoiDef;
  private String titreLoiDef;
  private String juridictionJudiciaire;
  private String conditionDiffere;
  private List<ArticleConteneurXml> conteneurs = new ArrayList<>();
  private String resume;
  private String resumeHtml;
  private String rectificatif;
  private String observations;
  private String demandeur;
  private String libelleExtension;
  private String libelleElargissement;
  private String pagePdf;
  private String infosRestructurationBranche;
  private String infosRestructurationBrancheHtml;
  private String descriptionFusion;
  private String descriptionFusionHtml;
  private String infosComplementaires;
  private String infosComplementairesHtml;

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

  public String getSolution() {
    return solution;
  }

  public void setSolution(String solution) {
    this.solution = solution;
  }

  public List<String> getNumeroAffaire() {
    return numeroAffaire;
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

  public String getTypeDecision() {
    return typeDecision;
  }

  public void setTypeDecision(String typeDecision) {
    this.typeDecision = typeDecision;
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

  public Date getDateTexte() {
    return dateTexte;
  }

  public void setDateTexte(Date dateTexte) {
    this.dateTexte = dateTexte;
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

  public TexteDecisionAttaqueeXml getDecisionAttaquee() {
    return decisionAttaquee;
  }

  public void setDecisionAttaquee(TexteDecisionAttaqueeXml decisionAttaquee) {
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

  public TexteSignataireKaliXml getSignataireKali() {
    return signataireKali;
  }

  public void setSignataireKali(TexteSignataireKaliXml signataireKali) {
    this.signataireKali = signataireKali;
  }

  public String getTravauxPreparatoires() {
    return travauxPreparatoires;
  }

  public void setTravauxPreparatoires(String travauxPreparatoires) {
    this.travauxPreparatoires = travauxPreparatoires;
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

  public String getNatureNumero() {
    return natureNumero;
  }

  public void setNatureNumero(String natureNumero) {
    this.natureNumero = natureNumero;
  }

  public String getNatureJuridiction() {
    return natureJuridiction;
  }

  public void setNatureJuridiction(String natureJuridiction) {
    this.natureJuridiction = natureJuridiction;
  }

  public Date getDateVersement() {
    return dateVersement;
  }

  public void setDateVersement(Date dateVersement) {
    this.dateVersement = dateVersement;
  }

  public String getSignatairesHtml() {
    return signatairesHtml;
  }

  public void setSignatairesHtml(String signatairesHtml) {
    this.signatairesHtml = signatairesHtml;
  }

  public String getTravauxPreparatoiresHtml() {
    return travauxPreparatoiresHtml;
  }

  public void setTravauxPreparatoiresHtml(String travauxPreparatoiresHtml) {
    this.travauxPreparatoiresHtml = travauxPreparatoiresHtml;
  }

  public String getCitationJp() {
    return citationJp;
  }

  public void setCitationJp(String citationJp) {
    this.citationJp = citationJp;
  }

  public List<TexteLienXml> getLiens() {
    return liens;
  }

  public void setAnnePublicationBulletin(String annePublicationBulletin) {
    this.annePublicationBulletin = annePublicationBulletin;
  }

  public void setNumeroPublicationBulletin(String numeroPublicationBulletin) {
    this.numeroPublicationBulletin = numeroPublicationBulletin;
  }

  public void setTypePublicationBulletin(String typePublicationBulletin) {
    this.typePublicationBulletin = typePublicationBulletin;
  }

  public String getAnnePublicationBulletin() {
    return annePublicationBulletin;
  }

  public String getNumeroPublicationBulletin() {
    return numeroPublicationBulletin;
  }

  public String getTypePublicationBulletin() {
    return typePublicationBulletin;
  }

  public String getNumParution() {
    return numParution;
  }

  public void setNumParution(String numParution) {
    this.numParution = numParution;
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

  public String getTitreLong() {
    return titreLong;
  }

  public void setTitreLong(String titreLong) {
    this.titreLong = titreLong;
  }

  public ConteneurTypeTexte getTypeTexte() {
    return typeTexte;
  }

  public void setTypeTexte(ConteneurTypeTexte typeTexte) {
    this.typeTexte = typeTexte;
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

  public List<String> getDossiersLegislatifsIds() {
    return dossiersLegislatifsIds;
  }

  public String getLienJo() {
    return lienJo;
  }

  public void setLienJo(String lienJo) {
    this.lienJo = lienJo;
  }

  public String getUrlCC() {
    return urlCC;
  }

  public void setUrlCC(String urlCC) {
    this.urlCC = urlCC;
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

  public String getIdConteneur() {
    return idConteneur;
  }

  public void setIdConteneur(String idConteneur) {
    this.idConteneur = idConteneur;
  }

  public Map<String, TexteSommaireXml> getSommaire() {
    return sommaire;
  }

  public List<String> getTitrages() {
    return titrages;
  }

  public String getVersionPrecedente() {
    return versionPrecedente;
  }

  public void setVersionPrecedente(String versionPrecedente) {
    this.versionPrecedente = versionPrecedente;
  }

  public String getTypeControleNormes() {
    return typeControleNormes;
  }

  public void setTypeControleNormes(String typeControleNormes) {
    this.typeControleNormes = typeControleNormes;
  }

  public Boolean getInap() {
    return inap;
  }

  public void setInap(Boolean inap) {
    this.inap = inap;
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

  public void agregeTitreLoiDef(String titreLoiDef) {
    if (this.titreLoiDef == null) {
      this.titreLoiDef = titreLoiDef;
    } else {
      StringBuilder agregat = new StringBuilder(this.titreLoiDef);
      agregat.append(" ");
      agregat.append(titreLoiDef);
      this.titreLoiDef = agregat.toString();
    }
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

  public List<ArticleConteneurXml> getConteneurs() {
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

  public void setResume(String resume) {
    this.resume = resume;
  }

  public String getResumeHtml() {
    return resumeHtml;
  }

  public void setResumeHtml(String resumeHtml) {
    this.resumeHtml = resumeHtml;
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

  public String getDemandeur() {
    return demandeur;
  }

  public void setDemandeur(String demandeur) {
    this.demandeur = demandeur;
  }

  public String getAncienId() {
    return ancienId;
  }

  public void setAncienId(String ancienId) {
    this.ancienId = ancienId;
  }

  public String getLibelleExtension() {
    return libelleExtension;
  }

  public void setLibelleExtension(String libelleExtension) {
    this.libelleExtension = libelleExtension;
  }

  public String getLibelleElargissement() {
    return libelleElargissement;
  }

  public void setLibelleElargissement(String libelleElargissement) {
    this.libelleElargissement = libelleElargissement;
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
}
