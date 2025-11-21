package fr.gouv.lf.engine.controller;

import fr.gouv.lf.engine.Application;
import fr.gouv.lf.engine.api.model.request.consult.CodeConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LawDecreeConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultTextResponse;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ConsultControllerIT {

  @Autowired
  private ConsultControllerImpl controller;

  @Test
  public void displayLawDecree() {
      LawDecreeConsultRequest request = new LawDecreeConsultRequest();
      request.setTextId("JORFTEXT000000699956");
      request.setDate(Date.from(LocalDate.of(2020, 2, 20).atStartOfDay(ZoneId.systemDefault()).toInstant()));

      ConsultTextResponse result = controller.displayLawDecree(request);

      Assert.assertNotNull(result);
  }

  @Test
  public void displayCode() {
      CodeConsultRequest request = new CodeConsultRequest();
      request.setTextId("LEGITEXT000006071362");
      request.setDate(new Date());

      ConsultTextResponse result = controller.displayCode(request);

      Assert.assertNotNull(result);
  }

}
