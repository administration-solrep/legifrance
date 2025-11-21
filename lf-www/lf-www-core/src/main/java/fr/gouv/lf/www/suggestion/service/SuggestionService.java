package fr.gouv.lf.www.suggestion.service;

import java.util.List;

import fr.gouv.lf.www.suggestion.dto.SuggestionDTO;

public interface SuggestionService {

  public List<SuggestionDTO> getSearchSuggestion(String inputValue, List<String> lstSelectedFond, boolean documentsDits);

  public List<SuggestionDTO> getSiretSuggestion(String inputValue);

  public List<SuggestionDTO> getPdcSuggestion(String inputValue, String fond, String origin);

}
