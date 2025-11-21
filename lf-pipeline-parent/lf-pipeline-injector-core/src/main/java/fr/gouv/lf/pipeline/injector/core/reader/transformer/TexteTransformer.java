package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;

import fr.gouv.lf.commons.impl.model.nomenclature.Titrage;
import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.Conteneur;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.commons.impl.model.texte.DecisionAttaquee;
import fr.gouv.lf.commons.impl.model.texte.SignataireKali;
import fr.gouv.lf.commons.impl.model.texte.TexteLien;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.commons.impl.model.texte.TexteSommaire;
import fr.gouv.lf.pipeline.injector.core.utils.NatureTransformationUtils;
import fr.gouv.lf.pipeline.injector.model.TexteXml;
import fr.gouv.lf.pipeline.injector.model.article.ArticleConteneurXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteDecisionAttaqueeXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteLienXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteSignataireKaliXml;
import fr.gouv.lf.pipeline.injector.model.texte.TexteSommaireXml;

public class TexteTransformer implements XmlToEsTransformer<TexteXml, TexteSimple> {
  private static final String COURS_A_RENSEIGNER = "Cours_a_renseigner";

  /**
   * Constructeur privé
   */
  private TexteTransformer() {
      // NOP
  }

  private static class TexteTransformerHolder {
      private TexteTransformerHolder() {
        // NOP
      }

      private static final TexteTransformer instance = new TexteTransformer();
  }

  public static TexteTransformer getInstance() {
      return TexteTransformerHolder.instance;
  }

  public TexteSimple transform(TexteXml xml) {
      if (xml == null) {
        return null;
      }

      TexteSimple es = new TexteSimple();

      // Transfert d'attributs simples
      es.setAncienId(xml.getAncienId());
      es.setAppliGeo(xml.getAppliGeo());
      es.setAutorite(xml.getAutorite());
      es.setAvocatGl(xml.getAvocatGl());
      es.setAvocats(xml.getAvocats());
      es.setCid(xml.getCid());
      es.setCommissaire(xml.getCommissaire());
      es.setDateDebut(xml.getDateDebut());
      es.setDateDerniereModif(xml.getDateDerniereModif());
      es.setDateFin(xml.getDateFin());
      es.setDatePubli(xml.getDatePubli());
      es.setDatePubliComputed(LegifranceDateUtils.manageNullDate(xml.getDatePubli()));
      es.setDateTexte(xml.getDateTexte());
      es.setDateTexteComputed(LegifranceDateUtils.manageNullDate(xml.getDateTexte()));
      es.setEcli(xml.getEcli());
      es.setEmetteur(xml.getEmetteur());
      es.setEtat(xml.getEtat());
      es.setFormation(xml.getFormation());
      es.setId(xml.getId());
      es.setIdEli(xml.getIdEli());
      es.setIdEliAlias(xml.getIdEliAlias());
      es.setJuridiction(xml.getJuridiction());
      es.setNatureJuridiction(xml.getNatureJuridiction());
      es.setMinistere(xml.getMinistere());
      // Fusion des différentes natures de type loi pour LEGI
      if (xml.getId().startsWith("LEGI")) {
        es.setNature(NatureTransformationUtils.transformNatureLoiLoda(xml.getNature()));
      } else {
        es.setNature(NatureTransformationUtils.transformNatureCnil(xml.getNature()));
      }
      es.setNatureDelib("CNIL".equals(xml.getOrigine())
            ? NatureTransformationUtils.transformNatureDelibCnil(xml.getNatureDelib())
        : xml.getNatureDelib());
    es.setNatureQualifiee(xml.getNatureQualifiee());
      es.setNatureNumero(xml.getNatureNumero());
      es.setNor(xml.getNor());
      es.setNota(xml.getNota());
      es.setNotaHtml(transformHtml(xml.getNotaHtml()));
      es.setNum("CNIL".equals(xml.getOrigine()) ? transformCnilNum(xml.getNum()) : xml.getNum());
      es.setNumeroBo(xml.getNumeroBo());
      es.setNumParution(xml.getNumParution());
      es.setNumsequence(xml.getNumsequence());
      es.setOrigine(xml.getOrigine());
      es.setOriginePubli(xml.getOriginePubli());
      es.setPagePdf(xml.getPagePdf());
      es.setPresident(xml.getPresident());
      es.setProvenance(xml.getProvenance());
      if ((xml.getId().startsWith("CETA") || xml.getId().startsWith("JURI")
            || xml.getId().startsWith("JUFI") || xml.getId().startsWith("CONSTIT"))
            && StringUtils.isBlank(xml.getPublicationRecueil())) {
        es.setPublicationRecueil("C");
      } else {
        es.setPublicationRecueil(xml.getPublicationRecueil());
      }
      es.setRapporteur(xml.getRapporteur());
      es.setRenvoi(xml.getRenvoi());
      es.setSiegeAppel(xml.getSiegeAppel());
      es.setSignataires(xml.getSignataires());
      es.setSignatairesHtml(transformHtml(xml.getSignatairesHtml()));
      es.setSolution(xml.getSolution());
      es.setTexte(xml.getTexte());
      es.setTexteHtml(transformHtml(xml.getTexteHtml()));
      es.setTitre(xml.getTitre());
      es.setTitreLong(xml.getTitreLong());
      es.setTitreJo(xml.getTitreJo());
      es.setTravauxPreparatoires(xml.getTravauxPreparatoires());
      es.setTravauxPreparatoiresHtml(transformHtml(xml.getTravauxPreparatoiresHtml()));
      es.setVersion(xml.getVersion());
      es.setVisas(xml.getVisas());
      es.setVisasHtml(transformHtml(xml.getVisasHtml()));
      es.setDateVersement(xml.getDateVersement());
      es.setCitationJp(xml.getCitationJp());
      es.setCitationJpHtml(transformHtml(xml.getCitationJpHtml()));
      es.setAnnePublicationBulletin(xml.getAnnePublicationBulletin());
      es.setNumeroPublicationBulletin(xml.getNumeroPublicationBulletin());
      es.setTypePublicationBulletin(xml.getTypePublicationBulletin());
      es.setNotice(xml.getNotice());
      es.setNoticeHtml(transformHtml(xml.getNoticeHtml()));
      es.setTypeTexte(xml.getTypeTexte());
      es.getMotsCles().addAll(xml.getMotsCles());
      es.getAppellations().addAll(xml.getAppellations());
      es.setUrlCC(xml.getUrlCC());
      es.setLienJo(xml.getLienJo());
      es.setNumTexteJo(xml.getNumTexteJo());
      es.setIdTexteJo(xml.getIdTexteJo());
      es.setNumJo(xml.getNumJo());
      es.setDateJo(xml.getDateJo());
      es.setIdConteneur(xml.getIdConteneur());
      es.setTypeDecision(xml.getTypeDecision());
      es.setTypeControleNormes(xml.getTypeControleNormes());
      es.setNumLoiDef(xml.getNumLoiDef());
      es.setDateLoiDef(xml.getDateLoiDef());
      es.setInap(xml.getInap());
      es.setTitreLoiDef(xml.getTitreLoiDef());
      es.setJuridictionJudiciaire(xml.getJuridictionJudiciaire());
      es.setConditionDiffere(xml.getConditionDiffere());
      es.setResume(xml.getResume());
      es.setResumeHtml(transformHtml(xml.getResumeHtml()));
      es.setRectificatif(xml.getRectificatif());
      es.setObservations(xml.getObservations());
      es.setInfosRestructurationBranche(xml.getInfosRestructurationBranche());
      es.setInfosRestructurationBrancheHtml(transformHtml(xml.getInfosRestructurationBrancheHtml()));
      es.setDescriptionFusion(xml.getDescriptionFusion());
      es.setDescriptionFusionHtml(transformHtml(xml.getDescriptionFusionHtml()));
      es.setInfosComplementaires(xml.getInfosComplementaires());
      es.setInfosComplementairesHtml(transformHtml(xml.getInfosComplementairesHtml()));

      // Transfert de listes simples
      es.getCodesNomenclatures().addAll(xml.getCodesNomenclatures());
      es.getNumeroAffaire().addAll(xml.getNumeroAffaire());
      es.getTitrages().addAll(xml.getTitrages());
      es.getTitragesKey().addAll(transformTitrageXml(xml.getTitrages()));


      // Construction
      DecisionAttaquee decisionAttaquee = null;
      if (xml.getDecisionAttaquee() != null) {
        decisionAttaquee = transform(xml.getDecisionAttaquee());
      }
      es.setDecisionAttaquee(decisionAttaquee);

      SignataireKali signataireKali = null;
      if (xml.getSignataireKali() != null) {
        signataireKali = transform(xml.getSignataireKali());
      }
      es.setSignataireKali(signataireKali);

      xml.getLiens().forEach(lien -> es.getLiens().add(transform(lien)));

      if (xml.getDateTexte() != null
            && !LegifranceDateUtils.getNullValue().equals(xml.getDateTexte())) {
        es.setRelevantDate(xml.getDateTexte());
      } else {
        es.setRelevantDate(xml.getDatePubli());
      }

      String xmlOrigine = xml.getOrigine();
      if (StringUtils.isNotEmpty(xmlOrigine) && isForJuriOrCetatOrJufi(xmlOrigine)) {
        //[ALM-1147][Mantis-13458] se baser sur la valeur de la provenance pour identifier le cours des juritextes
        String cours = getCours(es.getProvenance());
        for (Entry<String, TexteSommaireXml> entry : xml.getSommaire().entrySet()) {
            TexteSommaire sommaire = new TexteSommaire(entry.getKey());
            TexteSommaireXml value = entry.getValue();
            if(Fond.CETAT.name().equals(xmlOrigine)) {
                sommaire.setAbstrats(concatString("CETAT", value.getSctPrincipal()));
                sommaire.setResumePrincipal(value.getAna());
            } else {
              sommaire.setAbstrats(value.getAna());
                sommaire.setResumePrincipal(concatString(cours, value.getSctPrincipal()));
            }
            if(Fond.JURI.name().equals(xmlOrigine)) {
              sommaire.setAutreResume(concatString(cours, value.getSctReference()));
            }
            es.getSommaire().add(sommaire);
        }
      }

      for (ArticleConteneurXml conteneur : xml.getConteneurs()) {
        es.getConteneurs().add(transform(conteneur));
      }

      xml.getDossiersLegislatifsIds().forEach(dlid -> es.getDossiersLegislatifs().add(transform(dlid)));

      if(StringUtils.isNotEmpty(xml.getDemandeur())) {
        es.setDemandeur(xml.getDemandeur());
      }

      return es;
  }

  private String getCours(String provenance){
      if(StringUtils.isBlank(provenance))
        return "";
      else{
        switch (provenance.toUpperCase(Locale.ROOT)){
            case "CAPP":
              return "Cour d’appel - ";
            case "CASC":
              return "Cassation civil - ";
            case "CASR":
              return "Cassation criminelle - ";
            default:
              return "";
        }
      }
  }

  private String concatString(String texte1, String texte2){
      if(StringUtils.isEmpty(texte1) && StringUtils.isEmpty(texte2))
        return null;
      else if(StringUtils.isEmpty(texte1))
        return texte2;
      else if(StringUtils.isEmpty(texte2))
        return null;
      else
        return texte1.concat(texte2).replaceAll(COURS_A_RENSEIGNER, texte1);
  }

  private boolean isForJuriOrCetatOrJufi(String xmlOrigine) {
    return Fond.CETAT.name().equals(xmlOrigine)
        || Fond.JURI.name().equals(xmlOrigine)
        || Fond.JUFI.name().equals(xmlOrigine);
    }

  private TexteLien transform(TexteLienXml lienXml) {
      TexteLien lien = new TexteLien();
      lien.setCidTexte(lienXml.getCidTexte());
      lien.setDatePubliTexte(lienXml.getDatePubliTexte());
      lien.setDateSignaTexte(lienXml.getDateSignaTexte());
      lien.setId(lienXml.getId());
      lien.setNatureTexte(lienXml.getNatureTexte());
      lien.setNorTexte(lienXml.getNorTexte());
      lien.setNum(lienXml.getNum());
      lien.setNumTexte(lienXml.getNumTexte());
      lien.setSens(lienXml.getSens());
      lien.setTitle(lienXml.getTitle());
      lien.setTypeLien(lienXml.getTypeLien());
      return lien;
  }

  private DecisionAttaquee transform(TexteDecisionAttaqueeXml xml) {
      DecisionAttaquee es = new DecisionAttaquee();

      es.setDate(xml.getDate());
      es.setFormation(xml.getFormation());

      return es;
  }

  private SignataireKali transform(TexteSignataireKaliXml xml) {
      SignataireKali es = new SignataireKali();

      es.setAdhesion(xml.getAdhesion());
      es.setDenonciation(xml.getDenonciation());
      es.setFaitA(xml.getFaitA());
      es.setPatron(xml.getPatron());
      es.setSyndic(xml.getSyndic());
      es.setSignExt(xml.getSignExt());
      es.setExecution(xml.getExecution());

      return es;
  }

  private Conteneur transform(ArticleConteneurXml xml) {
      Conteneur es = new Conteneur();

      es.setCid(xml.getCid());
      es.setDatePubli(xml.getDatePubli());
      es.setEtat(xml.getEtat());
      es.setNature(xml.getNature());
      es.setNum(xml.getNum());
      es.setNumero(xml.getNumero());
      es.setTitre(xml.getTitre());

      return es;
  }

  /*
   * [ALM-1621] Augmenter le contraste pour les gris trop clair
   *
   */
  private String transformHtml(String html) {
    if(html == null) {
      return null;
    }
      return html.replaceAll("color='#808080'", "color='black'");

  }

  /*
   * [ALM-1147] TRansforme la liste des titrages en une seule chaine de string
   *
   */
  private List<Titrage> transformTitrageXml(List<String> titrages) {
      List<Titrage> titrage = new ArrayList<>();
      if(titrages == null) {
      return titrage;
      }

    for(String element:titrages){
        titrage.add(new Titrage(element));
      }
    return titrage;
  }

  private DossierLegislatif transform(String dlid) {
      DossierLegislatif es = new DossierLegislatif();
      es.setId(dlid);
      return es;
  }

  private String transformCnilNum(String xmlNum) {
    return StringUtils.isNotEmpty(xmlNum) ? xmlNum.replaceAll("\\s+", StringUtils.EMPTY) : xmlNum;
  }

}
