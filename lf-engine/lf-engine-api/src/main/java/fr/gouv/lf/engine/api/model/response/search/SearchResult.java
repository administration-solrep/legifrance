package fr.gouv.lf.engine.api.model.response.search;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;

/**
 * Objet de transport pour les résultats de recherche
 *
 * @author gsimonet
 *
 */
@Schema(description = "Objet représentant un résultat de recherche")
public class SearchResult {

  /**
   * Titres du document
   */
  private List<SearchTitle> titles = new ArrayList<>();

  /**
   * Contenu textuel
   */
  private String text;

  /**
   * Type de données indexées
   */
  private String type;

  /**
   * Nature du document
   */
  private String nature;

  /**
   * Origine du fond indexé
   */
  private String origin;

  /**
   * Etat de l'objet retourné
   */
  private String etat;

  /**
   * Date "utile" de l'objet retourné
   */
  // TODO TNR SUR CET OBJET
  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date utile")
  private Date date;

  @JsonDeserialize(as = LinkedHashSet.class)
  private Set<SearchSection> sections = new LinkedHashSet<>();

  private String num;

  private String jorfText;
  private String numParution;
  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de publication")
  private Date datePublication;

  private List<DossierLegislatif> dossiersLegislatifs = new ArrayList<>();
  private String nor;
  private List<String> motsCles = new ArrayList<>();
  private List<String> appellations = new ArrayList<>();
  private String idAttachment;
  private String sizeAttachment;
  private boolean moreArticle = false;

  private Map<String, SearchAdditionalResult> additionalResult = new HashMap<String, SearchAdditionalResult>();

  // ACCO
  private String raisonSociale;

  private String idcc;

  // KALI
  private String descriptionFusionHtml;


  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de signature")
  private Date dateSignature;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date diffusion")
  private Date dateDiffusion;
  private String reference;
  private List<String> themes = new ArrayList<>();
  private boolean conforme;
  // Fin ACCO

  // JURI et CETA
  private List<String> resumePrincipal = new ArrayList<>();
  private List<String> autreResume = new ArrayList<>();

  // Accesseurs / Mutateurs

  public List<SearchTitle> getTitles() {
      return titles;
  }

  public void setTitles(List<SearchTitle> titles) {
      this.titles = titles;
  }

  public String getText() {
      return text;
  }

  public void setText(String text) {
      this.text = text;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getOrigin() {
      return origin;
  }

  public void setOrigin(String origin) {
      this.origin = origin;
  }

  public Set<SearchSection> getSections() {
      return sections;
  }

  public void setSections(Set<SearchSection> sections) {
      this.sections = sections;
  }

  public String getEtat() {
      return etat;
  }

  public void setEtat(String etat) {
      this.etat = etat;
  }

  public Date getDate() {
      return date;
  }

  public void setDate(Date date) {
      this.date = date;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getJorfText() {
      return jorfText;
  }

  public void setJorfText(String jorfText) {
      this.jorfText = jorfText;
  }

  public String getNumParution() {
      return numParution;
  }

  public void setNumParution(String numParution) {
      this.numParution = numParution;
  }

  public Date getDatePublication() {
      return datePublication;
  }

  public void setDatePublication(Date datePublication) {
      this.datePublication = datePublication;
  }

  public List<DossierLegislatif> getDossiersLegislatifs() {
      return dossiersLegislatifs;
  }

  public void setDossiersLegislatifs(List<DossierLegislatif> dossiersLegislatifs) {
      this.dossiersLegislatifs = dossiersLegislatifs;
      sortDossiersLegislatifs();
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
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

  public String getIdAttachment() {
      return idAttachment;
  }

  public void setIdAttachment(String idAttachment) {
      this.idAttachment = idAttachment;
  }

  public String getSizeAttachment() {
      return sizeAttachment;
  }

  public void setSizeAttachment(String sizeAttachment) {
      this.sizeAttachment = sizeAttachment;
  }


  public Map<String, SearchAdditionalResult> getAdditionalResult() {
    return additionalResult;
  }

  public void setAdditionalResult(Map<String, SearchAdditionalResult> additionalResult) {
    this.additionalResult = additionalResult;
  }

// ACCO
  public String getRaisonSociale() {
      return raisonSociale;
  }

  public void setRaisonSociale(String raisonSociale) {
      this.raisonSociale = raisonSociale;
  }

  public String getIdcc() {
    return idcc;
  }

  public void setIdcc(String idcc) {
    this.idcc = idcc;
  }

  public Date getDateSignature() {
      return dateSignature;
  }

  public void setDateSignature(Date dateSignature) {
      this.dateSignature = dateSignature;
  }

  public Date getDateDiffusion() {
      return dateDiffusion;
  }

  public void setDateDiffusion(Date dateDiffusion) {
      this.dateDiffusion = dateDiffusion;
  }

  public String getReference() {
      return reference;
  }

  public void setReference(String reference) {
      this.reference = reference;
  }

  public boolean isConforme() {
      return conforme;
  }

  public void setConforme(boolean conforme) {
      this.conforme = conforme;
  }

  public List<String> getThemes() {
      return themes;
  }
  // Fin ACCO

  public boolean isMoreArticle() {
      return moreArticle;
  }

  public void setMoreArticle(boolean moreArticle) {
      this.moreArticle = moreArticle;
  }

  private void sortDossiersLegislatifs() {
      Collections.sort(dossiersLegislatifs);
  }

  public List<String> getResumePrincipal() {
      return resumePrincipal;
  }

  public void setResumePrincipal(List<String> resumePrincipal) {
      this.resumePrincipal = resumePrincipal;
  }

  public List<String> getAutreResume() {
      return autreResume;
  }

  public void setAutreResume(List<String> autreResume) {
      this.autreResume = autreResume;
  }

  //KALI
  public String getDescriptionFusionHtml() { return descriptionFusionHtml; }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) { this.descriptionFusionHtml = descriptionFusionHtml; }
}
