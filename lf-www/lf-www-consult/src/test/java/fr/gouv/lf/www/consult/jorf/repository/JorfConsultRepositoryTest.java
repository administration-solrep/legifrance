package fr.gouv.lf.www.consult.jorf.repository;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.conteneur.FullConteneur;
import fr.gouv.lf.engine.api.consult.proxy.ConsultProxy;
import fr.gouv.lf.engine.api.misc.proxy.MiscControllerProxy;
import fr.gouv.lf.engine.api.model.request.consult.LastNElementRequest;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponse;
import fr.gouv.lf.engine.api.model.response.misc.DatesWithNoJoResponse;
import fr.gouv.lf.engine.api.model.response.misc.YearsWithNoTableResponse;
import org.junit.Before;
import org.mockito.Mockito;

public class JorfConsultRepositoryTest {

  private MiscControllerProxy miscProxy = Mockito.mock(MiscControllerProxy.class);
  private ConsultProxy consultProxy = Mockito.mock(ConsultProxy.class);
  private JorfConsultRepositoryImpl repo = new JorfConsultRepositoryImpl();
  private LastNElementRequest cachedRequest = new LastNElementRequest();

  @Before
  public void init() {

      // Initialisation des données
      repo.miscProxy = miscProxy;
      repo.consultProxy = consultProxy;
      Mockito.when(miscProxy.getDatesWithoutJo())
            .thenReturn(buildFakeResponse("2016-12-31", "2016-12-22", "1991-04-10"));
      Mockito.when(miscProxy.getYearsWithoutTable())
            .thenReturn(buildFakeResponse(1869, 1987, 1998));
      Mockito.when(consultProxy.getLastNJo(cachedRequest)).thenReturn(buildFakeContainerResponse());
      cachedRequest.setNbElement(2);
  }

  private DatesWithNoJoResponse buildFakeResponse(String... dates) {
      DatesWithNoJoResponse response = new DatesWithNoJoResponse();

      for (String date : dates) {
        response.getLstDateDisabled().add(LegifranceDateUtils.asDate(date));
      }
      return response;
  }

  private YearsWithNoTableResponse buildFakeResponse(Integer... years) {
      YearsWithNoTableResponse response = new YearsWithNoTableResponse();

      for (Integer year : years) {
        response.getLstYearDisabled().add(year);
      }
      return response;
  }

  private GetJorfContResponse buildFakeContainerResponse() {

      GetJorfContResponse response = new GetJorfContResponse();

      FullConteneur jorfCont = new FullConteneur();

      jorfCont.setDatePubli(LegifranceDateUtils.asDate("04/10/2017", "dd/MM/yyyy"));
      jorfCont.setIdEli("/eli/jo/2017/10/4/0232");
      jorfCont.setNum("0232");
      jorfCont.setTitre("JORF n°0232 du 4 octobre 2017");
      jorfCont.setId("JORFCONT000035708298");

    FullConteneur jorfCont2 = new FullConteneur();

      jorfCont2.setDatePubli(LegifranceDateUtils.asDate("10/04/2016", "dd/MM/yyyy"));
      jorfCont2.setIdEli("/eli/jo/2016/04/10/0085");
      jorfCont2.setNum("0085");
      jorfCont2.setTitre("JORF n°0085 du 10 avril 2016");
      jorfCont2.setId("JORFCONT000032378032");

      response.getContainers().add(jorfCont);
      response.getContainers().add(jorfCont2);

      return response;
  }

}
