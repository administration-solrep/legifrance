package fr.gouv.lf.www.shared.legislature.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.www.shared.legislature.dto.LegislatureDTO;
import fr.gouv.lf.www.shared.legislature.dto.LegislatureFactory;
import fr.gouv.lf.www.shared.legislature.repository.LegislatureRepository;

@Service
public class LegislatureServiceImpl implements LegislatureService {

  @Autowired
  private LegislatureRepository repository;

  @Override
  public List<LegislatureDTO> listLegislatures() {
      return LegislatureFactory.from(repository.listLegislatures());
  }

}
