package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.core.enums.ConteneurTypeTexte;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.impl.model.article.Conteneur;
import fr.gouv.lf.commons.impl.model.article.FlatArticle;
import fr.gouv.lf.commons.impl.model.article.LienCitation;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;
import fr.gouv.lf.commons.impl.model.texte.FlatTexteVersion;
import fr.gouv.lf.commons.impl.model.texte.SignataireKali;
import fr.gouv.lf.engine.api.util.TransformUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Objet de transport pour les textes consultés
 */
@SuppressWarnings("unchecked")
@Schema(description = "Réponse à une requête de consultation d'un texte d'une convention collective")
public class ConsultKaliTextResponse extends ConsultTextResponse {

  @Schema(description="Signataire")
  private SignataireKali signataires;

  @Schema(description="Numéro Bulletin Officiel")
  private String numeroBo;

  @Schema(description="Origine de la publication")
  private String originePubli;

  @Schema(description="Liste des codes de nomenclature")
  private List<String> codesNomenclature = new ArrayList<>();

  @Schema(description="Liste des mots clés", example="[\"LIEN FAMILIAL\",\"CENTRES SOCIAUX\"]")
  private List<String> motsCles = new ArrayList<>();

  @Schema(description="Type de texte", example="TEXTE_BASE")
  private String typeTexte;

  @Schema(description="Condition différée")
  private String conditionDiffere;

  @Schema(description="Liste des conteneurs du texte")
  private List<Conteneur> conteneurs = new ArrayList<>();

  @Schema(description="Texte HTML des informations restructuration de branche")
  private String infosRestructurationBrancheHtml;

  @Schema(description="Texte HTML des informations complémentaires")
  private String infosComplementairesHtml;

  @Schema(description="Description fusion")
  private String descriptionFusionHtml;

  private String libelleExtension;
  private String libelleElargissement;

  @Schema(description="Numero renvoi")
  private String renvoi;

  @Schema(description="Visas")
  private String visas;

  @Schema(description="Texte HTML des visas")
  private String visasHtml;

  public String getVersionLabel() {
    return versionLabel;
  }

  public void setVersionLabel(String versionLabel) {
    this.versionLabel = versionLabel;
  }

  private String versionLabel;

  public ConsultKaliTextResponse() {

  }

  public ConsultKaliTextResponse(long timeInMillisec, FlatTexteVersion esText, FlatTexte text) {

    EtatJuridique etat = EtatJuridique.getEnumFromString(text.getEtat());
    jurisState = etat.toString();
    signataires = text.getSignataireKali();
    setId(text.getId());
    setCid(text.getCid());
    setIdConteneur(text.getIdConteneur());
    setAlias(text.getIdEliAlias());
    setOriginePubli(text.getOriginePubli());
    setNumParution(text.getNumParution());
    setNumeroBo(text.getNumeroBo());
    setNor(text.getNor());
    setTitle(text.getTitreLong());
    setEli(text.getIdEli());
    codesNomenclature.addAll(text.getCodesNomenclatures());
    setNor(text.getNor());
    setDateParution(text.getDatePubli());
    setModifDate(text.getDateDerniereModif());
    setTypeTexte(text.getTypeTexte());
    getConteneurs().addAll(text.getConteneurs());

    if (ConteneurTypeTexte.TEXTE_BASE.toString().equals(getTypeTexte())) {
      getMotsCles().addAll(text.getMotsCles());
    }
    setNota(text.getNotaHtml());
    setConditionDiffere(text.getConditionDiffere());

    List<FlatArticle> esArticles = new ArrayList<>();
    esArticles.addAll(text.getArticles());
    esArticles.addAll(text.getArticlesConsultation());
    Set<ConsultSubPart> subparts = retrieveSubPartsFrom(esArticles);

    this.setSubParts(subparts);

    setExecutionTime(timeInMillisec);

    if(StringUtils.isNotEmpty(text.getLibelleExtension())){
      setLibelleExtension(text.getLibelleExtension());
    }
    if(StringUtils.isNotEmpty(text.getLibelleElargissement())){
      setLibelleElargissement(text.getLibelleElargissement());
    }

    //[ALM-819][Mantis-13004] : affichage des renvoi, visas, visasHtml des KALITEXT
    setRenvoi(text.getRenvoi());
    setVisas(text.getVisas());
    setVisasHtml(text.getVisasHtml());

    setInfosRestructurationBrancheHtml(text.getInfosRestructurationBrancheHtml());
    setInfosComplementairesHtml(text.getInfosComplementairesHtml());
  }

  private List<LienCitation> buildLiensCitationFromArticle(FlatArticle article) {
    List<LienCitation> lstLiensCitations = new ArrayList<>();

    List<LienCitation> liensCitation = article.getLienCitations();
    if (liensCitation != null && !liensCitation.isEmpty()) {
      for (LienCitation lienCite : liensCitation) {
        LienCitation lien = new LienCitation();
        lien.setArticleId(lienCite.getArticleId());
        lien.setArticleNum(lienCite.getArticleNum());
        lien.setDatePubli(lienCite.getDatePubli());
        lien.setDateDebut(lienCite.getDateDebut());
        lien.setLinkOrientation(lienCite.getLinkOrientation());
        lien.setLinkType(lienCite.getLinkType());
        lien.setNatureText(lienCite.getNatureText());
        lien.setNumTexte(lienCite.getNumTexte());
        lien.setTextCid(lienCite.getTextCid());
        lien.setParentCid(lienCite.getParentCid());
        lien.setTextTitle(lienCite.getTextTitle());
        lstLiensCitations.add(lien);
      }
    }

    return lstLiensCitations;
  }

  /**
   * WARNING : this method modifies <code>subparts</code> parameter
   */
  @Override
  protected void updateSubPartsWith(Set<ConsultSubPart> subparts, FlatArticle article) {
    EsSections esSections = getEsSectionsFrom(article, true);
    if (esSections.isEmpty()) {
      // On traite un article qui se trouve à la racine du document
      ConsultArticle articleEs = ConsultArticle.fromFlatArticle(article);
      articleEs.getLstLienCitation().addAll(buildLiensCitationFromArticle(article));

      subparts.add(articleEs);
    } else {
      // On traite un article qui se trouve dans une arborescence
      Iterator<EsSection> iteratorSections = esSections.iterator();

      final EsSection sectionParent = iteratorSections.next();
      // Si la section est déjà présente on la prend comme référence sinon on l'initialise
      ConsultSection parentSection = findSectionIn(sectionParent.getId(), subparts)
        .orElse(createSectionKali(sectionParent.getId(), sectionParent.getTitle(),
          sectionParent.getOrder(), sectionParent.getCid(), sectionParent.getState(),sectionParent.getCommentaire(), sectionParent.getRenvoi(), sectionParent.getRenvoiNum(),
          sectionParent.getDateDebut(), sectionParent.getDateFin(), sectionParent.getNotaHtml(), sectionParent.getNotaSectionsAafficher()));
      subparts.add(parentSection);

      // Pour chaque élément de la liste d'identifiant et de titres de section qu'on a
      EsSection tmpSection;
      ConsultSection childSection;
      while (iteratorSections.hasNext()) {
        tmpSection = iteratorSections.next();
        childSection = findSectionIn(tmpSection.getId(), parentSection.getSections())
          .orElse(createSectionKali(tmpSection.getId(), tmpSection.getTitle(),
            tmpSection.getOrder(), tmpSection.getCid(), tmpSection.getState(), tmpSection.getCommentaire(), tmpSection.getRenvoi(), tmpSection.getRenvoiNum(),
            tmpSection.getDateDebut(), tmpSection.getDateFin(), tmpSection.getNotaHtml(), tmpSection.getNotaSectionsAafficher()));
        parentSection.getSections().add(childSection);
        parentSection = childSection;
      }

      ConsultArticle articleFromEs = ConsultArticle.fromFlatArticle(article);
      articleFromEs.getLstLienCitation().addAll(buildLiensCitationFromArticle(article));

      // On finit par rajouter l'article à la dernière section trouvée/crée
      parentSection.getArticles().add(articleFromEs);

    }

  }

  public SignataireKali getSignataires() {
    return signataires;
  }

  public void setSignataires(SignataireKali signataires) {
    this.signataires = signataires;
  }

  public String getNumeroBo() {
    return numeroBo;
  }

  public void setNumeroBo(String numeroBo) {
    this.numeroBo = numeroBo;
  }

  public String getOriginePubli() {
    return originePubli;
  }

  public void setOriginePubli(String originePubli) {
    this.originePubli = originePubli;
  }

  public List<String> getCodesNomenclature() {
    return codesNomenclature;
  }

  public String getTypeTexte() {
    return typeTexte;
  }

  public void setTypeTexte(String typeTexte) {
    this.typeTexte = typeTexte;
  }

  public List<String> getMotsCles() {
    return motsCles;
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

  @Override
  public void fieldSetter(String field, String value) {

    switch(field) {
      case "titreLong.searchwithstopwords" : this.setTitle(value);
        break;
      case "nor.search" : this.setNor(value);
        break;
      case "signataireKali.faitA.searchwithstopwords" :
      case "signataireKali.patron.searchwithstopwords" :
      case "signataireKali.syndic.searchwithstopwords" :
      case "signataireKali.adhesion.searchwithstopwords" :
      case "signataireKali.denonciation.searchwithstopwords" :
      case "signataireKali.signExt.searchwithstopwords" :
      case "signataireKali.execution.searchwithstopwords" : TransformUtil.signaitairesKaliTreatment(field,value,this.getSignataires());
        break;
      case "notaHtml.search" : this.setNota(value);
        break;
      case "numeroBo.search" : this.setNumeroBo(value);
        break;
      case "conditionDiffere.searchwithstopwords" : this.setConditionDiffere(value);
        break;
      case "codesNomenclatures" : this.codesNomenclature = TransformUtil.arrayFieldTreatment(this.codesNomenclature,value);
        break;
      case "motsCles.searchwithstopwords" : this.setMotsCles(TransformUtil.arrayFieldTreatment(this.getMotsCles(),value));
        break;
      case "infosRestructurationBrancheHtml.search" : this.setInfosRestructurationBrancheHtml(value);
        break;
      case "infosComplementairesHtml.search" : this.setInfosComplementairesHtml(value);
        break;
      case "descriptionFusionHtml.search" : this.setDescriptionFusionHtml(value);
        break;
      default : break;
    }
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

  public String getInfosRestructurationBrancheHtml() { return infosRestructurationBrancheHtml; }

  public void setInfosRestructurationBrancheHtml(String infosRestructurationBrancheHtml) { this.infosRestructurationBrancheHtml = infosRestructurationBrancheHtml; }

  public String getInfosComplementairesHtml() { return infosComplementairesHtml; }

  public void setInfosComplementairesHtml(String infosComplementairesHtml) { this.infosComplementairesHtml = infosComplementairesHtml; }

  public String getDescriptionFusionHtml() {
    return descriptionFusionHtml;
  }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) {
    this.descriptionFusionHtml = descriptionFusionHtml;
  }

}
