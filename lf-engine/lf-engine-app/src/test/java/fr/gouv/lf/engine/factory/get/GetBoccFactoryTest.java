package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch.core.SearchRequest;
import fr.gouv.lf.engine.api.model.request.consult.BoccConsultRequest;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;

public class GetBoccFactoryTest {

  GetBoccFactory getBoccFactory;

  @Before
  public void init() {
    getBoccFactory = new GetBoccFactory();
  }

  @Test
  public void testbuildQueryForBoccText() {
    BoccConsultRequest bcr = new BoccConsultRequest();
    bcr.setId("boc_20200013_0000_0019.pdf");
    bcr.setForGlobalBocc(false);
    SearchRequest request = getBoccFactory.buildQuery(bcr);
    assertNotNull("La reqûete générée est nulle.", request);
  }
}
