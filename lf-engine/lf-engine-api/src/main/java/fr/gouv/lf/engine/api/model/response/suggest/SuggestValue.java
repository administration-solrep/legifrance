package fr.gouv.lf.engine.api.model.response.suggest;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.gouv.lf.commons.core.enums.SuggestCategory;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;
import java.util.List;

/**
 * Element de suggestion
 *
 * @author gsimonet
 *
 */
@Schema(description = "Objet représentant une suggestion")
public class SuggestValue {

  /**
   * Identifiant technique
   */
  @Schema(description="Identifiant du texte/section/article",example="JORFTEXT000000320201")
  private String id;

  /**
   * Label d'affichage de la suggestion. <br/>
   * Titre ou n° article formatté ou mot clé
   */
  @Schema(description="Titre à afficher",example="Ordonnance du 18 juillet 1944 FORCES BRITANNIQUES : MARIAGE SUR LE TERRITOIRE FRANCAIS")
  private String label;

  /**
   * Origine pour construction URL
   */
  @Schema(description="Origine",example="JORF")
  private String origin;

  /**
   * Nature pour construction URL
   */
  @Schema(description="Nature de l'élément lié",example="ordonnance")
  private String nature;

  /**
   * Date de la version de la suggestion
   *
   */
  // TODO TNR SUR CET OBJET
  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de la version retournée par la suggestion")
  private Date dateVersion;



  @Schema(description="Section",example="LEGISCTA000006138259")
  private String section;



  @Schema(description="idTexte",example="LEGITEXT000006075116")
  private String idTexte;

  @Schema(description="Appellations",example="Loi Macron")
  private List<String> appellations;

  @JsonIgnore
  private float score;

  private SuggestCategory categorie;

// Accesseurs et mutateurs

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getLabel() {
      return label;
  }

  public void setLabel(String label) {
      this.label = label;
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

  public Date getDateVersion() {
      return dateVersion;
  }

  public void setDateVersion(Date dateVersion) {
      this.dateVersion = dateVersion;
  }

  public String getSection() {
    return section;
  }

  public void setSection(String section) {
    this.section = section;
  }

  public String getIdTexte() {
    return idTexte;
  }

  public void setIdTexte(String idTexte) {
    this.idTexte = idTexte;
  }

  public List<String> getAppellations() {
      return appellations;
  }

  public void setAppellations(List<String> appellations) {
      this.appellations = appellations;
  }

  public float getScore() {
    return score;
  }

  public void setScore(float score) {
    this.score = score;
  }

  public SuggestCategory getCategorie() {
    return categorie;
  }

  public void setCategorie(SuggestCategory categorie) {
    this.categorie = categorie;
  }
}
