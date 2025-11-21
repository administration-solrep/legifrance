package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.engine.api.model.response.Response;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "réponse de récupération des tables annuelles")
public class GetTableResponse extends Response {

  @Schema(description="Liste des tables trouvées")
  private List<FileMetadata> tables = new ArrayList<>();

  private long totalNbResult;

  public long getTotalNbResult() {
      return totalNbResult;
  }

  public void setTotalNbResult(long totalNbResult) {
      this.totalNbResult = totalNbResult;
  }

  public List<FileMetadata> getTables() {
      return tables;
  }

}
