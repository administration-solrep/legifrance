package fr.gouv.lf.commons.impl.model.conteneur;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Objet représentant la structure d'un conteneur")
public class StructureTxt {

  @Schema(description="Liste des sections de premier niveau dans le conteneur")
  private List<Tms> tms = new ArrayList<>();

  @Schema(description="Liste des liens vers les textes de premier niveau dans le conteneur")
  private List<LienTxt> liens = new ArrayList<>();

  public List<Tms> getTms() {
      return tms;
  }

  public List<LienTxt> getLiens() {
      return liens;
  }

  public void setTms(List<Tms> tms) {
      this.tms = tms;
  }

  public void setLiens(List<LienTxt> liens) {
      this.liens = liens;
  }

}
