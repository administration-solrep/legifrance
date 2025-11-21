package spec.search;

import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchSection;

import java.util.List;

public class DocumentSection {

  public String id;
  public String title;
  public DocumentResultat parent;
  public List<SearchExtract> extracts;

  public DocumentSection(SearchSection section) {
    id = section.getId();
    title = section.getTitle();
    extracts = section.getExtracts();
  }

}
