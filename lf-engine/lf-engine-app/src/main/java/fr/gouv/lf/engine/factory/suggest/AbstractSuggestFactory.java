package fr.gouv.lf.engine.factory.suggest;

import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.FieldAndFormat;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestSupplyRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestValue;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.util.ElasticsearchFieldsConversionsUtils;
import fr.gouv.lf.search.enums.EsField;

public abstract class AbstractSuggestFactory implements ISuggestFactory<SuggestSupplyRequest> {

  /**
   * Nombre de résultats remontés par la suggestion
   */
  public static final int SUGGEST_SIZE = 10;

  public static final String HIGHLIGHT_TAG = "strong";

   @Override
   public SearchRequest.Builder build(SuggestSupplyRequest request) {
      EsIndexEnum[] indexTypes = getIndex(request);
      SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(indexTypes);
      searchRequest.source(sc -> sc.fetch(false));

      buildFields(searchRequest);

      buildQuery(searchRequest, request);

      buildAggregation(searchRequest);

      QueryUtil.getInstance().buildHighlight(searchRequest, getHighlightFields(), HIGHLIGHT_TAG, 1,
            Integer.MAX_VALUE);

      QueryUtil.getInstance().buildSize(searchRequest, SUGGEST_SIZE);

      return searchRequest;
  }

  public EsIndexEnum[] getIndex(SuggestSupplyRequest request) {
    EsIndexEnum[] indexTypes = getIndex();
    if (request.getSupplies() != null && !request.getSupplies().isEmpty()) {
      indexTypes = getDistinctIndexTypes(request.getSupplies());
    }

     return indexTypes;
  }

   public void buildFields(SearchRequest.Builder sourceBuilder) {
	   sourceBuilder.storedFields(Arrays.asList(getStoredFields()));

	   sourceBuilder.docvalueFields(Arrays.asList(getDocValueFields()).stream().map(str -> FieldAndFormat.of(faf -> faf.field(str))).toList());
  }

  protected EsIndexEnum[] getDistinctIndexTypes(List<SupplyFilter> supplyFilters) {
      Set<EsIndexEnum> indexTypes = new HashSet<>();
      for (SupplyFilter supplyFilter : supplyFilters) {
        for (EsIndexEnum indexType : supplyFilter.getIndexes()) {
            indexTypes.add(indexType);
        }
      }
      return indexTypes.toArray(new EsIndexEnum[indexTypes.size()]);
  }

  protected BoolQuery.Builder buildSupplyQuery(List<SupplyFilter> supplies,
        BoolQuery.Builder query) {
      if (supplies != null && !supplies.isEmpty()) {
        BoolQuery.Builder suppliesQuery = new BoolQuery.Builder();

        for (SupplyFilter supply : supplies) {
            BoolQuery.Builder supplyQuery = new BoolQuery.Builder();

            BoolQuery.Builder natureQuery = QueryUtil.getInstance().buildShouldTermsQuery(
                  supply.getNatures(), EsField.NATURE.getEsFieldName());
            BoolQuery.Builder originQuery = QueryUtil.getInstance().buildShouldTermsQuery(
                  supply.getOrigins(), EsField.ORIGINE.getEsFieldName());

            if (natureQuery != null) {
              supplyQuery.must(natureQuery.build()._toQuery());
            }
            if (originQuery != null) {
              supplyQuery.must(originQuery.build()._toQuery());
            }

            if (supplyQuery.hasClauses()) {
              suppliesQuery.should(supplyQuery.build()._toQuery());
            }

        }

        if (suppliesQuery.hasClauses()) {
            suppliesQuery.minimumShouldMatch("1");
            query.must(suppliesQuery.build()._toQuery());
        }
      }

      return query;
  }

  protected void computeDate(Hit<?> hit, Date dateJour, SuggestValue suggestValue) {
      // Si on n'a pas de date de début ça veut dire qu'on n'a pas de date de version du tout
      // donc on consulte à la date dujour (cas texte non versionné)
      if (hit.fields().get(EsField.DATE_DEBUT.getEsFieldName()) == null
            || hit.fields().get(EsField.DATE_DEBUT.getEsFieldName()).to(List.class).isEmpty()) {
        suggestValue.setDateVersion(dateJour);
      } else {
        Date dateDebut = ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
              hit.fields().get(EsField.DATE_DEBUT.getEsFieldName())).orElse(null);
        Date dateFin = null;
        if (hit.fields().get(EsField.DATE_FIN.getEsFieldName()) != null
              && !hit.fields().get(EsField.DATE_FIN.getEsFieldName()).to(List.class).isEmpty()) {
            dateFin = ElasticsearchFieldsConversionsUtils.getDateFromDocumentFieldIfPresent(
                  hit.fields().get(EsField.DATE_FIN.getEsFieldName())).orElse(null);
        }
        suggestValue.setDateVersion(getDateVersion(dateDebut, dateFin, dateJour));
      }
  }

  /**
   * Définit pour une suggestion la date de version d'un article, pour cela compare la date du jour
   * avec les dates de début et de fin de l'article
   *
   * @param article
   * @param dateJour
   * @param suggestValue
   */
  protected void computeDate(Article article, Date dateJour, SuggestValue suggestValue) {
      suggestValue
            .setDateVersion(getDateVersion(article.getDateDebut(), article.getDateFin(), dateJour));
  }

  /**
   * Récupère la date de version d'un élément en fonction de la date du jour et les dates de début
   * et fin de l'élément
   *
   * @param dateDebut
   * @param dateFin
   * @param dateJour
   * @return
   */
  protected Date getDateVersion(Date dateDebut, Date dateFin, Date dateJour) {
      if (dateDebut != null) {
        if (dateJour.before(dateDebut)) {
            // Si la date du jour est antérieure à la date de début de version on consulte à la
            // date de début (cas vigueur différée)
            return dateDebut;
        } else if (dateFin == null || dateJour.before(dateFin)) {
            // Si la date du jour est antérieure à la date de fin ou qu'on n'a pas de date de
            // fin de version, on consulte à la date du jour (cas vigueur)
            return dateJour;
        } else {
            // Dans les cas restants (cas des abrogés) càd les cas où la date du jour est
            // postérieure à la date de fin, on consulte )à la date de fin -1 jour
            return LegifranceDateUtils.addDays(dateFin, -1);
        }
      }
      // Si on n'a pas de date de début ça veut dire qu'on n'a pas de date de version du tout
      // donc on consulte à la date dujour (cas texte non versionné)
      return dateJour;
  }
}
