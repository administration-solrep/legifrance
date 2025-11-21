package fr.gouv.lf.www.suggestion.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.gouv.lf.www.suggestion.dto.SuggestionDTO;
import fr.gouv.lf.www.suggestion.dto.SuggestionFactory;
import fr.gouv.lf.www.suggestion.repository.SuggestionRepository;

@Service
public class SuggestionServiceImpl implements SuggestionService {

  @Autowired
  private SuggestionRepository suggestRepo;

  @Override
  public List<SuggestionDTO> getSearchSuggestion(String inputValue, List<String> lstSelectedFond, boolean documentsDits) {

      return SuggestionFactory.convertMapSuggestionToDTO(suggestRepo.getSearchSuggestion(inputValue,
            SuggestionFactory.convertLstString(lstSelectedFond), documentsDits));
  }

  @Override
  public List<SuggestionDTO> getSiretSuggestion(String inputValue) {

      return SuggestionFactory
            .convertAccoMapSuggestionToDTO(suggestRepo.getSiretSuggestion(inputValue));
  }

  @Override
  public List<SuggestionDTO> getPdcSuggestion(String inputValue, String fond, String origin) {

      return SuggestionFactory
              .convertMapSuggestionToDTO(suggestRepo.getPdcSuggestion(inputValue, fond, origin));
  }
}
