package fr.gouv.lf.commons.impl.model.texte;

import fr.gouv.lf.commons.core.enums.ConteneurTypeTexte;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import fr.gouv.lf.commons.impl.model.article.Conteneur;
import fr.gouv.lf.commons.impl.model.article.FlatArticle;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FlatTexte implements IIdentifiable, IMarqueES {

  // Meta données textes
  protected String id;
  protected String idConteneur;
  protected String idEli;
  protected String idEliAlias;
  protected String origine;
  protected String nature;
  protected String cid;
  protected String num;
  protected String numeroBo;
  protected String numParution;
  protected String pagePdf;
  protected String juridiction;
  protected String solution;
  protected List<String> numeroAffaire = new ArrayList<>();
  protected String numsequence;
  protected String nor;
  protected String natureQualifiee;
  protected String natureDelib;
  protected Date datePubli;
  protected Date datePubliComputed;
  protected Date dateTexte;
  protected Date dateTexteComputed;
  protected Date dateDerniereModif;
  protected String originePubli;
  protected String publicationRecueil;
  protected String formation;
  protected String provenance;
  protected DecisionAttaquee decisionAttaquee;
  protected String siegeAppel;
  protected String president;
  protected String avocatGl;
  protected String avocats;
  protected String rapporteur;
  protected String commissaire;
  protected String ecli;
  protected String version;
  protected String titre;
  protected String titreLong;
  protected String titreJo;
  protected String etat;
  protected Date dateDebut;
  protected Date dateFin;
  protected String autorite;
  protected String ministere;
  protected String emetteur;
  protected String appliGeo;
  protected List<String> codesNomenclatures = new ArrayList<>();
  protected String renvoi;
  protected String visas;
  protected String visasHtml;
  protected String signataires;
  protected String signatairesHtml;
  protected SignataireKali signataireKali;
  protected String travauxPreparatoires;
  protected String travauxPreparatoiresHtml;
  protected String nota;
  protected Boolean inap;
  protected String notaHtml;
  protected String texte;
  protected String texteHtml;
  protected List<TexteSommaire> sommaire = new ArrayList<>();
  protected String notice;
  protected String noticeHtml;
  protected String typeTexte;
  protected List<String> motsCles = new ArrayList<>();
  protected List<String> appellations = new ArrayList<>();
  protected List<String> activitePro = new ArrayList<>();
  protected List<DossierLegislatif> dossiersLegislatifs = new ArrayList<>();
  protected String titreLoiDef;
  protected String juridictionJudiciaire;

  protected String natureNumero;
  protected Date relevantDate;
  protected String conditionDiffere;
  protected String rectificatif;
  protected String resume;
  protected String resumeHtml;
  protected List<TexteLien> liens;
  protected String observations;
  protected String ancienId;
  protected String libelleExtension;
  protected String libelleElargissement;

  // Nouvelles metadonnées
  protected List<FlatArticle> articles = new ArrayList<>();
  protected List<FlatArticle> articlesConsultation = new ArrayList<>();

  protected List<Conteneur> conteneurs = new ArrayList<>();

  private String refInjection;
  private String idTechInjection;

  private String infosRestructurationBranche;
  private String infosRestructurationBrancheHtml;
  private String descriptionFusion;
  private String descriptionFusionHtml;
  private String infosComplementaires;
  private String infosComplementairesHtml;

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

  public FlatTexte() {
  }

  public FlatTexte(FlatTexte texte) {
      this.id = texte.getId();
      this.idEli = texte.getIdEli();
      this.idEliAlias = texte.getIdEliAlias();
      this.origine = texte.getOrigine();
      this.nature = texte.getNature();
      this.cid = texte.getCid();
      this.num = texte.getNum();
      this.numeroBo = texte.getNumeroBo();
      this.numParution = texte.getNumParution();
      this.pagePdf = texte.getPagePdf();
      this.juridiction = texte.getJuridiction();
      this.solution = texte.getSolution();
      this.numeroAffaire = texte.getNumeroAffaire();
      this.numsequence = texte.getNumsequence();
      this.nor = texte.getNor();
      this.natureQualifiee = texte.getNatureQualifiee();
      this.natureDelib = texte.getNatureDelib();
      this.datePubli = texte.getDatePubli();
      this.datePubliComputed = texte.getDatePubliComputed();
      this.dateTexte = texte.getDateTexte();
      this.dateTexteComputed = texte.getDateTexteComputed();
      this.dateDerniereModif = texte.getDateDerniereModif();
      this.originePubli = texte.getOriginePubli();
      this.publicationRecueil = texte.getPublicationRecueil();
      this.formation = texte.getFormation();
      this.provenance = texte.getProvenance();
      this.decisionAttaquee = texte.getDecisionAttaquee();
      this.siegeAppel = texte.getSiegeAppel();
      this.president = texte.getPresident();
      this.avocatGl = texte.getAvocatGl();
      this.avocats = texte.getAvocats();
      this.rapporteur = texte.getRapporteur();
      this.commissaire = texte.getCommissaire();
      this.ecli = texte.getEcli();
      this.version = texte.getVersion();
      this.titre = texte.getTitre();
      this.titreLong = texte.getTitreLong();
      this.titreJo = texte.getTitreJo();
      this.etat = texte.getEtat();
      this.dateDebut = texte.getDateDebut();
      this.dateFin = texte.getDateFin();
      this.autorite = texte.getAutorite();
      this.ministere = texte.getMinistere();
      this.emetteur = texte.getEmetteur();
      this.appliGeo = texte.getAppliGeo();
      this.codesNomenclatures = texte.getCodesNomenclatures();
      this.renvoi = texte.getRenvoi();
      this.visas = texte.getVisas();
      this.visasHtml = texte.getVisasHtml();
      this.signataires = texte.getSignataires();
      this.signatairesHtml = texte.getSignatairesHtml();
      this.signataireKali = texte.getSignataireKali();
      this.travauxPreparatoires = texte.getTravauxPreparatoires();
      this.travauxPreparatoiresHtml = texte.getTravauxPreparatoiresHtml();
      this.nota = texte.getNota();
      this.notaHtml = texte.getNotaHtml();
      this.texte = texte.getTexte();
      this.texteHtml = texte.getTexteHtml();
      this.notice = texte.getNotice();
      this.noticeHtml = texte.getNoticeHtml();
      this.motsCles.addAll(texte.getMotsCles());
      this.appellations.addAll(texte.getAppellations());
      this.dossiersLegislatifs.addAll(texte.getDossiersLegislatifs());
      this.idConteneur = texte.getIdConteneur();
      this.inap = texte.getInap();
      this.titreLoiDef = texte.getTitreLoiDef();
      this.juridictionJudiciaire = texte.getJuridictionJudiciaire();
      this.conditionDiffere = texte.getConditionDiffere();
      this.infosRestructurationBranche = texte.getInfosRestructurationBranche();
      this.infosRestructurationBrancheHtml = texte.getInfosRestructurationBrancheHtml();
      this.descriptionFusion = texte.getDescriptionFusion();
      this.descriptionFusionHtml = texte.getDescriptionFusionHtml();
      this.infosComplementaires = texte.getInfosComplementaires();
      this.infosComplementairesHtml = texte.getInfosComplementairesHtml();

      this.typeTexte = texte.getTypeTexte();
      if (StringUtils.isNoneBlank(texte.getNature(), texte.getNum())) {
        this.natureNumero = texte.getNature() + " " + texte.getNum();
      }

      this.relevantDate = texte.getRelevantDate();

      for (TexteSommaire sommaireTexte : texte.getSommaire()) {
        this.sommaire.add(sommaireTexte);
      }

      this.conteneurs.addAll(texte.getConteneurs());
      this.articles.addAll(texte.getArticles());
  }

  public FlatTexte(TexteSimple texte) {
      this.id = texte.getId();
      this.idEli = texte.getIdEli();
      this.idEliAlias = texte.getIdEliAlias();
      this.origine = texte.getOrigine();
      this.nature = texte.getNature();
      this.cid = texte.getCid();
      this.num = texte.getNum();
      this.numeroBo = texte.getNumeroBo();
      this.numParution = texte.getNumParution();
      this.pagePdf = texte.getPagePdf();
      this.juridiction = texte.getJuridiction();
      this.solution = texte.getSolution();
      this.numeroAffaire = texte.getNumeroAffaire();
      this.numsequence = texte.getNumsequence();
      this.nor = texte.getNor();
      this.natureQualifiee = texte.getNatureQualifiee();
      this.natureDelib = texte.getNatureDelib();
      this.datePubli = texte.getDatePubli();
      this.datePubliComputed = texte.getDatePubliComputed();
      this.dateTexte = texte.getDateTexte();
      this.dateTexteComputed = texte.getDateTexteComputed();
      this.dateDerniereModif = texte.getDateDerniereModif();
      this.originePubli = texte.getOriginePubli();
      this.publicationRecueil = texte.getPublicationRecueil();
      this.formation = texte.getFormation();
      this.provenance = texte.getProvenance();
      this.decisionAttaquee = texte.getDecisionAttaquee();
      this.siegeAppel = texte.getSiegeAppel();
      this.president = texte.getPresident();
      this.avocatGl = texte.getAvocatGl();
      this.avocats = texte.getAvocats();
      this.rapporteur = texte.getRapporteur();
      this.commissaire = texte.getCommissaire();
      this.ecli = texte.getEcli();
      this.version = texte.getVersion();
      this.titre = texte.getTitre();
      this.titreLong = texte.getTitreLong();
      this.titreJo = texte.getTitreJo();
      this.etat = texte.getEtat();
      this.dateDebut = texte.getDateDebut();
      this.dateFin = texte.getDateFin();
      this.autorite = texte.getAutorite();
      this.ministere = texte.getMinistere();
      this.emetteur = texte.getEmetteur();
      this.appliGeo = texte.getAppliGeo();
      this.codesNomenclatures = texte.getCodesNomenclatures();
      this.renvoi = texte.getRenvoi();
      this.visas = texte.getVisas();
      this.visasHtml = texte.getVisasHtml();
      this.signataires = texte.getSignataires();
      this.signatairesHtml = texte.getSignatairesHtml();
      this.signataireKali = texte.getSignataireKali();
      this.travauxPreparatoires = texte.getTravauxPreparatoires();
      this.travauxPreparatoiresHtml = texte.getTravauxPreparatoiresHtml();
      this.nota = texte.getNota();
      this.notaHtml = texte.getNotaHtml();
      this.texte = texte.getTexte();
      this.texteHtml = texte.getTexteHtml();
      this.notice = texte.getNotice();
      this.noticeHtml = texte.getNoticeHtml();
      this.motsCles.addAll(texte.getMotsCles());
      this.appellations.addAll(texte.getAppellations());
      this.dossiersLegislatifs.addAll(texte.getDossiersLegislatifs());
      this.idConteneur = texte.getIdConteneur();
      this.inap = texte.getInap();
      this.titreLoiDef = texte.getTitreLoiDef();
      this.juridictionJudiciaire = texte.getJuridictionJudiciaire();
      this.conditionDiffere = texte.getConditionDiffere();
      this.ancienId = texte.getAncienId();
      this.infosRestructurationBranche = texte.getInfosRestructurationBranche();
      this.infosRestructurationBrancheHtml = texte.getInfosRestructurationBrancheHtml();
      this.descriptionFusion = texte.getDescriptionFusion();
      this.descriptionFusionHtml = texte.getDescriptionFusionHtml();
      this.infosComplementaires = texte.getInfosComplementaires();
      this.infosComplementairesHtml = texte.getInfosComplementairesHtml();

      if (texte.getTypeTexte() != null) {
        this.typeTexte = texte.getTypeTexte().name();
        if (!ConteneurTypeTexte.TEXTE_BASE.equals(texte.getTypeTexte())) {
            motsCles.clear();
        }
      }
      if (StringUtils.isNoneBlank(texte.getNature(), texte.getNum())) {
        this.natureNumero = texte.getNature() + " " + texte.getNum();
      }

      this.relevantDate = texte.getRelevantDate();

      for (TexteSommaire sommaireTexte : texte.getSommaire()) {
        this.sommaire.add(sommaireTexte);
      }

      this.conteneurs.addAll(texte.getConteneurs());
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

  public String getNatureNumero() {
      return natureNumero;
  }

  public void setNatureNumero(String natureNumero) {
      this.natureNumero = natureNumero;
  }

  public List<FlatArticle> getArticles() {
      return articles;
  }

  public void setArticles(List<FlatArticle> articles) {
      this.articles = articles;
  }


  public List<FlatArticle> getArticlesConsultation() {
      return articlesConsultation;
  }

  public void setArticlesConsultation(List<FlatArticle> articlesConsultation) {
      this.articlesConsultation = articlesConsultation;
  }

  public List<Conteneur> getConteneurs() {
      return conteneurs;
  }

  public void setConteneurs(List<Conteneur> conteneurs) {
      this.conteneurs = conteneurs;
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

  public String getTypeTexte() {
      return typeTexte;
  }

  public void setTypeTexte(String typeTexte) {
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

  public List<DossierLegislatif> getDossiersLegislatifs() {
      return dossiersLegislatifs;
  }

  public Date getRelevantDate() {
      return relevantDate;
  }

  public void setRelevantDate(Date relevantDate) {
      this.relevantDate = relevantDate;
  }

  public String getIdConteneur() {
      return idConteneur;
  }

  public void setIdConteneur(String idConteneur) {
      this.idConteneur = idConteneur;
  }

  public Boolean getInap() {
      return inap;
  }

  public void setInap(Boolean inap) {
      this.inap = inap;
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

  public List<String> getActivitePro() {
      return activitePro;
  }

  public String getConditionDiffere() {
      return conditionDiffere;
  }

  public void setConditionDiffere(String conditionDiffere) {
      this.conditionDiffere = conditionDiffere;
  }

  public String getRectificatif() {
      return rectificatif;
  }

  public void setRectificatif(String rectificatif) {
      this.rectificatif = rectificatif;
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

  public List<TexteLien> getLiens() {
      return liens;
  }

  public void setLiens(List<TexteLien> liens) {
      this.liens = liens;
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
