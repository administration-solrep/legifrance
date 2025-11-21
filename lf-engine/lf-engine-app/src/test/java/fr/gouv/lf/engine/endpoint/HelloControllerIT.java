package fr.gouv.lf.engine.endpoint;

import java.util.Map;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.BDDAssertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit4.SpringRunner;

import fr.gouv.lf.engine.Application;


@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
  properties = {"management.server.port=0", "management.endpoints.web.exposure.include=*"})
public class HelloControllerIT {

  private static final Logger LOGGER = LoggerFactory.getLogger(HelloControllerIT.class);

  @LocalServerPort
  private int port;

  @Value("${local.management.port}")
  private int mgtPort;

  @Value("${server.servlet.context-path}")
  private String context;

  @Value("${management.endpoints.web.base-path:actuator}")
  private String mgtContext;

  @Autowired
  private TestRestTemplate testRestTemplate;


  private static final String URL_TEMPLATE = "http://localhost:%s/%s/%s";

  private static final String HELLO = "hello";
  private static final String INFO = "info";

  @Test
  public void shouldReturn200WhenSendingRequestToController() throws Exception {
    String url = String.format(URL_TEMPLATE,this.port,this.context,HELLO);


    LOGGER.info("url={}",url);

    @SuppressWarnings("rawtypes")
    ResponseEntity<Map> entity = this.testRestTemplate.getForEntity(url, Map.class);
    BDDAssertions.then(entity.getStatusCode()).isEqualTo(HttpStatus.OK);
  }

  @Test
  public void shouldReturn200WhenSendingRequestToManagementEndpoint() throws Exception {


    Assertions.assertThat(this.mgtContext).isNotNull();
    LOGGER.info("mgtContext={}",this.mgtContext);

    String url = String.format(URL_TEMPLATE,this.mgtPort,this.mgtContext,INFO);
    LOGGER.info("url={}",url);

    @SuppressWarnings("rawtypes")
    ResponseEntity<Map> entity = this.testRestTemplate.getForEntity(url, Map.class);
    BDDAssertions.then(entity.getStatusCode()).isEqualTo(HttpStatus.OK);
  }

}
