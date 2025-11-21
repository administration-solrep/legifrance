package spec.search;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.concordion.api.BeforeSpecification;
import org.concordion.api.extension.Extension;
import org.concordion.ext.StoryboardExtension;
import org.concordion.ext.storyboard.CardResult;
import org.concordion.ext.storyboard.StockCardImage;
import org.concordion.integration.junit4.ConcordionRunner;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.rules.SpringClassRule;
import org.springframework.test.context.junit4.rules.SpringMethodRule;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import co.elastic.clients.elasticsearch.core.SearchRequest;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchTitle;
import fr.gouv.lf.engine.service.SearchService;
import fr.gouv.lf.search.execution.MultiRequest;
import fr.gouv.lf.search.util.BoostConfiguration;
import spec.dto.FiltreDTO;
import spec.extension.MainStatExtension;
import spec.extension.MarkdownStatExtension;

/**
 * Classe de base pour toutes les fixtures de test Concordion.
 *
 * Cette classe a pour rôle de centraliser l'ensemble des implémentations et des méthodes
 * génériques qui sont partagées par les différentes fixtures spécifiques du projet.
 *
 * <b>Note sur l'intégration JUnit :</b>
 * Ce projet utilise l'annotation {@code @RunWith(ConcordionRunner.class)} de JUnit 4.
 * Une analyse de l'artefact {@code concordion:4.0.1} utilisé dans notre environnement
 * a révélé l'absence des classes d'intégration pour JUnit 5. Une migration vers
 * {@code @ExtendWith(ConcordionExtension.class)} sera à envisager lorsque l'artefact
 * standard de Concordion sera disponible.
 *
 * @see org.concordion.integration.junit4.ConcordionRunner
 */
@RunWith(ConcordionRunner.class)
@ContextConfiguration(classes = BoostConfiguration.class)
public class SearchFixture {

  @ClassRule
  public static final SpringClassRule SPRING_CLASS_RULE = new SpringClassRule();

  @Rule
  public final SpringMethodRule springMethodRule = new SpringMethodRule();

  private static final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping()
    .registerTypeAdapter(SearchRequest.Builder.class, getSearchSourceBuilderAdapter())
    .registerTypeAdapter(Date.class, getDateAdapter()).create();

  private static SearchService searchService;
  public static Map<String, String> totaux;

  // Compteurs pour le pourcentage de chaque cas de test
  private int assertionsTotales;
  private int assertionsReussies;

  @Extension
  private StoryboardExtension storyboard = new StoryboardExtension();

  @Extension
  private MainStatExtension mainStatExtension = new MainStatExtension();

  @Extension
  private MarkdownStatExtension markdownStatExtension = new MarkdownStatExtension();

  @BeforeSpecification
  public static void setup() throws InterruptedException {
    TestSuiteSetup.setup();
    searchService = TestSuiteSetup.searchService.get();
    totaux = TestSuiteSetup.totaux;
  }

  public SearchFixture() {}

  @Before
  public void initialiserAvantChaqueTest() {
    this.assertionsTotales = 0;
    this.assertionsReussies = 0;
  }

  public boolean containsDocumentId(LinkedHashMap<String, DocumentResultat> resultats, String id, boolean isExpected) {
    boolean result = resultats != null && resultats.containsKey(id);
    addResult(result, isExpected);
    return result;
  }

  /**
   * Vérifie si un article est contenu dans les résultats de recherche par son id
   *
   * @param nestedResults La map imbriquée représentant la structure de données complète.
   * @param id           Le 'id' de l'article à rechercher.
   * @param isExpected   A true si le test est sur un texte attendu. On différencie avec texte non-attendu
   * @return              true si le 'cid' est trouvé, sinon false.
   */
  public boolean containsArticleId(Map<String, Map<String, DocumentResultat>> nestedResults, String id, boolean isExpected) {
    // Retourne faux immédiatement si les entrées sont invalides pour éviter les erreurs.
    if (id == null || nestedResults == null || nestedResults.isEmpty()) {
      return false;
    }
    // Démarre une chaîne de traitement ("stream") sur les valeurs de la map principale.
    boolean result = nestedResults.values().stream()
      // Filtre les maps internes qui pourraient être nulles.
      .filter(Objects::nonNull)
      // Aplatit le flux de maps en un seul flux de DocumentResultat.
      .flatMap(innerMap -> innerMap.values().stream())
      // Filtre les objets DocumentResultat qui pourraient être nuls.
      .filter(Objects::nonNull)
      // Aplatit les listes de sections en un seul flux de sections (gère les listes nulles).
      .flatMap(doc -> doc.sections == null ? Stream.empty() : doc.sections.stream())
      // Filtre les objets DocumentSection qui pourraient être nuls.
      .filter(Objects::nonNull)
      // Aplatit les listes d'extraits en un seul flux d'extraits (gère les listes nulles).
      .flatMap(section -> section.extracts == null ? Stream.empty() : section.extracts.stream())
      // Filtre les objets SearchExtract qui pourraient être nuls.
      .filter(Objects::nonNull)
      // Vérifie si au moins un extrait correspond à l'ID recherché et arrête la recherche si trouvé.
      .anyMatch(extract -> id.equals(extract.getId()));
    addResult(result, isExpected);
    return result;
  }

  /**
   * Vérifie si un 'cid' spécifique existe comme clé dans la map principale.
   *
   * @param nestedResults La map imbriquée représentant la structure de données complète.
   * @param cid           Le 'cid' à rechercher.
   * @param isExpected   A true si le test est sur un texte attendu. On différencie avec texte non-attendu
   * @return              true si le 'cid' est trouvé, sinon false.
   */
  public boolean containsCid(Map<String, Map<String, DocumentResultat>> nestedResults, String cid, boolean isExpected) {
    // Vérifie que les entrées ne sont pas nulles pour éviter les erreurs.
    if (cid == null || nestedResults == null) {
      return false;
    }

    // Utilise la méthode native de la map pour une recherche très efficace.
    // Elle retourne true si une clé correspondant exactement au 'cid' est trouvée.
    boolean result = nestedResults.containsKey(cid);
    addResult(result, isExpected);
    return result;
  }

  /**
   * Cherche si un ID de section spécifique existe au sein de la structure
   * de données imbriquée.
   *
   * @param nestedResults Une map contenant des maps de DocumentResultat.
   * @param sectionId     L'ID de la section à trouver.
   * @param isExpected   A true si le test est sur un texte attendu. On différencie avec texte non-attendu
   * @return              true si l'ID est trouvé, sinon false.
   */
  public boolean containsSectionId(Map<String, Map<String, DocumentResultat>> nestedResults, String sectionId, boolean isExpected) {
    // Vérifie en amont si les données d'entrée sont valides.
    if (sectionId == null || nestedResults == null || nestedResults.isEmpty()) {
      return false;
    }

    // Démarre une chaîne de traitement ("stream") sur la structure de données.
    boolean result = nestedResults.values().stream()

      // Filtre les maps internes qui pourraient être nulles.
      .filter(Objects::nonNull)

      // Aplatit le flux de maps en un seul flux de DocumentResultat.
      .flatMap(innerMap -> innerMap.values().stream())

      // Filtre les objets DocumentResultat qui pourraient être nuls.
      .filter(Objects::nonNull)

      // Aplatit les listes de sections en un seul flux de sections (gère les listes nulles).
      .flatMap(doc -> doc.sections == null ? Stream.empty() : doc.sections.stream())

      // Filtre les objets DocumentSection qui pourraient être nuls.
      .filter(Objects::nonNull)

      // Vérifie si au moins une section correspond à l'ID recherché.
      .anyMatch(section -> sectionId.equals(section.id));
    addResult(result, isExpected);
    return result;
  }

  public boolean isUniqueValue(Map<String, Map<String, DocumentResultat>> nestedResults, boolean isExpected) {
    boolean result = nestedResults.size() == 1;
    addResult(result, isExpected);
    return result;
  }

  /**
   * Calcul du pourcentage de résultat réussi
   */
  public String getPourcentageReussite() {
    if (assertionsTotales == 0) {
      return "0% (0 assertion)";
    }
    double pourcentage = ((double) assertionsReussies / assertionsTotales) * 100;
    return String.format("%.0f%% (%d/%d)", pourcentage, assertionsReussies, assertionsTotales);
  }

  /**
   * Recherche si l'id est le premier de la map
   *
   * @param nestedResults Une map contenant des maps de DocumentResultat.
   * @param cid     L'ID du texte.
   * @return        true si l'ID est trouvé, sinon false.
   */
  public boolean isFirstCid(Map<String, Map<String, DocumentResultat>> nestedResults, String cid, boolean isExpected) {
    Optional<String> firstCid = nestedResults.keySet().stream().findFirst();
    boolean result = false;
    if (firstCid.isPresent() && StringUtils.isNotBlank(cid)) {
      result = cid.equals(firstCid.get());
    }
    addResult(result, isExpected);
    return result;
  }

  private void addResult(boolean result, boolean isExpected) {
    assertionsTotales++;
    if (result == isExpected) {
      assertionsReussies++;
    }
  }

  /**
   * Exécute une requête en passant par le nouveau mode d'exécution avec requêtes primaires et
   * secondaires. a
   *
   * @return une {@link SearchResponseDTO} telle que générée après l'exécution des requêtes et les
   *         transformations pour usage par le front web
   */
  public SearchResponseDTO executeMultiRequest(String jsonRequest) throws IOException {
    return getExecutedMultiRequest(jsonRequest);
  }

  public String getTitle(List<SearchTitle> titles, String id) {
    return titles.stream().filter(t -> t.getId().equals(id)).findAny().map(SearchTitle::getTitle)
      .orElse("");
  }

  public Map<String, Map<String, DocumentResultat>> getMapResultatsCid(String request, int count) throws IOException {
    SearchResponseDTO response = executeMultiRequest(request);
    // --- ÉTAPE A : PRÉPARATION POUR LE JSON CARD ---
    final int jsonCardCount = 10;
    List<DocumentResultat> documentsJsonCard = DocumentResultat.fromTransformedResponse(response, jsonCardCount);
    Map<String, Map<String, DocumentResultat>> mapJsonCard = transformDocumentsResultatToMap(documentsJsonCard);
    addJsonCard("Réponse de la requête", DocumentResultat.transformedMapNestedToJson(mapJsonCard));

    // --- ÉTAPE B : PRÉPARATION DE LA VALEUR DE RETOUR ---
    List<DocumentResultat> documentsResultat = DocumentResultat.fromTransformedResponse(response, count);
    return transformDocumentsResultatToMap(documentsResultat);
  }

  private Map<String, Map<String, DocumentResultat>> transformDocumentsResultatToMap(List<DocumentResultat> documentsResultat) {
    if (documentsResultat == null) {
      return new LinkedHashMap<>();
    }
    // On peut avoir des résultats qui contiennent plusieurs documentsRésultat avec le même Cid.
    return documentsResultat.stream()
      .filter(d -> d.cid != null && d.id != null)
      .collect(Collectors.groupingBy(
        d -> d.cid,
        LinkedHashMap::new, // Fournisseur pour garantir l'ordre de la map externe
        Collectors.toMap(d -> d.id, d -> d, (d1, d2) -> d2,
          LinkedHashMap::new) // Fournisseur pour garantir l'ordre de la map interne
      ));
  }

  public Map<String, DocumentResultat> getMapResultats(String request, int count) throws IOException {
    SearchResponseDTO response = executeMultiRequest(request);
    List<DocumentResultat> documentsResultat = DocumentResultat.fromTransformedResponse(response, count);
    Map<String, DocumentResultat> map = documentsResultat.stream()
      .collect(Collectors.toMap(d -> d.id, d -> d, (d1, d2) -> d2, LinkedHashMap::new));
    addJsonCard("Réponse de la requête", DocumentResultat.transformedMapToJson(map));
    return map;
  }

  /**
   * Recherche les articles dans un DocumentResultat
   */
  public boolean findArticle(Map<String, DocumentResultat> mapResult, String key, String numArticle) {
    DocumentResultat doc = mapResult.get(key);
    if (doc != null) {
      List<String> listArticle = doc.sections.stream()
        .flatMap(section -> section.extracts.stream())
        .map(SearchExtract::getId)
        .toList();
      return listArticle.contains(numArticle);
    }
    return false;
  }

  public boolean isEmptyMapResult(Map<String, DocumentResultat> mapResult) {
    return mapResult == null || mapResult.isEmpty();
  }

  public SearchResponseDTO getRequestResponse(String request) throws IOException {
    return executeMultiRequest(request);
  }

  public long getMapResultatsCount(SearchResponseDTO response) {
    return response.getTotalResultNumber();
  }

  public Map<String, DocumentResultat> getMapResultats(String request) throws IOException {
    return getMapResultats(request, Integer.MAX_VALUE);
  }

  public boolean addJsonCard(String title, String json) {
    storyboard.addNotification(title, "JSON Data", json, "json", StockCardImage.JSON,
      CardResult.SUCCESS);
    return true;
  }

  public SearchRequestDTO getJsonRequestFromFile(String jsonRequest) {
    return gson.fromJson(jsonRequest, SearchRequestDTO.class);
  }

  public String readFile(String requestFile) throws RuntimeException {
    try {
      String file = this.getClass().getResource(requestFile).getFile();
      return FileUtils.readFileToString(new File(file), "UTF-8");
    } catch (Exception e) {
      throw new RuntimeException(
        String.format("Impossible de lire le fichier json %s", requestFile), e);
    }
  }

  /**
   * Crée, exécute et retourne une {@link MultiRequest}
   */
  public SearchResponseDTO getExecutedMultiRequest(String jsonRequest) {
    addJsonCard("SearchRequestDTO", jsonRequest);
    SearchRequestDTO recherche = getJsonRequestFromFile(jsonRequest);
    recherche.getRecherche().setSort("PERTINENCE");
    recherche.getRecherche().setSecondSort("ID_DESC");
    recherche.getRecherche().setOperateur(Operateur.ET);

    SearchResponseDTO responseDTO;
    try {
      responseDTO = searchService.search(recherche);
    } catch (TechnicalException e) {
      throw e;
    } catch (JsonSyntaxException e) {
      throw new TechnicalException("Erreur de syntaxe json", e);
    } catch (Exception e) {
      throw new RuntimeException("Une erreur est survenue", e);
    }
    return responseDTO;
  }

  public boolean isNotBlank(String str) {
    return StringUtils.isNotBlank(str);
  }

  public boolean isEmpty(Collection<?> c) {
    return c.isEmpty();
  }

  public boolean isEmptyMap(Map<?, ?> m) {
    return m.isEmpty();
  }

  private static TypeAdapter<SearchRequest.Builder> getSearchSourceBuilderAdapter() {
    return new TypeAdapter<>() {
      @Override
      public void write(JsonWriter out, SearchRequest.Builder value) throws IOException {
        out.jsonValue(value.toString());
      }

      @Override
      public SearchRequest.Builder read(JsonReader in) throws IOException {
        return null;
      }
    };
  }

  private static TypeAdapter<Date> getDateAdapter() {
    return new TypeAdapter<Date>() {

      @Override
      public void write(JsonWriter out, Date value) throws IOException {
        if (value == null) {
          out.jsonValue("null");
        } else {
          out.jsonValue(Long.toString(value.getTime()));
        }
      }

      @Override
      public Date read(JsonReader in) throws IOException {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");

        JsonToken peek = in.peek();
        switch (peek) {
          case NUMBER:
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(in.nextLong());
            return calendar.getTime();
          case NULL:
            in.nextNull();
            return null;
          case STRING:
            final String dateStr = in.nextString();
            try {
              return formatter.parse(dateStr);
            } catch (ParseException e) {
              throw new RuntimeException(String.format("Unable to parse date %s", dateStr), e);
            }
          default:
            return null;
        }
      }
    };
  }

  public Long getCountResultats(SearchResponseDTO response) {
    return response != null ? response.getTotalResultNumber() : 0;
  }

  public boolean isExpectedResultCounts(SearchResponseDTO response, long expectedResults) {
    return response != null && response.getTotalResultNumber() == expectedResults;
  }

  String[] getPosAndTitle(LinkedHashMap<String, DocumentResultat> resultats, final String cid,
                          int rangStart, int rangEnd) {
    int i = 1;

    if (resultats != null) {
      for (Entry<String, DocumentResultat> entry : resultats.entrySet()) {
        if (i >= rangStart && i <= rangEnd) {
          if (entry.getValue().cid.equals(cid)) {
            return new String[] { Integer.toString(i),
              entry.getValue().titreWithoutHighlightMarks };
          }
          List<DocumentSection> sections = entry.getValue().sections;
          for (DocumentSection s : sections) {
            if (cid.equals(s.id)) {
              return new String[] { Integer.toString(i), s.title };
            }
            for (SearchExtract e : s.extracts) {
              if (cid.equals(e.getId())) {
                return new String[] { Integer.toString(i),
                  String.format("%s / %s / %s",
                    entry.getValue().titreWithoutHighlightMarks, e.getParentTitle(),
                    e.getTitle()) };
              }
            }
          }
        }
        i++;
      }
    }
    return null;
  }

  public String createSimpleQuery(String fond, String typeChamp, String typeRecherche,
                                  String query) throws IOException {
    String template = readFile("/spec/search/fond/template_simple.json");
    String format = String.format(template, fond, typeChamp, query, typeRecherche);
    return escapeJsonSpecialChars(format);
  }

  public String createSimpleQueryWithDate(String fond, String typeChamp, String typeRecherche,
                                          String query) {
    String template = readFile("/spec/search/fond/template_generic_with_date.json");
    String facette = "DATE_VERSION";
    long dateJour = Instant.now().toEpochMilli();
    String format = String.format(template, fond, typeChamp, query, typeRecherche, facette, dateJour);
    return escapeJsonSpecialChars(format);
  }

  public String createLodaQueryWithDate(String fond, String typeChamp, String typeRecherche,
                                          String query) {
    String template = readFile("/spec/search/fond/template_loda_with_date.json");
    String facette = "DATE_VERSION";
    long dateJour = Instant.now().toEpochMilli();
    String format = String.format(template, fond, typeChamp, query, typeRecherche, facette, dateJour);
    return escapeJsonSpecialChars(format);
  }

  public String createSimpleQuery(String fond, String typeChamp, String typeRecherche, String sort,
                                  String query) throws IOException {
    String template = readFile("/spec/search/fond/template_simple_with_sort.json");
    String format = String.format(template, fond, typeChamp, query, typeRecherche, sort);
    return escapeJsonSpecialChars(format);
  }

  public String createSimpleDateFilter(String fond, String recherche, String facette, String date) {
    String template = readFile("/spec/search/fond/template_filtre_date.json");
    String format = String.format(template, fond, recherche, facette, date);
    return escapeJsonSpecialChars(format);
  }

  public String createSimplePeriodFilter(String fond, String recherche, String facette,
                                         String dateDebut, String dateFin){
    String template = readFile("/spec/search/fond/template_filtre_period.json");
    String format = String.format(template, fond, recherche, facette, dateDebut, dateFin);
    return escapeJsonSpecialChars(format);
  }

  public String createSimpleValueFilter(String fond, String recherche, String facette,
                                        String valeur) {
    String template = readFile("/spec/search/fond/template_filtre_values.json");
    String format = String.format(template, fond, recherche, facette, valeur);
    format = format.replace("\\", "\\\\");
    return escapeJsonSpecialChars(format);
  }

  public String createSimpleValuesFilter(String fond, String recherche, String facette,
                                         String valeurs, String separator) {
    String template = readFile("/spec/search/fond/template_filtre_values.json");
    String[] splitValues = StringUtils.split(valeurs, separator);
    String formatedValues = StringUtils.join(splitValues, "\",\"");
    String format = String.format(template, fond, recherche, facette, formatedValues);
    return escapeJsonSpecialChars(format);
  }

  public String createSimpleFilterProximite(String fond, String recherche, String typeRecherche,
                                            String typeChamp, int proximite) {
    String template = readFile("/spec/search/fond/template_proximite.json");
    String format = String.format(template, typeChamp, proximite, recherche, typeRecherche, fond);
    return escapeJsonSpecialChars(format);
  }

  /**
   * Permet d'ajouter plusieurs filtres
   */
  public String createMultipleFilter(String fond, String typeRecherche, String recherche,
                                     String filtres) {
    String template = readFile("/spec/search/fond/template_multi_filtres.json");
    String format = String.format(template, fond, recherche, typeRecherche, filtres);
    return escapeJsonSpecialChars(format);
  }

  public String genererJsonFiltres(String filtre1, String filtre2) {
    // String.join combine les chaînes avec une virgule entre elles
    String contenuDuTableau = String.join(",", Arrays.asList(filtre1, filtre2));
    // On ajoute les crochets pour former un tableau JSON valide
    return "[" + contenuDuTableau + "]";
  }

  public String creerFiltre(String facette, String valeurs) throws JsonProcessingException {
    FiltreDTO filtre = new FiltreDTO(facette, Arrays.asList(valeurs));
    ObjectMapper objectMapper = new ObjectMapper();
    return objectMapper.writeValueAsString(filtre);
  }


  public String getProjectVersion() {
    String path = "META-INF/build-info.properties";
    Properties prop = new Properties();
    String loadedVersion = null;
    try (InputStream in = ClassLoader.getSystemResourceAsStream(path)) {
      if (in != null) {
        prop.load(in);
        loadedVersion = prop.getProperty("build.version");
      }
    } catch (IOException e) {
      return ("Could not retrieve version: " + e.getMessage());
    }
    return Optional.ofNullable(loadedVersion).orElse("Default");
  }

  protected String escapeJsonSpecialChars(String value) {
    if (value == null) {
      return null;
    }
    // Echape les backslashs
    return value.replace("\\", "\\\\");
  }
}
