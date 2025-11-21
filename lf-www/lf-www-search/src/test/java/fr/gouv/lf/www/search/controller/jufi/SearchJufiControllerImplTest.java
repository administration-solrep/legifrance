package fr.gouv.lf.www.search.controller.jufi;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.dto.SearchFactory;
import fr.gouv.lf.www.search.service.SearchService;

/**
 * Classe de tests pour {@link SearchJufiControllerImpl}.
 *
 * @author Sopra-Steria.
 */
public class SearchJufiControllerImplTest {

  @InjectMocks
  private SearchJufiControllerImpl jufiController;
  @Mock
  private SearchService searchService;
  @Mock
  private HttpSession session;
  @Mock
  private HttpServletRequest request;

  @Before
  public void setUp() {
    this.jufiController = new SearchJufiControllerImpl();
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.searchService.searchJufi(any(), any())).thenReturn(buildResponseDTO());
    this.request = Mockito.mock(HttpServletRequest.class);
    Mockito.when(this.request.getSession(true)).thenReturn(this.session);
  }

  @Test
  public void testGetJufiResults() {
    final Model model = new ExtendedModelMap();
    String result = this.jufiController.getJufiResults(this.request, model);
    assertNotNull(result);
    assertEquals("result", result);
    assertNotNull(model);
    Map<String, Object> modelAsMap = model.asMap();
    assertFalse("Le model as map est vide", modelAsMap.isEmpty());
    assertEquals("Le nombre de resultats ne vaut pas 10.", 10, (int) Integer.parseInt(modelAsMap.get("nbJufiResults").toString()));
  }

  private ResultContainerDTO buildResponseDTO() {
    SearchResponseDTO srDTO = new SearchResponseDTO();
    List<SearchResult> results = new ArrayList<>();
    for(int i = 0; i < 10; i++) {
      SearchResult sr = new SearchResult();
      sr.setNum("233"+i);
      results.add(sr);
    }
    srDTO.setResults(results);
    srDTO.setTotalResultNumber(results.size());
    return  SearchFactory.buildResponseForView(srDTO, null, null, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));
  }
}
