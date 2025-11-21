package fr.gouv.lf.commons.impl.model.texte;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.es.intf.IIdentifiable;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

public class FlatTexteVersion extends FlatTexte implements IIdentifiable {

  // Meta données versions
  private Date dateDebutVersion;
  private Date dateFinVersion;

  public FlatTexteVersion() {
  }

  public FlatTexteVersion(TexteSimple texte, Date dateDebutVersion) {
      this.id = texte.getId() + "_" + LegifranceDateUtils.getDate(dateDebutVersion, "dd-MM-yyyy");
      this.idEli = texte.getIdEli();
      this.idEliAlias = texte.getIdEliAlias();
      this.origine = texte.getOrigine();
      this.nature = texte.getNature();
      this.cid = texte.getCid();
      this.num = texte.getNum();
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
      this.inap = texte.getInap();
      this.appellations = texte.getAppellations();
      if("JORF".equals(texte.getOrigine()) && "DIRECTIVE_EURO".equals(texte.getNature())) {
        this.motsCles = texte.getMotsCles();
        this.resume = texte.getResume();
        this.resumeHtml = texte.getResumeHtml();
        this.rectificatif = texte.getRectificatif();
        this.liens = texte.getLiens();
        this.observations = texte.getObservations();
        this.nota = StringUtils.EMPTY;
        this.notaHtml = StringUtils.EMPTY;
      }

      if (StringUtils.isNoneBlank(texte.getNature(), texte.getNum())) {
        this.natureNumero = texte.getNature() + " " + texte.getNum();
      }

      for (TexteSommaire sommaireTexte : texte.getSommaire()) {
        this.sommaire.add(sommaireTexte);
      }

      // Meta données versions
      this.dateDebutVersion = dateDebutVersion;
      this.relevantDate = texte.getRelevantDate();

      this.dossiersLegislatifs.addAll(texte.getDossiersLegislatifs());
  }

  public Date getDateDebutVersion() {
      return dateDebutVersion;
  }

  public void setDateDebutVersion(Date dateDebutVersion) {
      this.dateDebutVersion = dateDebutVersion;
  }

  public Date getDateFinVersion() {
      return dateFinVersion;
  }

  public void setDateFinVersion(Date dateFinVersion) {
      this.dateFinVersion = dateFinVersion;
  }

}
