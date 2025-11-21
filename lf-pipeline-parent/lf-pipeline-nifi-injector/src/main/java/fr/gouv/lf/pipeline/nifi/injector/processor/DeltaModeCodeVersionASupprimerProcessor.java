package fr.gouv.lf.pipeline.nifi.injector.processor;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.json.JsonpUtils;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.nifi.annotation.behavior.*;
import org.apache.nifi.annotation.behavior.InputRequirement.Requirement;
import org.apache.nifi.annotation.documentation.CapabilityDescription;
import org.apache.nifi.annotation.documentation.Tags;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

// @formatter:off
@InputRequirement(Requirement.INPUT_REQUIRED)
@CapabilityDescription("Construit une requête Elasticsearch permettant de supprimer les textes de "
  + "code qui n'existent plus suite au passage d'un mode delta. Pour cela, le processeur "
  + "définit une requête pour trouver toutes les version du texte (avec son id) dont les dates "
  + "de versions sont en chevauchement avec la liste des périodes impactées par le mode Delta "
  + "et dont la date de début de version ne fait pas partie des nouvelles versions calculées "
  + "par le processeur DateProcessor.")
@Tags({ "Elasticsearch", "suppression", "delta" })
@ReadsAttributes({
  @ReadsAttribute(
    attribute = AbstractSimpleProcessor.LISTE_PERIODES_MODE_DELTA_ATTRIBUTE,
    description = "Liste des périodes impactées par le mode delta pour ce texte. "
      + "Elle est calculée par le processeur DeltaModeAnalyseArchiveIndexProcessor."),
  @ReadsAttribute(
    attribute = AbstractSimpleProcessor.MODE_DELTA_ATTRIBUTE,
    description = "Permet de savoir si nous traitons bien un mode delta."),
  @ReadsAttribute(
    attribute = AbstractSimpleProcessor.NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE,
    description = "Liste des périodes des nouvelles versions du code qui seront recalculées "
      + "par les processeurs de calcul de versions de code. Elle définit par le processeur "
      + "DateProcessor."),
  @ReadsAttribute(
    attribute = AbstractSimpleProcessor.ID_ATTRIBUTE,
    description = "Identifiant du texte de code") })
@WritesAttributes({
  @WritesAttribute(
    attribute = AbstractSimpleProcessor.INDEX_TYPE_ATTRIBUTE,
    description = "index provenant de l'enum fr.gouv.lf.commons.impl.enums.EsIndexEnum sur lequel exécuter la requête de suppression."),
  @WritesAttribute(
    attribute = AbstractSimpleProcessor.ELASTIC_QUERY,
    description = "Requête Elasticsearch de suppression à exécuter par DeleteElasticDataProcessor") })
// @formatter:on
public class DeltaModeCodeVersionASupprimerProcessor extends AbstractSimpleProcessor {

  private static final Logger logger = LoggerFactory.getLogger(DeltaModeCodeVersionASupprimerProcessor.class);

  private static final String ELASTIC_ID_FIELD = "id";
  private static final String ELASTIC_DATE_DEBUT_VERSION_FIELD = "dateDebutVersion";
  private static final String ELASTIC_DATE_FIN_VERSION_FIELD = "dateFinVersion";
  private static final EsIndexEnum ELASTIC_INDEX_LEGI = EsIndexEnum.DATA_NEXT_LEGI;
  private static final EsIndexEnum ELASTIC_INDEX_SOMMAIRE = EsIndexEnum.DATA_NEXT_SOMMAIRE;
  private static final String DELETE_QUERY_FORMAT = "{\"query\": %s }";
  public static final JacksonJsonpMapper MAPPER = new JacksonJsonpMapper();

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {
    FlowFile flowFile = session.get();
    traceur.logMarqueurIn(this.getClass().getName(), flowFile);
    if (flowFile == null) {
      return;
    }
    // Stoppe le traitement si nous ne sommes pas en mode delta
    String attribute = flowFile.getAttribute(MODE_DELTA_ATTRIBUTE);
    if (StringUtils.isBlank(attribute)) {
      logger.warn("ce processeur est réservé pour le mode delta.");
      traceur.logErreur(this.getClass().getName(), flowFile);
      session.transfer(flowFile, ERROR);
    } else {
      FlowFile sommaireFlowFile = session.create();
      String identifiantTexte = flowFile.getAttribute(ID_ATTRIBUTE);
      try {
        Set<DatePeriod> listesPeriodesModeDelta = deserializePeriodesSet(flowFile,
          LISTE_PERIODES_MODE_DELTA_ATTRIBUTE);
        Set<DatePeriod> nouvellesVersionCode = deserializePeriodesSet(flowFile,
          NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE);
        if (CollectionUtils.isEmpty(listesPeriodesModeDelta)
          || StringUtils.isBlank(identifiantTexte)) {
          logger.error(
            "mauvais appel au processeur car l'identifiant de texte n'est par founi, ou la liste des périodes du mode delta est vide.");
          traceur.logErreur(this.getClass().getName(), flowFile);
          session.transfer(flowFile, ERROR);
          session.transfer(sommaireFlowFile, ERROR);
        } else {
          Set<String> identifiantsNouvellesVersionsCode = convertPeriodesVersionTexteEnIdentifiantVersionTexte(
            identifiantTexte, nouvellesVersionCode);

          // DATA_NEXT_LEGI
          BoolQuery deleteQuery = createDeleteQuery(identifiantTexte, listesPeriodesModeDelta, identifiantsNouvellesVersionsCode);
          session.putAttribute(flowFile, AbstractSimpleProcessor.INDEX_TYPE_ATTRIBUTE, ELASTIC_INDEX_LEGI.toString());
          session.putAttribute(flowFile, AbstractSimpleProcessor.ELASTIC_QUERY, String.format(DELETE_QUERY_FORMAT,
            JsonpUtils.toJsonString(deleteQuery._toQuery(), MAPPER)
              .replaceAll("\n", "").replaceAll("[ ]{2,}", "")));

          traceur.logMarqueurOut(this.getClass().getName(), flowFile);

          session.transfer(flowFile, SUCCESS);

          // DATA_NEXT_SOMMAIRE
          BoolQuery deleteQuerySommaire = createDeleteQuery(identifiantTexte,
            listesPeriodesModeDelta, identifiantsNouvellesVersionsCode);
          session.putAttribute(sommaireFlowFile, AbstractSimpleProcessor.INDEX_TYPE_ATTRIBUTE,
            ELASTIC_INDEX_SOMMAIRE.toString());
          session.putAttribute(sommaireFlowFile, AbstractSimpleProcessor.ELASTIC_QUERY, String.format(DELETE_QUERY_FORMAT,
              JsonpUtils.toJsonString(deleteQuerySommaire._toQuery(), MAPPER)
                .replaceAll("\n", "").replaceAll("[ ]{2,}", "")));
          traceur.logMarqueurOut(this.getClass().getName(), sommaireFlowFile);
          session.transfer(sommaireFlowFile, SUCCESS);
        }
      } catch (TechnicalException | IllegalArgumentException e) {
        logger.error("Impossible de créer la requête de suppression pour le texte {} : {}",
          identifiantTexte, e.getMessage());
        traceur.logErreur(this.getClass().getName(), flowFile);
        session.transfer(flowFile, ERROR);

        if (sommaireFlowFile != null) {
          traceur.logErreur(this.getClass().getName(), sommaireFlowFile);
          session.transfer(sommaireFlowFile, ERROR);
        }

      }
    }
    session.commit();
  }

  /**
   * Crée une requête elasticsearch qui permettra la recherche des versions de code à supprimer
   *
   * @param identifiantTexte
   *           identifiant du texte pour ajouter en premier lieu un filtre sur les versions de code
   *           dont l'identifiant commence par celui-ci (pour rappel un identifiant de version est
   *           composé de l'identifiant du texte suivi de la date de début de version)
   * @param listesPeriodesModeDelta
   *           liste des périodes impactées par le mode Delta pour ce texte
   * @param identifiantsVersionsCode
   *           liste des identifiants de version de code qui seront recalculées par
   *           {@link ComputeFlatTextProcessor} et {@link TextSummaryProcessor} et ne sont donc pas
   *           à supprimer
   * @return la requête elasticsearch de recherche des versions à supprimer
   */
  private BoolQuery createDeleteQuery(String identifiantTexte, Set<DatePeriod> listesPeriodesModeDelta,
                                      Set<String> identifiantsVersionsCode) {
    logger.debug(
      "Création d'une requête de suppression pour le texte {}, pour les périodes {} en excluant les versions de code {}",
      identifiantTexte, listesPeriodesModeDelta, identifiantsVersionsCode);

    BoolQuery.Builder deleteCodeQuery = QueryBuilders.bool();
    deleteCodeQuery.filter(createCodeIdQuery(identifiantTexte));
    deleteCodeQuery.minimumShouldMatch("1");
    listesPeriodesModeDelta.forEach(datePeriod -> deleteCodeQuery.should(createShouldBeInPeriodQuery(datePeriod)));
    createCodeIdsVersionsQuery(identifiantsVersionsCode).ifPresent(deleteCodeQuery::mustNot);
    return deleteCodeQuery.build();
  }

  /**
   * Génère la liste des identifiants de versions texte depuis un identifiant de texte et un set de
   * période
   *
   * @param identifiantTexte
   *           identifiant du texte
   * @param versionsCode
   *           set des périodes des versions du texte
   * @return un set des identifiants de version de texte au format {identifiant texte}_{date de
   *         début de la période au format dd-MM-yyyy}
   */
  private Set<String> convertPeriodesVersionTexteEnIdentifiantVersionTexte(String identifiantTexte,
                                                                           Set<DatePeriod> versionsCode) {
    return versionsCode.stream()
      .map(datePeriod -> StringUtils.join(identifiantTexte, "_",
        LegifranceDateUtils.getDate(datePeriod.getStart(), "dd-MM-yyyy")))
      .collect(Collectors.toSet());
  }

  /**
   * Génère la clause de recherche sur les identifiants de versions de code
   *
   * @param identifiantsVersionsCode la liste des identifiants
   * @return la requête
   */
  private Optional<IdsQuery> createCodeIdsVersionsQuery(Set<String> identifiantsVersionsCode) {
    Optional<IdsQuery> idsQuery = Optional.empty();
    if (CollectionUtils.isNotEmpty(identifiantsVersionsCode)) {
      idsQuery = Optional.ofNullable(
        IdsQuery.of(builder -> builder
          .values(new ArrayList<>(identifiantsVersionsCode))
        )
      );
    }
    return idsQuery;
  }

  /**
   * Génère la requête de filtre sur les identifiants de version de texte qui commence par
   * l'identifiant de texte fournit en paramètre
   *
   * @param identifiant l'identifiant
   * @return la requête
   */
  private Query createCodeIdQuery(String identifiant) {
    return QueryBuilders.wildcard(
      builder -> builder
        .field(ELASTIC_ID_FIELD)
        .value(identifiant + "*")
    );
  }

  /**
   * Génère la clause de recherche qui filtre les versions de texte qui ont un chevauchement avec
   * le set de périodes indiqués
   *
   * @param datePeriod la période
   * @return bool builder
   */
  private BoolQuery createShouldBeInPeriodQuery(DatePeriod datePeriod) {
    if (datePeriod.getStart() == null || datePeriod.getEnd() == null) {
      throw new IllegalArgumentException(String.format(
        "Impossible de préparer la requête de suppression de version de texte car une période est invalide %s.",
        datePeriod));
    }

    String format = DateTimeFormatter.ISO_ZONED_DATE_TIME.withZone(ZoneId.systemDefault()).format(datePeriod.getStart().toInstant());

    BoolQuery.Builder boolQuery = QueryBuilders.bool();

    Query dateDebutVersionQuery = QueryBuilders.range(
      rb -> rb.date(
        DateRangeQuery.of(
          builder -> builder
            .field(ELASTIC_DATE_DEBUT_VERSION_FIELD)
            .lt(datePeriod.getEnd().toInstant().atZone(ZoneId.of("UTC"))
              .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX")))
        )
      )
    );

    Query dateFinVersionQuery = QueryBuilders.range(
      rb -> rb.date(
        DateRangeQuery.of(
          builder -> builder
            .field(ELASTIC_DATE_FIN_VERSION_FIELD)
            .gte(datePeriod.getStart().toInstant().atZone(ZoneId.of("UTC"))
              .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX")))
        )
      )
    );

    boolQuery.filter(dateDebutVersionQuery).filter(dateFinVersionQuery);
    return boolQuery.build();
  }

}
