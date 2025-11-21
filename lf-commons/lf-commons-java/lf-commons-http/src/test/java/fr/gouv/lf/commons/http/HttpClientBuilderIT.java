package fr.gouv.lf.commons.http;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.entity.BufferedHttpEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import fr.gouv.lf.commons.core.util.CommonsTestsUtil;

public class HttpClientBuilderIT {

  private Properties properties;

  @Before
  public void setUp() throws IOException {

    this.properties = CommonsTestsUtil.getProperties("http.properties", HttpClientBuilderIT.class);
    assertNotNull("Les properties n'ont pas ete correctement generees.", properties);
  }

  @Test
  @Ignore
  public void testDummy() throws Exception {

    String url = this.properties.getProperty("url.engine.manage.health");
    assertTrue("L'URL est vide.", StringUtils.isNotBlank(url));

    // --- Create client
    CloseableHttpClient httpClient = HttpClients.createDefault();

    // --- Create GET request
    HttpGet httpGet = new HttpGet(url);

    // --- Execute
    CloseableHttpResponse response = httpClient.execute(httpGet);
    Assertions.assertThat(response).isNotNull();

    // --- Handle response
    HttpEntity httpEntity = response.getEntity();

    // --- wrap in buffer
    httpEntity = new BufferedHttpEntity(httpEntity);
    Assertions.assertThat(httpEntity).isNotNull();

    // --- Close
    httpClient.close();
    response.close();
  }

}
