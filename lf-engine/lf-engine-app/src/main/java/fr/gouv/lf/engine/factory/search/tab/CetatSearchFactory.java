package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.PublicationRecueil;
import fr.gouv.lf.commons.core.enums.facet.CetatFacet;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Map.Entry;

public class CetatSearchFactory extends AbstractSearchFactory {

  private static final String PUBLICATION_VALEUR_NON_PUBLIE = "C";
  public static final String DATE_TEXTE = "dateTexte";

  /**
   * Constructeur privé
   */
  private CetatSearchFactory() {
    // NOP
  }

  private static class CetatSearchFactoryHolder {
    private CetatSearchFactoryHolder() {
      // NOP
    }

    private static final CetatSearchFactory instance = new CetatSearchFactory();
  }

  public static CetatSearchFactory getInstance() {
    return CetatSearchFactoryHolder.instance;
  }

  @Override
  public SearchResult transformResult(Hit<?> sh) {
    SearchResult result = ResponseTransformer.transformText(sh);

    Map<String, List<String>> hf = sh.highlight();

    addPertinentExtract(result, getPertinentExtract(hf));

    //[ALM-1500] Mantis 14453: Gestion du libelle pour champ <COMMISSAIRE_GVT>
    if(sh.fields().containsKey(DATE_TEXTE) && sh.fields().get("juridiction")!=null) {
      if (sh.fields().get("juridiction").to(List.class).toString().toLowerCase(Locale.ROOT).contains("tribunal des conflits")) {
        result.getSections().forEach(e -> e.getExtracts()
          .forEach(lien -> {
            if (lien.getSearchFieldName().equals("Rapporteur public")){
              lien.setSearchFieldName("Commissaire du gouvernement");
            }
          }));
      } else {
        if (sh.fields().get(DATE_TEXTE) != null && sh.fields().get(DATE_TEXTE).to(List.class) != null) {
          Date dateTexte = new Date();
          try {
            String sDate = sh.fields().get(DATE_TEXTE).to(List.class).get(0).toString();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
            dateTexte = sdf.parse(sDate);
          }catch(Exception e){
            System.out.println("CetatSearchFactory: Erreur lors de l'appel de la méthode parse pour date");
          }
          if (dateTexte.before(new Date(109, 1, 2, 0, 0, 0))) {
            result.getSections().stream().forEach(e -> {e.getExtracts()
              .forEach(lien -> {
                if (lien.getSearchFieldName().equals("Rapporteur public")){
                  lien.setSearchFieldName("Commissaire du gouvernement");
                }
              });});
          }
        }
      }
    }
    return result;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {
    List<Facet> facets = new ArrayList<>();
    if (agg.isSterms()) {
      Facet facet = new Facet();

      String facetField = null;

      Map<String, Integer> map = new HashMap<>();

      List<StringTermsBucket> buckets = agg.sterms().buckets().array();
      if (key.equals(CetatFacet.PUBLICATION_RECUEIL.getName())) {
        for (PublicationRecueil value : PublicationRecueil.values()) {
          map.put(value.name(), 0);
        }
        facetField = CetatFacet.PUBLICATION_RECUEIL.getField();
        facet.setFacetElem(CetatFacet.PUBLICATION_RECUEIL.toString());

        for (StringTermsBucket bucket : buckets) {
          // Si on a la valeur "C", alors on est non publié
          if (bucket.key().stringValue().equals(PUBLICATION_VALEUR_NON_PUBLIE)) {
            map.put(PublicationRecueil.NON_PUBLIE.name(), (int) bucket.docCount());
          } else {
            // Sinon on est publié
            long count;
            String nonPublieName = PublicationRecueil.PUBLIE.name();

            // on additionne l'ancienne valeur avec la nouvelle valeur
            Integer countNonPublie = map.get(nonPublieName);
            count = countNonPublie + bucket.docCount();
            map.put(nonPublieName, (int) count);
          }
        }
      } else if (key.equals(CetatFacet.JURIDICTION_NATURE.getName())) {
        facetField = CetatFacet.JURIDICTION_NATURE.getField();
        Map<String, Facet> childs = facet.getChilds();
        facet.setFacetElem(CetatFacet.JURIDICTION_NATURE.toString());

        for (Juridictions value : Juridictions.values()) {
          map.put(value.name(), 0);
          if (value.hasChild()) {
            Facet child = new Facet();
            child.setField(CetatFacet.JURIDICTION_NATURE.getField());
            Map<String, Integer> mapChildren = new HashMap<>();
            for (String valueChild : value.getListeDetail()) {
              mapChildren.put(valueChild, 0);
            }
            child.setValues(mapChildren);

            childs.put(value.name(), child);
          }
        }
        for (StringTermsBucket bucket : agg.sterms().buckets().array()) {
          String natureJuridiction = bucket.key().stringValue();
          if (Juridictions.COURS_DE_DISCIPLINE.getValue().equals(natureJuridiction)) {
            map.put(Juridictions.COURS_DE_DISCIPLINE.name(), (int) bucket.docCount());
          } else {
            map.put(natureJuridiction, (int) bucket.docCount());
          }
          // On récupère la sous facette pour la nature trouvée
          Facet subFacet = childs.get(natureJuridiction);
          // Si on a une sous facette
          if (subFacet != null) {
            Map<String, Integer> mapChildren = subFacet.getValues();
            // Pour chaque sous aggregation
            for (Entry<String, Aggregate> subAgg : bucket.aggregations().entrySet()) {
              if (subAgg.getValue().isSterms()) {
                List<StringTermsBucket> subBuckets = subAgg.getValue().sterms().buckets().array();
                // Pour chaque résultat
                for (StringTermsBucket subBucket : subBuckets) {
                  // Pour chaque nature de juridications
                  Juridictions value = Juridictions.valueOf(natureJuridiction);
                  // Si on a des enfants
                  if (value.hasChild()) {
                    // Pour chaque enfant
                    for (String valueChild : value.getListeDetail()) {
                      if (containsIgnoreCase(subBucket.key().stringValue(), valueChild)) {
                        Integer currentCount = mapChildren.get(valueChild);
                        int newCount = (int) subBucket.docCount();

                        if (currentCount != null) {
                          mapChildren.put(valueChild, currentCount + newCount);
                        } else {
                          mapChildren.put(valueChild, newCount);
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      facet.setField(facetField);
      facet.setValues(map);

      facets.add(facet);
    }

    return facets;
  }

  private boolean containsIgnoreCase(String text, String searchValue) {
    return text.toLowerCase().contains(searchValue.toLowerCase());
  }

  private List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
    List<SearchExtract> lstExtract = new ArrayList<>();

    buildExtract(hf, lstExtract, "Numéro décision", EsField.NUM, false);
    if (lstExtract.stream().noneMatch(
      searchExtract -> searchExtract.getSearchFieldName().equals("Numéro décision"))) {
      buildExtract(hf, lstExtract, "Numéro décision", EsField.NUM_SEARCH, false);
    }
    buildExtract(hf, lstExtract, "ECLI", EsField.ECLI, false);
    buildExtract(hf, lstExtract, "Résumé principal", EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH,
      true);
    buildExtract(hf, lstExtract, "Abstrat", EsField.SOMMAIRE_ABSTRATS_SEARCH, true);
    buildExtract(hf, lstExtract, "Résumé autre", EsField.SOMMAIRE_AUTRE_RESUME_SEARCH, true);
    buildExtract(hf, lstExtract, "Président", EsField.PRESIDENT_SEARCH, false);
    buildExtract(hf, lstExtract, "Avocats", EsField.AVOCATS_SEARCH, false);
    buildExtract(hf, lstExtract, "Rapporteur public", EsField.RAPPORTEUR_PUBLIC_SEARCH, false);
    buildExtract(hf, lstExtract, "Rapporteur", EsField.RAPPORTEUR_SEARCH, false);

    return lstExtract;
  }
  @Override
  public SearchResponseDTO transform(SearchResponse<?> firstResponse, Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> secondaryResponses2, long totalHits, LinkedHashMap<String, List<String>> cachedFacets) {
    return null;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg, LinkedHashMap<String, List<String>> cachedFacets) {
    return null;
  }

}
