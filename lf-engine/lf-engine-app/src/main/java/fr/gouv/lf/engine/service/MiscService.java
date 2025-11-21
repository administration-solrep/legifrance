package fr.gouv.lf.engine.service;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.AggregationBuilders;
import co.elastic.clients.elasticsearch._types.aggregations.LongTermsBucket;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.api.model.response.Response;
import fr.gouv.lf.engine.api.model.response.misc.DatesWithNoJoResponse;
import fr.gouv.lf.engine.factory.get.GetDateWithJorfFactory;
import fr.gouv.lf.search.enums.JoPublishedEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Service
public class MiscService extends ElasticService {

  private static final Logger logger = LoggerFactory.getLogger(MiscService.class);

  @Autowired
  private GetService getService;

  private List<Integer> cachedYearsWithoutTable;
  private Response cachedAllDatesWithoutJO;
  private boolean hasAlreadyReceivedOneDailyJo;

  private static final ReadWriteLock cacheLock = new ReentrantReadWriteLock();
  private static final Lock cacheReadLock = cacheLock.readLock();
  private static final Lock cacheWriteLock = cacheLock.writeLock();

  public List<Integer> getYearsWithoutTable() {
    Map<JoPublishedEnum, Boolean> m = this.getService.newJOsHaveBeenPublished();
    boolean hasNewJo = m.get(JoPublishedEnum.HAS_NEW_JO);
    if (cachedYearsWithoutTable != null && !hasNewJo) {
      return cachedYearsWithoutTable;
    }
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_PDF_METADATA });

    searchRequest.query(TermQuery.of(tq -> tq.field("origine").value("TB"))._toQuery());
    searchRequest.aggregations("date", AggregationBuilders.terms(ta -> ta.field("datePubli").size(150)));
    searchRequest.source(sc -> sc.fetch(false));
    searchRequest.size(0);

    SearchResponse<Object> response = serviceGeneral.executeSearch(searchRequest.build(), Object.class);

    Aggregate terms = response.aggregations().get("date");
    List<Integer> existingYears = new ArrayList<>();
    for (LongTermsBucket bucket : terms.lterms().buckets().array()) {
      String key = bucket.keyAsString();

      Calendar date = LegifranceDateUtils.asCalendar(key);
      existingYears.add(date.get(Calendar.YEAR));
    }

    List<Integer> missingYears = new ArrayList<>();
    for (int i = 1869; i <= 2015; i++) {
      if (!existingYears.contains(i)) {
        missingYears.add(i);
      }
    }
    cachedYearsWithoutTable = missingYears;
    return cachedYearsWithoutTable;
  }

  /**
   * Methode permettant de recuperer les dates de journees
   * sans JO.
   *
   * @return L'objet {@link DatesWithNoJoResponse} contenant la liste
   * des dates de journees sans JO.
   */
  public Response getDatesWithoutJo(){
    DatesWithNoJoResponse dwnjr = new DatesWithNoJoResponse();
    // Si le cache des dates de journees sans JO non peuple, on requete
    // afin de recuperer les donnees et peupler le cache.
    if(this.cachedAllDatesWithoutJO == null){
      logger.debug("Calcul des données complètes et mise en cache");
      populateCache(null, null, Boolean.FALSE);
    }
    // Cache peuple, on l'utilise directement.
    logger.debug("Pas de nouvelle recherche, utilisation des données en cache.");
    try {
      cacheReadLock.lock();
      dwnjr = (DatesWithNoJoResponse) this.cachedAllDatesWithoutJO;
    } finally {
      cacheReadLock.unlock();
    }
    return dwnjr;
  }

  /**
   * Methode permettant de recuperer les dates de journees sans JO, en partant d'une date
   * de debut et une date de fin.
   * En cas de recherche de nouveau(x) JO(s) sur la date courante, la transformation des donnees
   * recuperees est adaptee.
   *
   * @param startDate Date de debut de recherche pour les journees avec JO.
   * @param endDate Date de fin de recherche pour les journees avec JO.
   * @param isForRefresh {@code true} s'il s'agit de la completion des donnees sur la journee courante,
   * @{code false} sinon.
   * @return L'objet {@link DatesWithNoJoResponse} contenant la liste des dates de journees sans JO.
   */
  public Response getDatesWithoutJo(Date startDate, Date endDate, boolean isForRefresh) {
    SearchRequest searchRequest = GetDateWithJorfFactory.getInstance().build(startDate, endDate).build();
    SearchResponse<Object> response = serviceGeneral.executeSearch(searchRequest, Object.class);
    return isForRefresh ? GetDateWithJorfFactory.getInstance()
      .transformForRefreshDateWithoutJo(response, this.cachedAllDatesWithoutJO)
      : GetDateWithJorfFactory.getInstance().transform(response);
  }

  /**
   * Methode permettant de construire la liste de dates sans JO, a partir de Napoleon
   * jusqu'a la date courante.
   * Le cache {@code cachedAllDatesWithoutJO} est alimente lors de cette operation.
   */
  // Execution de la méthode lors de la relance du serveur.
  @EventListener(ApplicationReadyEvent.class)
  public void buildListOfDaysWithoutJo() {
    if (this.cachedAllDatesWithoutJO == null) {
      Date startFrom1869 = LegifranceDateUtils.asDate("1869-01-01", LegifranceDateUtils.DEFAULT_FORMAT);
      Date endCurrentDay = LegifranceDateUtils.asDate(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toString(), LegifranceDateUtils.DEFAULT_FORMAT);
      logger.debug("Construction de la liste des dates sans JO depuis le {} jusqu'au {}.", startFrom1869, endCurrentDay);
      populateCache(startFrom1869, endCurrentDay, Boolean.FALSE);
    }
  }

  /**
   * Methode permettant d'effectuer, a une periode donnee par la propriete
   * {@code cron.new.jo.published} de regarder si de nouveau(x) JO(s) sont
   * arrives dans la journee courante.
   */
  @Scheduled(cron = "${cron.new.jo.published}")
  public void checkIfNewJoHasBeenPublished(){
    // On ne fait pas la recherche si on a deja reçu un JO : la date de la journée
    // courante est deja identifiée dès le premier JO reçu.
    if(!this.hasAlreadyReceivedOneDailyJo){
      logger.debug("Vérification si réception de nouveau(x) JO(s).");
      Map<JoPublishedEnum, Boolean> m = this.getService.newJOsHaveBeenPublished();
      boolean isFirstSearchOfJo = m.get(JoPublishedEnum.FIRST_SEARCH_JO_PUBLISHED);
      boolean hasNewJo = m.get(JoPublishedEnum.HAS_NEW_JO);
      if(!isFirstSearchOfJo && hasNewJo){
        // Passage du booléen indiquant si un JO a été reçu dans la journée à true.
        this.hasAlreadyReceivedOneDailyJo = true;
        // Mise à jour du cache avec les données de la journée courante.
        Date currentDay =  LegifranceDateUtils.asDate(LocalDate.now().plusDays(1).toString(), LegifranceDateUtils.DEFAULT_FORMAT);
        Date dayBefore = LegifranceDateUtils.asDate(LocalDate.now().minusDays(1).toString(), LegifranceDateUtils.DEFAULT_FORMAT);
        logger.debug("JO(s) reçu(s) sur la journée courante : complétion de la liste des JOS reçus depuis le {} jusqu'au {}.", dayBefore, currentDay);
        populateCache(dayBefore, currentDay, Boolean.TRUE);
      }
    }
  }

  /**
   * Methode permettant de mettre a jour le contenu des dates sans JO en cache.
   * Un {@link Lock} est positionne afin de proceder a l'ecriture du bloc.
   *
   * @param startDate Date de debut de recherche de date(s) liees / sans JO.
   * @param endDate Date de debut de recherche de date(s)  liees / sans JO.
   * @param isForRefresh {@code true} si on veut mettre a jour la liste avec une recherche
   * sur la journee courante, {@code false} sinon.
   */
  private void populateCache(Date startDate, Date endDate, boolean isForRefresh){
    try {
      cacheWriteLock.lock();
      this.cachedAllDatesWithoutJO =  getDatesWithoutJo(startDate, endDate, isForRefresh);
    } finally {
      cacheWriteLock.unlock();
    }
  }

  /**
   * Retourne la valeur d'enum correspondante seulement si l'alias est connu dans notre code.
   */
  public Optional<EsIndexEnum> aliasToEsIndexEnum(String alias) {
    for (EsIndexEnum current : EsIndexEnum.values()) {
      if (current.getName().equals(alias)) {
        return Optional.of(current);
      }
    }
    return Optional.empty();
  }

}
