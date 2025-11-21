package fr.gouv.lf.engine.api.model.response.search;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Objet représentant l'extrait pertinent de la recherche.
 *
 * @author gsimonet
 *
 */
public class SearchExtract {

  /**
   * Identifiant de l'élément
   */
  private String id;

  /**
   * Titre de l'élément
   */
  private String title;

  /**
   * Identifiant de l'élément parent
   */
  @JsonIgnore
  private String parentCid;

  /**
   * Titre de l'élément parent
   */
  @JsonIgnore
  private String parentTitle;

  @JsonIgnore
  private String fullParentsTitles;

  private EtatJuridique legalStatus;

  // Plan sur la comete
  // TODO TNR SUR CET OBJET
  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de la version (date de début ou date de fin)")
  private Date dateVersion;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de début")
  private Date dateDebut;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de fin")
  private Date dateFin;

  private String searchFieldName;

  private String num;

  /**
   * Valeurs pertinentes
   */
  @JsonDeserialize(as = LinkedHashSet.class)
  private Set<String> values = new LinkedHashSet<>();

  /**
   * Type de l'extrait
   */
  private String type;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public String getParentCid() {
      return parentCid;
  }

  public void setParentCid(String parentCid) {
      this.parentCid = parentCid;
  }

  public String getParentTitle() {
      return parentTitle;
  }

  public void setParentTitle(String parentTitle) {
      this.parentTitle = parentTitle;
  }

  public Set<String> getValues() {
      return values;
  }

  public void setValues(Set<String> values) {
      this.values = values;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public EtatJuridique getLegalStatus() {
      return legalStatus;
  }

  public void setLegalStatus(EtatJuridique jurisState) {
      this.legalStatus = jurisState;
  }

  public Date getDateVersion() {
      return dateVersion;
  }

  public void setDateVersion(Date dateVersion) {
      this.dateVersion = dateVersion;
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

  public String getSearchFieldName() {
      return searchFieldName;
  }

  public void setSearchFieldName(String searchFieldName) {
      this.searchFieldName = searchFieldName;
  }

  public String getFullParentsTitles() {
      return fullParentsTitles;
  }

  public void setFullParentsTitles(String fullParentsTitles) {
      this.fullParentsTitles = fullParentsTitles;
  }

public String getNum() {
  return num;
}

public void setNum(String num) {
  this.num = num;
}

}
