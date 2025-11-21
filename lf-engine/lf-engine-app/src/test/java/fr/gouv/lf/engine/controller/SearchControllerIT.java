package fr.gouv.lf.engine.controller;

import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.engine.Application;
import fr.gouv.lf.engine.api.model.request.consult.ArticleRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchCanonicalVersionRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchNearestVersionRequest;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalArticleVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchNearestVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SearchControllerIT {

  @Autowired
  private SearchControllerImpl controller;

  @Test
  public void searchAll() {
    SearchRequestDTO request = new SearchRequestDTO();
    request.setFond(FondRecherche.ALL);
    FiltreDTO filtre = new FiltreDTO();
    filtre.setFacette("FOND");
    RechercheSpecifiqueDTO rec = new RechercheSpecifiqueDTO();
    rec.setFiltres(List.of(filtre));
    rec.setPageSize(10);
    rec.setPageNumber(1);
    rec.setSort("PERTINENCE");
    rec.setSecondSort("ID_DESC");
    //rec.setChamps();
    rec.setTypePagination(TypePagination.DEFAUT);
    request.setRecherche(rec);
    SearchResponseDTO result = controller.search(request);

    Assert.assertNotNull(result);

    request = new SearchRequestDTO();
    request.setFond(FondRecherche.ALL);
    filtre = new FiltreDTO();
    filtre.setFacette("FOND");
    rec = new RechercheSpecifiqueDTO();
    rec.setFiltres(List.of(filtre));
    rec.setPageSize(100);
    rec.setPageNumber(12);
    rec.setSort("PERTINENCE");
    rec.setSecondSort("ID_DESC");
    rec.setChamps(List.of());
    rec.setTypePagination(TypePagination.DEFAUT);
    request.setRecherche(rec);
    result = controller.search(request);

    Assert.assertNotNull(result);

  }

  @Test
  public void searchCanonicalVersion() {
    SearchCanonicalVersionRequest request = new SearchCanonicalVersionRequest();

    SearchCanonicalVersionResponse result = controller.searchCanonicalVersion(request);

    Assert.assertNotNull(result);
  }

  @Test
  public void searchNearestVersion() {
    SearchNearestVersionRequest request = new SearchNearestVersionRequest();

    SearchNearestVersionResponse result = controller.searchNearestVersion(request);

    Assert.assertNotNull(result);
  }

  @Test
  public void searchCanonicalArticleVersion() {
    ArticleRequest request = new ArticleRequest();

    SearchCanonicalArticleVersionResponse result = controller.searchCanonicalArticleVersion(request);

    Assert.assertNotNull(result);
  }

}
