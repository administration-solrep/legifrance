package fr.gouv.lf.www.consult.jorf.service;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.impl.model.conteneur.FullConteneur;
import fr.gouv.lf.engine.api.model.request.consult.JorfConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJorfResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponseItem;
import fr.gouv.lf.engine.api.model.response.consult.GetJosResponse;
import fr.gouv.lf.www.consult.eli.AbstractEliTest;
import fr.gouv.lf.www.consult.jorf.dto.ContainerListDTO;
import fr.gouv.lf.www.consult.jorf.dto.JorfFactory;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.repository.JorfConsultRepository;

/**
 * Classe de tests pour {@link JorfConsultServiceImpl}.
 *
 * @author Sopra-Steria.
 *
 */
public class JorfConsultServiceImplTest extends AbstractEliTest {

  private static final String ID_JO = "JORFTEXT000036600146";

  @Mock
  private JorfFactory jorfFactory;
  @Mock
  private JorfConsultRepository consultRepo;
  @InjectMocks
  private JorfConsultServiceImpl service;

  private List<String> sampleOfYears  = Arrays.asList("2014","2015");

  @Before
  public void before() {
    this.service = new JorfConsultServiceImpl();
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.jorfFactory.buildTextDTO(any(), any())).thenReturn(buildGenericJorfTextDTO());
    Mockito.when(this.jorfFactory.mapJosResponse(any(), any())).thenReturn(buildContainerListDTO());
    Mockito.when(this.consultRepo.displayJorfText(any())).thenReturn(buildConsultJorfResponse());
    Mockito.when(this.consultRepo.getYearsWithoutTable()).thenReturn(this.sampleOfYears);
    Mockito.when(this.consultRepo.getDatesWithoutJo()).thenReturn("2019");
    Mockito.when(this.consultRepo.displayJorfCont(any())).thenReturn(buildGetJosResponse());
  }

  @Test
  public void testDisplayJorfText() {
    JorfTextDTO dto = this.service.displayJorfText("eli/decret/2018/2/13/JUSC1732516D/jo/texte");
    assertNotNull("Le DTO généré est nul.", dto);
  }

  @Test
  public void testDisplayJorfCont() {
    ContainerListDTO dto = this.service.displayJorfCont(ID_JO, 1, 100);
    assertNotNull("Le DTO généré est nul.", dto);
  }

  @Test
  public void testDisplayJorfCont_WIthYearMonthAndDay() {
      Optional<String> year = Optional.of("2019");
      Optional<String> month = Optional.of("01");
      Optional<String> day = Optional.of("01");
      Optional<String> number = Optional.of("01");

    ContainerListDTO dto = this.service.displayJorfCont(year, month, day, number, 1, 100);
    assertNotNull("Le DTO généré est nul.", dto);
  }

  @Test
  public void testDisplayJorfTextById() {
    JorfConsultRequest request = new JorfConsultRequest();
    request.setTextCid(ID_JO);
    JorfTextDTO dto = this.service.displayJorfTextById(request);
    assertNotNull("Le DTO généré est nul.", dto);
  }

  @Test
  public void testDisplayJorfPeriod() throws ParseException {
    DatePeriod dp = new DatePeriod();
    SimpleDateFormat sdf = new SimpleDateFormat("YYYY-MM-dd");
    dp.setStart(sdf.parse("2019-01-01"));
    dp.setEnd(sdf.parse("2019-01-02"));

    ContainerListDTO dto = this.service.displayJorfPeriod(dp, 1, 100);
    assertNotNull("Le DTO généré est nul.", dto);
  }

  @Test
  public void testGetDatesWithoutJo() {
    String dateStr = this.service.getDatesWithoutJo();
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotEmpty(dateStr));
  }

  @Test
  public void testGetListYearWithTable() {
    List<String> listOfYears = this.service.getListYearWithTable();
    assertFalse("La liste des années est vide.", listOfYears.isEmpty());
    assertEquals(147 - this.sampleOfYears.size(), listOfYears.size());
  }

  @Test
  public void testGetJoCidWithEliOrAlias() {
    JorfTextDTO dto = this.service.getJoCidWithEliOrAlias("eli/decret/2018/2/13/JUSC1732516D/jo/texte");
    assertNotNull(dto);
  }

  @Test
  public void testGetJoCidWithWasdapJorf() {
    JorfTextDTO dto = this.service.getJoByNor("MAEJ9830052D");
    assertNotNull(dto);
  }

  /**
   * Methode permettant de construire un objet {@code ConsultJorfResponse}.
   *
   * @return Un objet {@code ConsultJorfResponse}.
   */
  private ConsultJorfResponse buildConsultJorfResponse() {
    ConsultJorfResponse cjr = new ConsultJorfResponse();
    cjr.setCid(ID_JO);
    return cjr;
  }

  /**
   * Methode permettant de construire un objet {@code GetJosResponse}.
   *
   * @return Un objet {@code GetJosResponse}.
   */
  private GetJosResponse buildGetJosResponse() {
    GetJosResponse response = new GetJosResponse();
    List<GetJorfContResponseItem> items = new ArrayList<>();
    for(int i = 0; i < 5; i++) {
      GetJorfContResponseItem item = new GetJorfContResponseItem();
      FullConteneur joConteneur = new FullConteneur();
      joConteneur.setId("55"+i);
      item.setJoCont(joConteneur);
      items.add(item);
    }
    response.setItems(items);
    response.setTotalNbResult(items.size());
    response.setExecutionTime(1000);
    return response;
  }

  /**
   * Methode pour la construction d'un {@code ContainerListDTO}.
   *
   * @return Un objet {@code ContainerListDTO} genere.
   */
  private ContainerListDTO buildContainerListDTO() {
    ContainerListDTO dto = new ContainerListDTO();
    dto.setTotalResult(100);
    return dto;
  }
}
