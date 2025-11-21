package fr.gouv.lf.www.list.controller.bocc;

import fr.gouv.lf.commons.core.enums.TypeDepartmentBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsGlobalBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsTextBocc;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccTextsListResponse;
import fr.gouv.lf.www.form.bocc.SearchBoccTextsForm;
import fr.gouv.lf.www.form.bocc.SearchMainBoccForm;
import fr.gouv.lf.www.list.controller.bocc.impl.ListBoccTextsControllerImpl;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.factory.bocc.ListBoccFactory;
import fr.gouv.lf.www.list.service.ListService;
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Classe de tests pour {@link ListBoccTextsControllerImpl}.
 *
 * @author Sopra-Steria.
 */
public class ListBoccTextsControllerImplTest {

  @InjectMocks
  private ListBoccTextsControllerImpl boccTextscontroller;
  @Mock
  private ListService listService;
  @Mock
  private HttpSession session;
  @Mock
  private HttpServletRequest request;

  @Before
  public void setUp() throws ParseException {
    this.boccTextscontroller = new ListBoccTextsControllerImpl();
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.listService.listBocc(any(), any(), any())).thenReturn(buildResponseGlobalDTO());
    Mockito.when(this.listService.listBoccTexts(any(), any(), any())).thenReturn(buildResponseTextsDTO());
    this.request = Mockito.mock(HttpServletRequest.class);
    Mockito.when(this.request.getSession(true)).thenReturn(this.session);
  }

  @Test
  public void testGetListOfResults() {
    final Model model = new ExtendedModelMap();
    String result = this.boccTextscontroller.getTextsOfBocc("CCO20120005", request, model, null);
    assertNotNull(result);
    assertEquals("listTextsBocc", result);
    assertNotNull(model);
    Map<String, Object> modelAsMap = model.asMap();
    assertFalse("Le model as map est vide", modelAsMap.isEmpty());
    assertEquals("Le nombre de resultats ne vaut pas 10.", 10, (int) Integer.parseInt(modelAsMap.get("nbResults").toString()));
    List<Object> listOfResults = Arrays.asList(modelAsMap.get("listOfResults"));
    assertFalse(listOfResults.isEmpty());
    assertEquals("boccTexts", modelAsMap.get("id"));
    assertNotNull("Le formulaire de recherche est nul.", modelAsMap.get("tabForm"));
    assertFalse("Plus de résultat(s) qu'attendu(s).", Boolean.parseBoolean(modelAsMap.get("tooManyResult").toString()));
  }

  private ResultContainerDTO buildResponseGlobalDTO() throws ParseException {
    BoccGlobalListResponse esResponse = new BoccGlobalListResponse();
    List<EsParutionBocc> esParutionsBocc = new ArrayList<>();
    EsParutionBocc epb = new EsParutionBocc();
    EsGlobalBocc egb = new EsGlobalBocc();
    egb.setFileName("bocc_2020_0001.pdf");
    egb.setDisplaySize("2 Mo");
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    egb.setDateParution(sdf.parse("2020-03-03"));
    egb.setNumParution("20200303");
    epb.setGlobalBocc(egb);
    epb.setIdTechInjection("CCO20120005");
    epb.setId("CCO20120005.xml");
    epb.setTexts(new ArrayList<>());
    esParutionsBocc.add(epb);
    esResponse.getResults().addAll(esParutionsBocc);
    esResponse.setTotalResultNumber(esResponse.getResults().size());
    return ListBoccFactory.constructListBoccResults(esResponse, new SearchMainBoccForm(), new HashMap<>(), null);
  }

  private ResultContainerDTO buildResponseTextsDTO() throws ParseException {
    BoccTextsListResponse transformedEsResponse = new BoccTextsListResponse();
    List<EsTextBocc> esTExtsBocc = new ArrayList<>();
    for (int i = 0; i <= 9; i++) {
      EsTextBocc etb = new EsTextBocc();
      etb.setDepartment(TypeDepartmentBocc.TRA.getLabel());
      etb.setIdccs(List.of("2332"));
      etb.setFileName("bocc_2020_000" + i + ".pdf");
      etb.setIdMainBocc("CCO20120005");
      etb.setTitle("Accord du 9 novembre 2011 relatif à la répartition des thèmes de négociations");
      esTExtsBocc.add(etb);
    }
    transformedEsResponse.getTexts().addAll(esTExtsBocc);
    transformedEsResponse.setTotalResultNumber(esTExtsBocc.size());
    return ListBoccFactory.constructListTextsBoccResults(transformedEsResponse, new SearchBoccTextsForm(),
        new HashMap<>(), null);
  }
}
