package fr.gouv.lf.www.list.controller.debatsparlementaires;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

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

import fr.gouv.lf.www.list.service.ListService;

/**
 * Classe de tests pour {@link ListDebatsParlementairesControllerImpl}.
 *
 * @author Sopra-Steria.
 *
 */
public class ListDebatsParlementairesControllerImplTest extends AbstractDebatParlementaireControllerTest {

  @InjectMocks
  private ListDebatsParlementairesControllerImpl controller;
  @Mock
  private ListService listService;
  @Mock
  private HttpSession session;
  @Mock
  private HttpServletRequest request;

  @Before
  public void setUp() {
    this.controller = new ListDebatsParlementairesControllerImpl();
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.listService.listDebatsParlementaires(any(), any())).thenReturn(buildResponseDTO());
    this.request = Mockito.mock(HttpServletRequest.class);
    Mockito.when(this.request.getSession(true)).thenReturn(this.session);
  }

  @Test
  public void testGetListOfResults() {
    final Model model = new ExtendedModelMap();
    String result = this.controller.getListOfResults(this.request, model);
    assertNotNull(result);
    assertEquals("listDebatsParlementaires", result);
    assertNotNull(model);
    Map<String, Object> modelAsMap = model.asMap();
    assertFalse("Le model as map est vide", modelAsMap.isEmpty());
    assertEquals("Le nombre de resultats ne vaut pas 1.", 1, (int) Integer.parseInt(modelAsMap.get("nbResults").toString()));
    List<Object> listOfResults = Arrays.asList(modelAsMap.get("listOfResults"));
    assertFalse(listOfResults.isEmpty());
    assertEquals("debatsParlementaires", modelAsMap.get("id"));
    assertNotNull("Le formulaire de recherche est nul.", modelAsMap.get("tabForm"));
    assertNotNull("La requête associé au formulaire de recherche est nulle.", modelAsMap.get("query"));
    assertFalse("Plus de résultat(s) qu'attendu(s).", Boolean.parseBoolean(modelAsMap.get("tooManyResult").toString()));
  }

}
