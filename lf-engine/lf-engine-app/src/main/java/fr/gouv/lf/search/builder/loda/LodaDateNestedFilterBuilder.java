package fr.gouv.lf.search.builder.loda;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.search.builder.NestedFilterBuilder;
import fr.gouv.lf.search.enums.NestedField;
import org.apache.commons.lang3.EnumUtils;

import java.util.List;

public class LodaDateNestedFilterBuilder implements NestedFilterBuilder {

  private List<FiltreDTO> filtresDTOs;

  private NestedField nestedField;

  @Override
  public NestedFilterBuilder withFilters(List<FiltreDTO> filtresDTOs) {
    this.filtresDTOs = filtresDTOs;
    return this;
  }

  @Override
  public NestedFilterBuilder withNestedField(NestedField nestedField) {
    this.nestedField = nestedField;
    return this;
  }

  @Override
  public Query buildESNestedFilterRequest() {
    if (NestedField.ARTICLES.equals(nestedField)) {
      return buildArticlesFilterRequest();
    }
    return null;
  }

  private Query buildArticlesFilterRequest() {
    BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
    for (FiltreDTO filtreDTO : filtresDTOs) {
      LawDecreeFacet facette = (LawDecreeFacet) convertFiltreToFacet(filtreDTO);
      if (LawDecreeFacet.DATE_VERSION.equals(facette) && filtreDTO.getSingleDate() != null) {
        BoolQuery.Builder dateQueryBuilder = new BoolQuery.Builder();
        BoolQuery.Builder nullDateQueryBuilder = new BoolQuery.Builder();

        dateQueryBuilder
          .must(RangeQuery.of(builder -> builder
              .date(bl -> bl
                .field("articles.dateDebut")
                .lte(""+filtreDTO.getSingleDate().getTime()))
            )._toQuery()
          )
          .must(RangeQuery.of(builder -> builder
              .date(bl -> bl
                .field("articles.dateFin")
                .gt(""+filtreDTO.getSingleDate().getTime())
              )
            )._toQuery()
          );

        nullDateQueryBuilder
          .must(RangeQuery.of(builder -> builder
              .date(bl -> bl
                .field("articles.dateDebut")
                .gte(""+LegifranceDateUtils.getNullValue().getTime()))
            )._toQuery()
          )
          .must(RangeQuery.of(builder -> builder
              .date(bl -> bl
                .field("articles.dateFin")
                .gte(""+LegifranceDateUtils.getNullValue().getTime())
              )
            )._toQuery()
          );

        boolQueryBuilder.should(dateQueryBuilder.build()._toQuery())
          .should(nullDateQueryBuilder.build()._toQuery())
          .minimumShouldMatch("1");

      }
    }
    return boolQueryBuilder.hasClauses() ? boolQueryBuilder.build()._toQuery() : null;
  }

  @Override
  public EnumFacet convertFiltreToFacet(FiltreDTO filtreDTO) {
    if (!EnumUtils.isValidEnum(LawDecreeFacet.class, filtreDTO.getFacette())) {
      throw new BusinessException(
        "La facette " + filtreDTO.getFacette() + " n'existe pas dans code");
    }
    return LawDecreeFacet.valueOf(filtreDTO.getFacette());
  }

}
