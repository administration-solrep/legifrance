package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.LongTermsBucket;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermsQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import fr.gouv.lf.commons.core.enums.ContainerType;
import fr.gouv.lf.commons.core.enums.PdfOrigin;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.api.model.response.Response;
import fr.gouv.lf.engine.api.model.response.misc.DatesWithNoJoResponse;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class GetDateWithJorfFactory extends AbstractGetFactory<Object> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_JORF_CONT, EsIndexEnum.DATA_NEXT_PDF_METADATA };

  /**
   * Constructeur privé
   */
  protected GetDateWithJorfFactory() {
    // NOP
  }

  private static class GetDateWithJorfFactoryHolder {
    private GetDateWithJorfFactoryHolder() {
      // NOP
    }

    private static final GetDateWithJorfFactory instance = new GetDateWithJorfFactory();
  }

  public static GetDateWithJorfFactory getInstance() {
    return GetDateWithJorfFactoryHolder.instance;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();

    boolQuery.must(
      TermsQuery.of(tq -> tq.field("origine")
        .terms(tqf -> tqf.value(Stream.of(
          PdfOrigin.JO_PAT.name(),
          PdfOrigin.JOE_INAP.name(),
          PdfOrigin.JOE.name(),
          ContainerType.JORF.name()
        ).map(FieldValue::of).toList())))._toQuery()
    );
    if (args != null && args.length == 2 && args[0] != null && args[1] != null
      && Date.class.isAssignableFrom(args[0].getClass())
      && Date.class.isAssignableFrom(args[1].getClass())) {
      Date startDate = (Date) args[0];
      Date endDate = (Date) args[1];
      boolQuery.must(
        RangeQuery.of(rq -> rq.date(drq -> drq.field("datePubli")
            .gte(""+startDate.getTime())
            .lte(""+endDate.getTime())
          )
        )._toQuery()
      );
    }

    return searchBuilder
      .query(boolQuery.build()._toQuery())
      .aggregations("date", a -> a.terms(ta -> ta.field("datePubli").size(50000)))
      .source(sc -> sc.fetch(false))
      .size(0);
  }

  @Override
  public Response transform(SearchResponse<Object> esResponse, Object... args) {
    Aggregate terms = esResponse.aggregations().get("date");
    Set<String> existingDates;
    List<Date> missingDate;
    // Recuperation des dates de jours disposant d'au moins un JO.
    existingDates = buildExistingDates(terms);
    // Génération de toutes les journées depuis Napoléon
    // et filtrage si un de ces journées ne fait pas partie
    // de la liste établie.
    missingDate = buildDates(LocalDate.parse("1869-01-01"), LocalDate.now().plusDays(1), existingDates, Boolean.TRUE);
    DatesWithNoJoResponse datesWithNoJoResponse = new DatesWithNoJoResponse();
    datesWithNoJoResponse.getLstDateDisabled().addAll(missingDate);
    return datesWithNoJoResponse;
  }

  /**
   * Methode permettant de mettre a jour la liste des dates sans JO en cas de reception
   * de nouveau(x) JO(s) sur la journee courante.
   *
   * @param esResponse Reponse ElasticSearch contenant les dates de journees associees a un moins 1 JO.
   * @param args Arguments supplementaires, par ex : {@code isForRefresh}.
   * @return L'objet {@link DatesWithNoJoResponse} contenant la liste des dates de journees sans JO.
   */
  public Response transformForRefreshDateWithoutJo(SearchResponse<Object> esResponse, Object... args) {
    DatesWithNoJoResponse initialResponse;
    List<Date>datesWithoutJoFromCache = new ArrayList<>();
    Set<String> existingDates;
    Aggregate terms = esResponse.aggregations().get("date");
    List<Date> datesWithJo;
    if(args != null
      && args.length > 0
      && args[0] != null
      && DatesWithNoJoResponse.class.isAssignableFrom(args[0].getClass())) {
      initialResponse = (DatesWithNoJoResponse) args[0];
      if(initialResponse != null && !initialResponse.getLstDateDisabled().isEmpty()){
        datesWithoutJoFromCache = initialResponse.getLstDateDisabled();
      }
    }
    // Recuperation des dates de jours disposant d'au moins un JO.
    existingDates = buildExistingDates(terms);
    // Determination des dates comportant un JO.
    datesWithJo = buildDates(LocalDate.now().minusDays(1), LocalDate.now().plusDays(1), existingDates, Boolean.FALSE);
    DatesWithNoJoResponse datesWithNoJoResponse = new DatesWithNoJoResponse();
    // Modification de la liste de dates sans JO si des journees deja indiquees sans JO sont identifiees
    // comme etants des journees en comportant.
    datesWithNoJoResponse.getLstDateDisabled().addAll(assembleList(datesWithoutJoFromCache, datesWithJo));
    return datesWithNoJoResponse;
  }

  /**
   * Methode permettant de construire la liste de dates associees a un moins 1 JO.
   *
   * @param terms Contenu de l'aggregation faite sur les dates.
   * @return Liste de dates associees a un moins 1 JO.
   */
  private Set<String> buildExistingDates(Aggregate terms){
    Set<String> existingDates = new TreeSet<>();
    if(!terms.lterms().buckets().array().isEmpty()){
      DateFormat dateFormat = new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT);
      for (LongTermsBucket bucket : terms.lterms().buckets().array()) {
        String key = bucket.keyAsString();
        String formatDate = dateFormat.format(LegifranceDateUtils.asDate(key));
        existingDates.add(formatDate);
      }
    }
    return existingDates;
  }

  /**
   * Methode permettant de construire la liste de dates :
   * <li>Soit de dates non associees a 1 JO (si {@code isForMissingDates} = {@code true}</li>
   * <li>Soit de dates associees a au moins 1 JO (si {@code isForMissingDates} = {@code false}</li>
   * Le predicat change selon la valeur de {@code isForMissingDates}.
   *
   * @param startDate Date de debut de recherche pour les journees avec JO.
   * @param endDate Date de fin de recherche pour les journees avec JO.
   * @param existingDates Liste de dates associees a un moins 1 JO.
   * @param isForMissingDates {@code true} pour une construction complete de la liste des dates sans JO,
   * {@code false} dans le cas de la completion sur la journee courante.
   * @return La liste de dates sans JOs si {@code isForMissingDates = true},
   * la liste de dates avec JOs pour la journée courante si {@code isForMissingDates = false}.
   */
  private List<Date> buildDates(LocalDate startDate, LocalDate endDate, Set<String> existingDates, boolean isForMissingDates){
    List<Date> dates = new ArrayList<>();
    if(startDate != null && endDate != null){
      // isForMissingDates à true : on filtre sur les dates ne correspondant pas aux dates avec JO.
      // isForMissingDates à false : on filtre sur les dates correspondant aux dates avec JO (pour le refresh
      // de la liste dans le cas ou un JO arrive sur une journee sans JO).
      Predicate<LocalDate> filter = isForMissingDates
        ? date -> !existingDates.contains(date.toString())
        : date -> existingDates.contains(date.toString());
      dates =  startDate.datesUntil(endDate)
        .filter(filter)
        .map(d -> Date.from(d
          .atStartOfDay()
          .atZone(ZoneId.systemDefault())
          .toInstant()))
        .collect(Collectors.toList());
    }
    return dates;
  }

  /**
   * Methode permettant de modifier le contenu de la liste de dates sans JO si un JO arrive
   * dans la journee courante : celle-ci est supprimee de la liste et est donc rendue cliquable
   * dans le datepicker.
   *
   * @param datesWithoutJoFromCache Liste de dates sans JO
   * @param datesWithJo Liste de dates avec JO
   * @return La liste de dates sans JO, mise à jour avec le retrait de la date courante si nouveau JO arrive.
   */
  private List<Date> assembleList(List<Date> datesWithoutJoFromCache, List<Date> datesWithJo){
    // La journée en cours n'a pas de JO et n'est pas présente dans la liste initiale,
    // elle doit y être ajoutée.
    if(!datesWithoutJoFromCache.isEmpty() && !datesWithJo.isEmpty()){
      datesWithJo.forEach(datesWithoutJoFromCache::remove);
      return datesWithoutJoFromCache;
      // Pas de nouvelles dates à ajouter, la liste d'origine est retournée.
    } else if(!datesWithoutJoFromCache.isEmpty()){
      return datesWithoutJoFromCache;
    }
    // Cas qui ne devrait pas arriver puisque l'on a un parc historique de journées
    // sans JO.
    return Collections.emptyList();
  }





}
