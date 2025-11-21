package fr.gouv.lf.www.shared.legislature.service;

import java.util.List;

import fr.gouv.lf.www.shared.legislature.dto.LegislatureDTO;

public interface LegislatureService {

  List<LegislatureDTO> listLegislatures();

}
