package fr.gouv.lf.engine.controller;

import fr.gouv.lf.engine.Application;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestPdcRequest;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestRequest;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestSupplyRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.acco.SuggestAccoResponse;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SuggestControllerIT {

  @Autowired
  private SuggestControllerImpl controller;

  @Test
  public void crossSearch() {
    SuggestSupplyRequest request = new SuggestSupplyRequest();
    request.setSearchText("code");
    request.setDocumentsDits(false);

    SuggestResponse result = controller.crossSearch(request);

    Assert.assertNotNull(result);
  }

  @Test
  public void siretRcSuggest() {
    SuggestRequest request = new SuggestRequest();
    request.setSearchText("code");

    SuggestAccoResponse result = controller.siretRcSuggest(request);

    Assert.assertNotNull(result);
  }

  @Test
  public void pdcSuggest() {
    SuggestPdcRequest request = new SuggestPdcRequest();
    request.setSearchText("code");
    request.setFond("");
    request.setOrigin("");

    SuggestResponse result = controller.pdcSuggest(request);

    Assert.assertNotNull(result);
  }

}
