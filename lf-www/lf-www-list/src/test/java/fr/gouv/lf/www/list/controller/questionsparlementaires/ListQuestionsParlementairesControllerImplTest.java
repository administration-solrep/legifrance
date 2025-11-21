package fr.gouv.lf.www.list.controller.questionsparlementaires;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import java.text.ParseException;
import java.text.SimpleDateFormat;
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

import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.engine.api.model.response.list.QuestionsEcritesParlementairesListResponse;
import fr.gouv.lf.www.form.SearchQuestionsEcritesParlementairesForm;
import fr.gouv.lf.www.list.dto.ListFactory;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.menu.Menu;

/**
 * Classe de tests pour {@link ListQuestionsParlementairesControllerImpl}.
 *
 * @author Sopra-Steria.
 *
 */
public class ListQuestionsParlementairesControllerImplTest {

  @InjectMocks
  private ListQuestionsEcritesParlementairesControllerImpl controller;
  @Mock
  private ListService listService;
  @Mock
  private HttpSession session;
  @Mock
  private HttpServletRequest request;

  @Before
  public void setUp() throws ParseException {
    this.controller = new ListQuestionsEcritesParlementairesControllerImpl();
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.listService.listQuestionsEcritesParlementaires(any(), any())).thenReturn(buildResponseDTO());
    this.request = Mockito.mock(HttpServletRequest.class);
    Mockito.when(this.request.getSession(true)).thenReturn(this.session);
  }

  @Test
  public void testGetListOfResults() {
    final Model model = new ExtendedModelMap();
    String result = this.controller.getListOfResults(this.request, model);
    assertNotNull(result);
    assertEquals("listQuestionsEcritesParlementaires", result);
    assertNotNull(model);
    Map<String, Object> modelAsMap = model.asMap();
    assertFalse("Le model as map est vide", modelAsMap.isEmpty());
    assertEquals("Le nombre de resultats ne vaut pas 1.", 1, (int) Integer.parseInt(modelAsMap.get("nbResults").toString()));
    List<Object> listOfResults = Arrays.asList(modelAsMap.get("listOfResults"));
    assertFalse(listOfResults.isEmpty());
    assertEquals("questionsEcritesParlementaires", modelAsMap.get("id"));
    assertNotNull("Le formulaire de recherche est nul.", modelAsMap.get("tabForm"));
    assertNotNull("La requête associé au formulaire de recherche est nulle.", modelAsMap.get("query"));
    assertFalse("Plus de résultat(s) qu'attendu(s).", Boolean.parseBoolean(modelAsMap.get("tooManyResult").toString()));
  }

  @Test
  public void testGetMenu() {
    String menuChoice = this.controller.getMyMenu();
    assertTrue("Choix du menu vide ou nul.", StringUtils.isNotEmpty(menuChoice));
    assertEquals(Menu.QE.name(), menuChoice);
  }

  private ResultContainerDTO buildResponseDTO() throws ParseException {
    QuestionsEcritesParlementairesListResponse qepListResponse = new QuestionsEcritesParlementairesListResponse();
    qepListResponse.getResults().add(buildQep());
    qepListResponse.setTotalResultNumber(1);
    return ListFactory.constructQuestionsParlementairesResult(qepListResponse, new SearchQuestionsEcritesParlementairesForm(), new HashMap<>());
  }

  private EsQuestionsEcritesParlementaires buildQep() throws ParseException {
    EsQuestionsEcritesParlementaires esQep = new EsQuestionsEcritesParlementaires();
    esQep.setDateParution(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ").parse("2018-06-07T00:00:00.000+0000"));
    esQep.setEmetteur("SENAT");
    esQep.setNumeroParution("20180028");
    return esQep;
  }


}
