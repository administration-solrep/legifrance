package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.commons.impl.model.conteneur.FullConteneur;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Élément de réponse à une recheche de JO")
public class GetJorfContResponseItem {

  @Schema(description="Conteneur du JO")
  private FullConteneur joCont;

  @Schema(description="Métadonnées du JOEA s'il en existe un")
  private FileMetadata joEA;

  @Schema(description="Métadonnées du JOINAP s'il en existe un")
  private FileMetadata joInap;

  @Schema(description="Liste des métadonnées des JO patrimoniaux")
  private List<FileMetadata> josPat = new ArrayList<>();

  public FullConteneur getJoCont() {
      return joCont;
  }

  public void setJoCont(FullConteneur joCont) {
      this.joCont = joCont;
  }

  public FileMetadata getJoEA() {
      return joEA;
  }

  public void setJoEA(FileMetadata joEA) {
      this.joEA = joEA;
  }

  public FileMetadata getJoInap() {
      return joInap;
  }

  public void setJoInap(FileMetadata joInap) {
      this.joInap = joInap;
  }

  public List<FileMetadata> getJosPat() {
      return josPat;
  }

}
