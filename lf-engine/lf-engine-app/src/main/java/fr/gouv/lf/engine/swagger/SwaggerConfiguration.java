package fr.gouv.lf.engine.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfiguration {
  // Swagger URI :
  // http://localhost:8080/lf-engine-app/swagger-ui/index.html#/

  @Value("${api.http.enable}")
  Boolean httpEnable;

  @Value("${api.https.enable}")
  Boolean httpsEnable;

  @Value("${api.host.url}")
  String hostUrl;

  @Value("${server.servlet.context-path}")
  String contextPath;

  @Bean
  public GroupedOpenApi apiDocConfiguration() {
    return GroupedOpenApi.builder()
      .group("public")
      .pathsToMatch("/**")
      .build();
  }

  @Bean
  public OpenAPI customOpenAPI() {
    return new OpenAPI()
      .info(new Info()
        .title("Documentation API Légifrance")
        .description(
          "\nAfin de faciliter la réutilisation des données juridiques, la DILA met à disposition du public une API en version bêta de Légifrance."
            + "\nCe document a pour objectif de décrire les méthodes de l'API Légifrance, présentées à l'aide du framework OpenAPI."
            + "\nVous pouvez également télécharger une [documentation complémentaire](https://www.legifrance.gouv.fr/contenu/Media/Files/pied-de-page/description-des-tris-et-filtres-de-l-api.xlsx) ainsi que des [exemples d’utilisation](https://www.legifrance.gouv.fr/contenu/Media/Files/pied-de-page/exemples-d-utilisation-de-l-api.docx) de l'API."
            + "\n"
            + "\nCet accès vous permet d’expérimenter l'API sur un environnement de test et de vous familiariser avec les différentes méthodes."
            + "\n"
            + "\nÀ noter :"
            + "\n- L'environnement de test peut être indisponible."
            + "\n- Les appels sont limités par quotas."
            + "\n"
            + "\nLes mises à jour correctives et évolutives sont réalisées dans un premier temps sur cet environnement."
            + "\nLa version de l'API correspond à celle du site de Légifrance."
            + "\n"
            + "\nLes données ne sont pas identiques à celles de Production."
            + "\n"
            + "\nL'API Légifrance est mise à disposition sous [conditions](https://www.legifrance.gouv.fr/contenu/pied-de-page/open-data-et-api)."
            + "\n"
            + "\nPour toute question, vous pouvez écrire à l'adresse retours-legifrance-modernise@dila.gouv.fr.")
        .version("2.4.3")
        .contact(new io.swagger.v3.oas.models.info.Contact()
          .name("DILA")
          .url("https://www.dila.premier-ministre.gouv.fr")
          .email("retours-legifrance-modernise@dila.gouv.fr"))
        .license(new License()
          .name("Licence ouverte v2.0")
          .url("https://www.etalab.gouv.fr/wp-content/uploads/2017/04/ETALAB-Licence-Ouverte-v2.0.pdf")))
      .addServersItem(new io.swagger.v3.oas.models.servers.Server()
        .url((httpsEnable ? "https://" : "http://") + hostUrl + contextPath)
        .description("Serveur " + (httpsEnable ? "HTTPS" : "") + (httpEnable && !httpsEnable ? "HTTP" : "") + " de l'API Légifrance"));
  }

}
