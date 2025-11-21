package fr.gouv.lf.www.consult.legi.dto;

import java.util.List;

import fr.gouv.lf.commons.impl.model.chrono.dto.LiensRelatifsDTO;

public class LiensRelatifsArticleDTO {

  private List<LiensRelatifsDTO> citePar;
  private List<LiensRelatifsDTO> cite;

  public List<LiensRelatifsDTO> getCitePar() {
      return citePar;
  }
  public void setCitePar(List<LiensRelatifsDTO> citePar) {
      this.citePar = citePar;
  }
  public List<LiensRelatifsDTO> getCite() {
      return cite;
  }
  public void setCite(List<LiensRelatifsDTO> cite) {
      this.cite = cite;
  }



}
