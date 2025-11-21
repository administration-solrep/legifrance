package spec.search;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.api.model.response.search.SearchSection;
import fr.gouv.lf.engine.api.model.response.search.SearchTitle;

public class Extract {

  private SearchResponseDTO response;
  private SearchResult result;
  private SearchTitle firstResultTitle;
  private SearchSection section;
  private SearchExtract extract;

  public static List<Extract> fromSearchResponse(SearchResponseDTO response) {
      List<Extract> extracts = new ArrayList<>();
      for (SearchResult result : response.getResults()) {
        for (SearchSection section : result.getSections()) {
            for (SearchExtract extract : section.getExtracts()) {
              extracts.add(new Extract(response, result, section, extract));
            }
        }
      }
      return extracts;
  }

  private Extract(SearchResponseDTO response, SearchResult result, SearchSection section,
        SearchExtract extract) {
      this.response = response;
      this.result = result;
      this.firstResultTitle = result.getTitles().get(0);
      this.section = section;
      this.extract = extract;
  }

  public String getJoinedMatches() {
      return section.getExtracts().stream()
            .flatMap(searchExtract -> searchExtract.getValues().stream())
            .collect(Collectors.joining(" - "));
  }

  public SearchResponseDTO getResponse() {
      return response;
  }

  public String resultId() {
      return firstResultTitle.getId();
  }

  public String resultCid() {
      return firstResultTitle.getCid();
  }

  public String resultTitle() {
      return firstResultTitle.getTitle();
  }

  public String resultNature() {
      return result.getNature();
  }

  public String resultEtat() {
      return result.getEtat();
  }

  public String sectionId() {
      return section.getId();
  }

  public String sectionTitle() {
      return section.getTitle();
  }

  public String id() {
      return extract.getId();
  }

  public String title() {
      return extract.getTitle();
  }
}
