package fr.gouv.lf.www.shared.legislature.dto;

import static fr.gouv.lf.commons.core.util.LegifranceDateUtils.nullIfNullValue;

import java.util.Comparator;
import java.util.List;

import com.google.common.collect.ImmutableList;

import fr.gouv.lf.commons.impl.model.dl.Legislature;
import fr.gouv.lf.engine.api.model.response.list.LegislaturesListResponse;

public class LegislatureFactory {

  private LegislatureFactory() {
      // nothing to do
  }

  public static List<LegislatureDTO> from(LegislaturesListResponse response) {
      if (response == null || response.getLegislatures() == null) {
        return ImmutableList.of();
      }
      return response.getLegislatures().stream()
            .map(LegislatureFactory::from)
            .sorted(Comparator.reverseOrder())
            .collect(ImmutableList.toImmutableList());
  }

  public static LegislatureDTO from(Legislature legislature) {
      LegislatureDTO legislatureDTO = new LegislatureDTO();
      legislatureDTO.setId(legislature.getId());
      legislatureDTO.setLibelle(legislature.getLibelle());
      legislatureDTO.setDateDebut(nullIfNullValue(legislature.getDateDebut()));
      legislatureDTO.setDateFin(nullIfNullValue(legislature.getDateFin()));
      return legislatureDTO;
  }

}
