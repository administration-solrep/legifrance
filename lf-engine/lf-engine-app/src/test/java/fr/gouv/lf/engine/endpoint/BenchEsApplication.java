package fr.gouv.lf.engine.endpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;

@SpringBootApplication(scanBasePackages = { "fr.gouv.lf.commons.es.context" })
public class BenchEsApplication {

  private static final Logger LOGGER = LoggerFactory.getLogger(BenchEsApplication.class);

  /**
   * Start the main application
   *
   * @param args
   * @throws UnknownHostException
   */
  public static void main(String[] args) throws UnknownHostException {

      SpringApplication application = new SpringApplication(BenchEsApplication.class);
      ConfigurableApplicationContext configurableApplicationContext = application.run(args);
      Environment env = configurableApplicationContext.getEnvironment();

      LOGGER.info("Running with Spring profile(s) : {}", Arrays.toString(env.getActiveProfiles()));
      LOGGER.info("\n----------------------------------------------------------\n\t"
            + "Application '{}' is running! Access URLs:\n\t" + "Local: \t\thttp://localhost:{}\n\t"
            + "External: \thttp://{}:{}\n----------------------------------------------------------",
            env.getProperty("spring.application.name"), env.getProperty("server.port"), InetAddress
                  .getLocalHost().getHostAddress(), env.getProperty("server.port"));

  }

  @Bean("testBean")
  public static PropertySourcesPlaceholderConfigurer placeholderConfigurer() {
      PropertySourcesPlaceholderConfigurer propsConfig = new PropertySourcesPlaceholderConfigurer();
      propsConfig.setLocation(new ClassPathResource("git.properties"));
      propsConfig.setIgnoreResourceNotFound(true);
      propsConfig.setIgnoreUnresolvablePlaceholders(true);
      return propsConfig;
  }

}
