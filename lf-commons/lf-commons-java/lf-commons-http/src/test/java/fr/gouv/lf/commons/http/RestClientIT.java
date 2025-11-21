package fr.gouv.lf.commons.http;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import fr.gouv.lf.commons.core.util.CommonsTestsUtil;

public class RestClientIT {

  private Properties properties;

  @Before
  public void setUp() throws IOException {
    this.properties = CommonsTestsUtil.getProperties("http.properties", RestClientIT.class);
    assertNotNull("Les properties n'ont pas ete correctement generees.", properties);
  }

  @Test
  @Ignore("Héritage Sopra")
  public void testGetForString() {
    String url = this.properties.getProperty("url.engine");
    assertTrue("L'URL est vide.", StringUtils.isNotBlank(url));

    RestClient restClient = new RestClient(url);
    Assertions.assertThat(restClient).isNotNull();

    String result = restClient.getForString("/hello");
    Assertions.assertThat(result).isNotNull();
  }

}
