package fr.gouv.lf.engine.api.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet représentant les informations d'un index")
public class ElasticData {

  @Schema(description="Nom de l'index",example="data_next_juri")
  private String indexName;

  @Schema(description="Nombre de documents",example="992978")
  private long nbDoc;

  @Schema(description="Description de l'usage de l'index",example="[\"Consultation et recherche des fonds JURI, CETA et CONSTIT\"]")
  private String usage;

  @JsonFormat(
          shape = JsonFormat.Shape.STRING,
          pattern = LegifranceDateUtils.DEFAULT_FORMAT,
          timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(description="Date du dernier document indexé",example="2021-04-15")
  private Date lastIndex;

  public String getIndexName() {
      return indexName;
  }

  public void setIndexName(String indexName) {
      this.indexName = indexName;
  }

  public long getNbDoc() {
      return nbDoc;
  }

  public void setNbDoc(long nbDoc) {
      this.nbDoc = nbDoc;
  }

  public String getUsage() {
      return usage;
  }

  public void setUsage(String usage) {
      this.usage = usage;
  }

  public Date getLastIndex() {
      return lastIndex;
  }

  public void setLastIndex(Date lastIndex) {
      this.lastIndex = lastIndex;
  }

}
