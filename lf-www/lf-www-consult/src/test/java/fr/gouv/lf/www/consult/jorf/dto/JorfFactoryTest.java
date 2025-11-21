package fr.gouv.lf.www.consult.jorf.dto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.conteneur.FullConteneur;
import fr.gouv.lf.engine.api.model.request.consult.JorfContConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponseItem;
import fr.gouv.lf.engine.api.model.response.consult.GetJosResponse;

public class JorfFactoryTest {

  private JorfFactory factory = new JorfFactory();
  private final String externalUrl = "http://localhost:8080";
  private Optional<String> empty = Optional.empty();

  @Test
  public void testBuildEmptyJorfCont() {
      ContainerListDTO lstContainer = factory.mapJorfCont(new GetJorfContResponse(), externalUrl);

      assertNotNull(lstContainer);
      assertEquals(0, lstContainer.getTotalResult());

      assertNotNull(lstContainer.getLstContainers());
      assertEquals(0, lstContainer.getLstContainers().size());

  }

  @Test
  public void testBuildResultJorfCont() {
      ContainerListDTO lstContainer = factory.mapJorfCont(buildFakeSearchResponse(), externalUrl);

      assertNotNull(lstContainer);
      assertEquals(12, lstContainer.getTotalResult());

      assertNotNull(lstContainer.getLstContainers());
      assertEquals(1, lstContainer.getLstContainers().size());

      assertEquals("JORFCONT000035708298", lstContainer.getLstContainers().get(0).getId());
      assertEquals(externalUrl + "/eli/jo/2017/10/4/0232",
            lstContainer.getLstContainers().get(0).getEli());
      assertEquals("JORF n° 0232 du 4 octobre 201",
            lstContainer.getLstContainers().get(0).getTitle());
  }

  @Test
  public void testEmptyJorfContRequest() {
      JorfContConsultRequest request = factory.buildJorfContRequest(empty, empty, empty, empty, 1,
            10);

      assertNotNull(request);

      assertNull(request.getNum());
      assertNull(request.getEnd());
      assertNull(request.getStart());
      assertTrue(request.getPageNumber() == 1);
      assertTrue(request.getPageSize() == 10);

  }

  @Test
  public void testJorfContRequestAtDate() {
      JorfContConsultRequest request = factory.buildJorfContRequest(Optional.of("2017"),
            Optional.of("10"), Optional.of("04"), Optional.of("0232"), 1, 10);

      assertNotNull(request);

      assertTrue(StringUtils.isNotBlank(request.getNum()));
      assertEquals("0232", request.getNum());
      assertNull(request.getEnd());
      assertNotNull(request.getStart());
      assertTrue(request.getPageNumber() == 1);
      assertTrue(request.getPageSize() == 10);

  }

  @Test
  public void testJorfContRequestForPeriod() {
      JorfContConsultRequest request = factory
            .buildJorfContRequest(new DatePeriod("01/02/2018 > 16/02/2018"), 1, 20);

      assertNotNull(request);

      assertNull(request.getNum());
      assertNotNull(request.getEnd());
      assertNotNull(request.getStart());
      assertTrue(request.getPageNumber() == 1);
      assertTrue(request.getPageSize() == 20);

  }

  @Test
  public void testBuildResultJosResponse() {
      ContainerListDTO containerListDTO = factory.mapJosResponse(buildFakeGetJosResponse(),
            externalUrl);
      assertEquals("JORF n° 0232 du 4 octobre 201",
            containerListDTO.getLstContainers().get(0).getTitle());

  }

  private FullConteneur buildFakeContainerResponse() {
      FullConteneur jorfCont = new FullConteneur();

      jorfCont.setDatePubli(LegifranceDateUtils.asDate("04/10/2017", "dd/MM/yyyy"));
      jorfCont.setIdEli("/eli/jo/2017/10/4/0232");
      jorfCont.setNum("0232");
      jorfCont.setTitre("JORF n°0232 du 4 octobre 201");
      jorfCont.setId("JORFCONT000035708298");

      return jorfCont;
  }

  private GetJorfContResponse buildFakeSearchResponse() {
      GetJorfContResponse response = new GetJorfContResponse();

      response.setTotalNbResult(12);
      response.getContainers().add(buildFakeContainerResponse());

      return response;
  }

  private GetJosResponse buildFakeGetJosResponse() {
      GetJosResponse getJosResponse = new GetJosResponse();
      getJosResponse.setItems(Arrays.asList(buildFakeGetJorfContResponseItem()));
      return getJosResponse;
  }

  private GetJorfContResponseItem buildFakeGetJorfContResponseItem() {
      GetJorfContResponseItem getJorfContResponseItem = new GetJorfContResponseItem();
      getJorfContResponseItem.setJoCont(buildFakeContainerResponse());
      return getJorfContResponseItem;
  }

}
