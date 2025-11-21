package fr.gouv.lf.www.list.controller.bocc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import fr.gouv.lf.commons.impl.model.bocc.EsGlobalBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.www.form.bocc.SearchMainBoccForm;
import fr.gouv.lf.www.list.controller.bocc.impl.ListBoccControllerImpl;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.factory.bocc.ListBoccFactory;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.menu.Menu;

/**
 * Classe de tests pour {@link ListBoccControllerImpl}.
 *
 * @author Sopra-Steria.
 */
public class ListBoccControllerImplTest {

  @InjectMocks
  private ListBoccControllerImpl globalBocccontroller;
  @Mock
  private ListService listService;
  @Mock
  private HttpSession session;
  @Mock
  private HttpServletRequest request;

  @Before
  public void setUp() throws ParseException {
    this.globalBocccontroller = new ListBoccControllerImpl();
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.listService.listBocc(any(), any(), any())).thenReturn(buildResponseDTO());
    this.request = Mockito.mock(HttpServletRequest.class);
    Mockito.when(this.request.getSession(true)).thenReturn(this.session);
  }

  @Test
  public void testGetListOfResults() {
    final Model model = new ExtendedModelMap();
    String result = this.globalBocccontroller.getListOfResults(this.request, model);
    assertNotNull(result);
    assertEquals("listBocc", result);
    assertNotNull(model);
    Map<String, Object> modelAsMap = model.asMap();
    assertFalse("Le model as map est vide", modelAsMap.isEmpty());
    assertEquals("Le nombre de resultats ne vaut pas 10.", 10, (int) Integer.parseInt(modelAsMap.get("nbResults").toString()));
    List<Object> listOfResults = Arrays.asList(modelAsMap.get("listOfResults"));
    assertFalse(listOfResults.isEmpty());
    assertEquals("bocc", modelAsMap.get("id"));
    assertNotNull("Le formulaire de recherche est nul.", modelAsMap.get("tabForm"));
    assertNotNull("La requête associé au formulaire de recherche est nulle.", modelAsMap.get("query"));
    assertFalse("Plus de résultat(s) qu'attendu(s).", Boolean.parseBoolean(modelAsMap.get("tooManyResult").toString()));
  }

  @Test
  public void testGetMenu() {
    String menuChoice = this.globalBocccontroller.getMyMenu();
    assertTrue("Choix du menu vide ou nul.", StringUtils.isNotEmpty(menuChoice));
    assertEquals(Menu.BOCC.name(), menuChoice);
  }

  private ResultContainerDTO buildResponseDTO() throws ParseException {
    BoccGlobalListResponse esResponse = new BoccGlobalListResponse();
    List<EsParutionBocc> esParutionsBocc = new ArrayList<>();
    for(int i = 0; i <= 9; i++) {
      EsParutionBocc epb = new EsParutionBocc();
      EsGlobalBocc egb = new EsGlobalBocc();
      egb.setFileName("bocc_2020_000"+i+".pdf");
      egb.setDisplaySize("2 Mo");
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
      egb.setDateParution(sdf.parse("2020-03-03"));
      egb.setNumParution("20200303");
      epb.setGlobalBocc(egb);
      epb.setTexts(new ArrayList<>());
      esParutionsBocc.add(epb);
    }
    esResponse.getResults().addAll(esParutionsBocc);
    esResponse.setTotalResultNumber(esResponse.getResults().size());
    return ListBoccFactory.constructListBoccResults(esResponse, new SearchMainBoccForm(), new HashMap<>(), null);
  }
}
