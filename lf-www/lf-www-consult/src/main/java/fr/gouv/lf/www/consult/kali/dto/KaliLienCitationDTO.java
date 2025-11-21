package fr.gouv.lf.www.consult.kali.dto;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.impl.model.chrono.dto.LiensRelatifsDTO;
import fr.gouv.lf.www.shared.dto.URLBuilder;

public class KaliLienCitationDTO extends LiensRelatifsDTO {

  @Override
  public String constructLink() {

      if (this.getCidText().startsWith("KALI")) {
        return URLBuilder.buildURLKaliElemByID(this.getCidText());
      } else if (StringUtils.isBlank(this.getCidText())
            && StringUtils.isBlank(this.getId())) {
        return StringUtils.EMPTY;
      }
      return super.constructLink();

  }

}
