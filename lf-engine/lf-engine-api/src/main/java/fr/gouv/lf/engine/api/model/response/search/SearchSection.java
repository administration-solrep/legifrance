package fr.gouv.lf.engine.api.model.response.search;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SearchSection {
  /**
   * Identifiant technique
   */
  private String id;

  /**
   * Titre de la section
   */
  private String title;

  // TODO TNR SUR CET OBJET
  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.EXTENDED_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15T16:49:47.707+0000",description="Date de version")
  private Date dateVersion;

  private EtatJuridique legalStatus;

  private List<SearchExtract> extracts = new ArrayList<>();

  public SearchSection() {
      super();
  }

  public SearchSection(String id, String title, Date dateVersion) {
      super();
      this.id = id;
      this.title = title;
      this.dateVersion = dateVersion;
  }

  public SearchSection(String id, String title, Date dateVersion, EtatJuridique legalStatus) {
      super();
      this.id = id;
      this.title = title;
      this.dateVersion = dateVersion;
      this.legalStatus = legalStatus;
  }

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

  public List<SearchExtract> getExtracts() {
      return extracts;
  }

  public Date getDateVersion() {
      return dateVersion;
  }

  public void setDateVersion(Date dateVersion) {
      this.dateVersion = dateVersion;
  }

  public EtatJuridique getLegalStatus() {
    return legalStatus;
  }

  public void setLegalStatus(EtatJuridique legalStatus) {
    this.legalStatus = legalStatus;
  }

@Override
  public int hashCode() {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((id == null) ? 0 : id.hashCode());
      return result;
  }

  @Override
  public boolean equals(Object obj) {
      if (this == obj) {
        return true;
      }
      if (obj == null) {
        return false;
      }
      if (getClass() != obj.getClass()) {
        return false;
      }
      SearchSection other = (SearchSection) obj;
      if (id == null) {
        if (other.id != null) {
            return false;
        }
      } else if (!id.equals(other.id)) {
        return false;
      }
      return true;
  }

}
