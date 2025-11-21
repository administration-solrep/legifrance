package fr.gouv.lf.engine.api.model.response.consult;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.FlatArticle;
import fr.gouv.lf.commons.impl.model.article.LienCitation;
import fr.gouv.lf.commons.impl.model.chrono.LienModification;
import fr.gouv.lf.engine.api.util.TransformUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Schema(description = "Objet représentant un article lors d'une consultation")
public class ConsultArticle extends ConsultSubPart implements IFieldManager {
  private static final String DATES_TIMEZONE = "UTC";
  private static final String DAY_DATE_PATTERN = "yyyy-MM-dd";
  /**
   * Titre de l'élément
   */
  @Schema(example="52",description="Numéro de l'article")
  private String num;

  @Schema(example="/LEGISCTA000006107964/LEGIARTI000006791830",description="Chemin de l'article")
  private String path;

  @Schema(example="[\"Partie législative\", \"Livre Ier : Le contrat\"]",description="Titre des sections du chemin de l'article")
  private List<String> pathTitle;

  @Schema(description="Contenu HTML de l'article")
  private String content;

  @Schema(description="Nota")
  private String nota;

  @Schema(example="true",description="Indique si l'article contient des liens de citation."
    + " Utiliser l'API relatedLinksArticle pour récupérer la liste des liens.")
  private boolean comporteLiens = false;

  @Schema(example="true",description="Indique si l'article contient des liens du service-publique."
    + " Utiliser l'API servicePublicLinksArticle pour récupérer la liste des liens.")
  private boolean comporteLiensSP = false;

  @Schema(example="LOI n°2015-990 du 6 août 2015 - art. 53 (V)",description="Titre de l'élément modificateur de l'article")
  private String modificatorTitle;

  @Schema(example="JORFTEXT000030978561",description="Chronical ID de l'élément modificateur de l'article")
  private String modificatorCid;

  @JsonFormat(
    shape = JsonFormat.Shape.STRING,
    pattern = DAY_DATE_PATTERN,
    timezone = DATES_TIMEZONE)
  @Schema(example="2016-07-25",description="Date de modification par l'élément modificateur")
  private Date modificatorDate;

  @Schema(example="2.0",description="Version de l'article")
  private String articleVersion;

  @Schema(example="AUTONOME",description="Type")
  private String type;

  @Schema(description="Liste des liens de modification")
  private List<LienModification> lstLienModification = new ArrayList<>();

  @Schema(description="Liste des liens de citation. Toujours vide (voir propriété comporteLiens)")
  private List<LienCitation> lstLienCitation = new ArrayList<>();

  @Schema(description="Condition differée")
  private String conditionDiffere;

  @Schema(description="Historique")
  private String historique;

  @Schema(description="Surtitre")
  private String surtitre;

  private String renvoi;

  private String versionLabel;

  @Schema(description="Indique s'il y a plus qu'une version")
  private Boolean isMultipleVersions = false;

  @Schema(description="Informations complémentaires")
  private String infosComplementaires;

  @Schema(description="Texte HTML des informations complémentaires")
  private String infosComplementairesHtml;

  @Schema(description="Informations restructuration de branche")
  private String infosRestructurationBranche;

  @Schema(description="Texte HTML des informations restructuration de branche")
  private String infosRestructurationBrancheHtml;

  @Schema(description="Date de début de l'article")
  private Date dateDebut;

  @Schema(description="Date de fin de l'article")
  private Date dateFin;

  @Schema(description="Liste de nota section à afficher")
  private List<String> notaSectionsAafficher;

  /**
   * DO NOT USE ! Serialization purpose only.
   */
  public ConsultArticle() {
    // jackson
  }

  public String getNum() {
    return num;
  }

  public void setNum(String num) {
    this.num = num;
  }

  public String getPath() {
    return path;
  }

  public void setPath(String path) {
    this.path = path;
  }

  public List<String> getPathTitle() {
    return pathTitle;
  }

  public void setPathTitle(List<String> pathTitle) {
    this.pathTitle = pathTitle;
  }

  @SuppressWarnings("unchecked")
  public static ConsultArticle fromEs(Map<String, Object> esProperties) {
    ConsultArticle res = new ConsultArticle();

    res.setId((String) esProperties.get("id"));
    if (StringUtils.isNotBlank((String) esProperties.get("cid"))) {
      res.setCid((String) esProperties.get("cid"));
    } else {
      res.setCid(res.getId());
    }
    res.setNum((String) esProperties.get("num"));
    res.setPath((String) esProperties.get("path"));
    res.setPathTitle((List<String>) esProperties.get("pathTitle"));
    res.setEtat((String) esProperties.get("etat"));
    Integer esOrder = (Integer) esProperties.get("ordre");
    res.setIntOrdre(esOrder.longValue());
    String contenuHtml = StringUtils.replace((String) esProperties.get("contenuHtml"), "<br/><", "<br/><p> <").replace("<br/>>", "<br/><p> >");
    res.setContent(contenuHtml);
    res.setMultipleVersions(esProperties.get("isMultipleVersions") != null ? (Boolean) esProperties.get("isMultipleVersions") : false);
    res.setNota((String) esProperties.get("notaHtml"));
    res.setModificatorTitle((String) esProperties.get("lastModificatorTitle"));
    res.setModificatorCid((String) esProperties.get("lastModificatorCid"));
    res.setArticleVersion((String) esProperties.get("versionArticle"));
    res.setType((String) esProperties.get("type"));
    res.setConditionDiffere((String) esProperties.get("conditionDiffere"));
    res.setHistorique((String) esProperties.get("historique"));
    Object modificatorDate = esProperties.get("lastModificatorDate");
    if (modificatorDate != null) {
      res.setModificatorDate(LegifranceDateUtils.asDate((String) modificatorDate));
    }
    List<?> liensCitation = (List<?>) esProperties.get("lienCitations");
    if ((liensCitation != null) && (!liensCitation.isEmpty())) {
      res.setComporteLiens(true);

    }

    List<Map<String, Object>> liensModif = (List<Map<String, Object>>) esProperties
      .get("lienModifications");
    if (liensModif != null && !liensModif.isEmpty()) {
      for (Map<String, Object> lienModif : liensModif) {
        LienModification lien = LienModification.fromEs(lienModif);
        res.getLstLienModification().add(lien);
      }

    }

    res.setSurtitre((String) esProperties.get("surtitre"));
    res.setRenvoi((String) esProperties.get("renvoi"));

    Object infosComplementairesHtml = esProperties.get("infosComplementairesHtml");
    if (infosComplementairesHtml != null) {
      res.setInfosComplementairesHtml(StringUtils.replace((String) infosComplementairesHtml, "<br/><", "<br/><p> <").replace("<br/>>", "<br/><p> >"));
    }

    Object infosRestructurationBrancheHtml = esProperties.get("infosRestructurationBrancheHtml");
    if (infosRestructurationBrancheHtml != null) {
      res.setInfosRestructurationBrancheHtml(StringUtils.replace((String) infosRestructurationBrancheHtml, "<br/><", "<br/><p> <").replace("<br/>>", "<br/><p> >"));
    }

    String dateDebut = (String) esProperties.get("dateDebut");
    if (StringUtils.isNotBlank(dateDebut)) {
      res.setDateDebut(LegifranceDateUtils.asDate(dateDebut, LegifranceDateUtils.EXTENDED_FORMAT));
    }

    String dateFin = (String) esProperties.get("dateFin");
    if (StringUtils.isNotBlank(dateFin)) {
      res.setDateFin(LegifranceDateUtils.asDate(dateFin, LegifranceDateUtils.EXTENDED_FORMAT));
    }

    List<String> notaSectionAafficher = (List<String>) esProperties.get("notaSectionsAafficher");
    if(CollectionUtils.isNotEmpty(notaSectionAafficher)) {
      res.setNotaSectionsAafficher(notaSectionAafficher.stream()
        .map(s->StringUtils.replace(s, "<br/><", "<br/><p> <").replace("<br/>>", "<br/><p> >"))
        .collect(Collectors.toList()));
    }

    return res;
  }

  public static ConsultArticle fromFlatArticle(FlatArticle flatArticle) {
    ConsultArticle res = new ConsultArticle();

    res.setId(flatArticle.getId());
    if (StringUtils.isNotBlank(flatArticle.getCid())) {
      res.setCid(flatArticle.getCid());
    } else {
      res.setCid(res.getId());
    }
    res.setNum(flatArticle.getNum());
    res.setPath(flatArticle.getPath());
    res.setPathTitle(flatArticle.getPathTitle());
    res.setEtat(flatArticle.getEtat());
    res.setIntOrdre(flatArticle.getOrdre());
    String contenuHtml = StringUtils.replace(flatArticle.getContenuHtml(), "<br/><", "<br/><p> <").replace("<br/>>", "<br/><p> >");
    res.setContent(contenuHtml);
    res.setMultipleVersions(flatArticle.getIsMultipleVersions());
    res.setNota(flatArticle.getNotaHtml());
    res.setModificatorTitle(flatArticle.getLastModificatorTitle());
    res.setModificatorCid(flatArticle.getLastModificatorCid());
    res.setArticleVersion(flatArticle.getVersionArticle());
    res.setType(flatArticle.getType());
    res.setConditionDiffere(flatArticle.getConditionDiffere());
    res.setHistorique(flatArticle.getHistorique());
    res.setModificatorDate(flatArticle.getLastModificatorDate());

    List<LienCitation> liensCitation = flatArticle.getLienCitations();
    if (liensCitation != null && !liensCitation.isEmpty()) {
      res.setComporteLiens(true);
    }

    List<LienModification> liensModif = flatArticle.getLienModifications();
    if (liensModif != null && !liensModif.isEmpty()) {
      for (LienModification lienModif : liensModif) {
        LienModification lien = LienModification.fromLienModification(lienModif);
        res.getLstLienModification().add(lien);
      }
    }

    res.setSurtitre(flatArticle.getSurtitre());
    res.setRenvoi(flatArticle.getRenvoi());

    String infosComplementairesHtml = flatArticle.getInfosComplementairesHtml();
    if (infosComplementairesHtml != null) {
      res.setInfosComplementairesHtml(StringUtils.replace(infosComplementairesHtml, "<br/><", "<br/><p> <").replace("<br/>>", "<br/><p> >"));
    }

    String infosRestructurationBrancheHtml = flatArticle.getInfosRestructurationBrancheHtml();
    if (infosRestructurationBrancheHtml != null) {
      res.setInfosRestructurationBrancheHtml(StringUtils.replace(infosRestructurationBrancheHtml, "<br/><", "<br/><p> <").replace("<br/>>", "<br/><p> >"));
    }

    res.setDateDebut(flatArticle.getDateDebut());
    res.setDateFin(flatArticle.getDateFin());

    List<String> notaSectionAafficher = flatArticle.getNotaSectionsAafficher();
    if(CollectionUtils.isNotEmpty(notaSectionAafficher)) {
      res.setNotaSectionsAafficher(notaSectionAafficher.stream()
        .map(s->StringUtils.replace(s, "<br/><", "<br/><p> <").replace("<br/>>", "<br/><p> >"))
        .toList());
    }

    return res;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public boolean isComporteLiens() {
    return comporteLiens;
  }

  public void setComporteLiens(boolean comporteLiens) {
    this.comporteLiens = comporteLiens;
  }

  public boolean isComporteLiensSP() {
    return comporteLiensSP;
  }

  public void setComporteLiensSP(boolean comporteLiensSP) {
    this.comporteLiensSP = comporteLiensSP;
  }

  public String getNota() {
    return nota;
  }

  public void setNota(String nota) {
    this.nota = nota;
  }

  public String getModificatorTitle() {
    return modificatorTitle;
  }

  public void setModificatorTitle(String modificatorTitle) {
    this.modificatorTitle = modificatorTitle;
  }

  public String getModificatorCid() {
    return modificatorCid;
  }

  public void setModificatorCid(String modificatorCid) {
    this.modificatorCid = modificatorCid;
  }

  public Date getModificatorDate() {
    return modificatorDate;
  }

  public void setModificatorDate(Date modificatorDate) {
    this.modificatorDate = modificatorDate;
  }

  public String getArticleVersion() {
    return articleVersion;
  }

  public void setArticleVersion(String articleVersion) {
    this.articleVersion = articleVersion;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public List<LienModification> getLstLienModification() {
    return lstLienModification;
  }

  public String getConditionDiffere() {
    return conditionDiffere;
  }

  public void setConditionDiffere(String conditionDiffere) {
    this.conditionDiffere = conditionDiffere;
  }

  public List<LienCitation> getLstLienCitation() {
    return lstLienCitation;
  }

  public String getHistorique() {
    return historique;
  }

  public void setHistorique(String historique) {
    this.historique = historique;
  }

  public String getSurtitre() {
    return surtitre;
  }

  public void setSurtitre(String surtitre) {
    this.surtitre = surtitre;
  }

  @Override
  public void fieldSetter(String field, String value) {
    switch(field) {
      case "articles.contenuHtml" : this.content = value;
        break;
      case "texteHtml" : this.content = TransformUtil.oneFieldTreatment(this.content, value);
        break;
      case "notaHtml" : this.nota = TransformUtil.oneFieldTreatment(this.nota, value);
        break;
      case "articles.notaSectionsAafficher" : this.notaSectionsAafficher = TransformUtil.arrayFieldListTreatment(this.notaSectionsAafficher, value);
        break;
      case "articles.infosRestructurationBrancheHtml" : this.infosRestructurationBrancheHtml = TransformUtil.oneFieldTreatment(this.infosRestructurationBrancheHtml, value);
        break;
      default : break;
    }
  }

  public String getRenvoi() {
    return renvoi;
  }

  public void setRenvoi(String renvoi) {
    this.renvoi = renvoi;
  }

  public String getVersionLabel() {
    return versionLabel;
  }

  public void setVersionLabel(String versionLabel) {
    this.versionLabel = versionLabel;
  }

  public String getInfosComplementaires() {
    return infosComplementaires;
  }

  public void setInfosComplementaires(String infosComplementaires) {
    this.infosComplementaires = infosComplementaires;
  }

  public String getInfosComplementairesHtml() {
    return infosComplementairesHtml;
  }

  public void setInfosComplementairesHtml(String infosComplementairesHtml) {
    this.infosComplementairesHtml = infosComplementairesHtml;
  }

  public String getInfosRestructurationBranche() {
    return infosRestructurationBranche;
  }

  public void setInfosRestructurationBranche(String infosRestructurationBranche) {
    this.infosRestructurationBranche = infosRestructurationBranche;
  }

  public String getInfosRestructurationBrancheHtml() {
    return infosRestructurationBrancheHtml;
  }

  public void setInfosRestructurationBrancheHtml(String infosRestructurationBrancheHtml) {
    this.infosRestructurationBrancheHtml = infosRestructurationBrancheHtml;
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

  public List<String> getNotaSectionsAafficher() { return notaSectionsAafficher; }

  public void setNotaSectionsAafficher(List<String> notaSectionsAafficher) { this.notaSectionsAafficher = notaSectionsAafficher; }

  public Boolean isMultipleVersions() {
    return isMultipleVersions;
  }

  public void setMultipleVersions(Boolean isMultipleVersions) { this.isMultipleVersions = isMultipleVersions;}

}
