package fr.gouv.lf.engine.api.hello.proxy;

import java.net.URI;

import jakarta.ws.rs.core.MediaType;
import org.springframework.beans.factory.annotation.Value;

import fr.gouv.lf.commons.core.PairList;
import fr.gouv.lf.commons.http.AbstractRestProxy;
import fr.gouv.lf.engine.api.hello.Greeting;
import fr.gouv.lf.engine.api.hello.HelloController;
import fr.gouv.lf.engine.api.hello.HelloRequestDTO;

public class HelloControllerProxy extends AbstractRestProxy implements HelloController {

  public static final String SERVICE_NAME = "hello";
  public static final String METHOD_NAME_ROOT = "";
  public static final String METHOD_NAME_PING = "ping";
  public static final String METHOD_NAME_SAY_HELLO = "sayhello";

  @Value("${elasticsearch.scheme}")
  private String scheme;

  @Value("${elasticsearch.hosts}")
  private String hosts;

  public HelloControllerProxy(URI applicationURi) {
      super(applicationURi, SERVICE_NAME);
  }

  public HelloControllerProxy(String applicationUriAsString) {
      super(applicationUriAsString, SERVICE_NAME);
  }

  @Override
  public String ping() {
      return this.doGet(METHOD_NAME_PING, MediaType.TEXT_PLAIN_TYPE, String.class);
  }

  @Override
  public Greeting greeting() {
      return this.doGet(METHOD_NAME_ROOT, null, null, MediaType.APPLICATION_JSON_TYPE,
            Greeting.class);
  }

  @Override
  public Greeting greeting(String name, String prefix, String suffix) {

      String[] additionnalPath = new String[] { name };
      PairList<String, String> requestParams = new PairList<>();
      requestParams.addPair("prefix", prefix);
      requestParams.addPair("suffix", suffix);
      return this.doGet(METHOD_NAME_ROOT, additionnalPath, requestParams,
            MediaType.APPLICATION_JSON_TYPE, Greeting.class);
  }

  @Override
  public Greeting sayHello(HelloRequestDTO helloRequest) {

      return this.doPost(METHOD_NAME_SAY_HELLO, null, MediaType.APPLICATION_JSON_TYPE, helloRequest,
            MediaType.APPLICATION_JSON_TYPE, Greeting.class);
  }

}
