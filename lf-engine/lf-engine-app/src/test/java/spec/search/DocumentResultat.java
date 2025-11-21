package spec.search;

import java.util.*;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.common.collect.ImmutableList;
import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.JsonPath;

import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.api.model.response.search.SearchTitle;
import fr.gouv.lf.search.enums.EsField;
import net.minidev.json.JSONArray;

public class DocumentResultat {

  public final String id;
  public final String cid;
  public final String titre;
  public List<String> rawStrings = new ArrayList<>();
  public List<DocumentSection> sections = new ArrayList<>();
  public final boolean hasTitreHighlightMarks;
  public final String titreWithoutHighlightMarks;

  private final String TO_STRING_FORMAT = "| %s | %s |";
  private final String HIGHLIGHT_MARK_REPLACE_PATTERN = "</?mark>";
  private final String HIGHLIGHT_MARK_PATTERN = ".*?</?mark>.*?";
  // initialisation du mapper pour ajouter l'indentation
  private static final ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

  public DocumentResultat(String id, String titre, String cid, List<String> rawStrings,
        List<DocumentSection> sections) {
      this.id = id;
      this.cid = cid;
      this.titre = titre;
      if (rawStrings != null) {
        this.rawStrings = rawStrings;
      }
      if (sections != null) {
        this.sections = sections;
      }
      if (titre.matches(HIGHLIGHT_MARK_PATTERN)) {
        this.hasTitreHighlightMarks = true;
        this.titreWithoutHighlightMarks = titre.replaceAll(HIGHLIGHT_MARK_REPLACE_PATTERN, "");
      } else {
        this.hasTitreHighlightMarks = false;
        this.titreWithoutHighlightMarks = titre;
      }
  }

  public boolean contains(String contained) {
      return rawStrings.stream().filter(s -> s.contains(contained)).findFirst().isPresent();
  }

  @SuppressWarnings("unchecked")
  public static List<DocumentResultat> parseSearchResult(String json) {
      Object document = Configuration.defaultConfiguration().jsonProvider().parse(json);
      JSONArray mapArray = (JSONArray) JsonPath.read(document, "$.hits.hits[*].fields");
      List<DocumentResultat> resultats = new ArrayList<>(mapArray.size());
      mapArray.forEach(m -> resultats.add(mapToResultat((Map<String, Object>) m)));
      return resultats;
  }

  public static List<DocumentResultat> fromTransformedResponse(SearchResponseDTO response, int count) {
      return response.getResults().stream()
        .limit(count)
        .map(DocumentResultat::fromResult)
            .collect(Collectors.toList());
  }

  /**
   * CAS 1 : Méthode pour la structure simple (sans cid).
   * Elle prend une map plate et retourne un tableau de documents.
   */
  public static String transformedMapToJson(Map<String, DocumentResultat> mapResultats) throws JsonProcessingException {
    if (mapResultats == null) return "[]";

    List<Map<String, Object>> documentsList = new ArrayList<>();
    for (Map.Entry<String, DocumentResultat> entry : mapResultats.entrySet()) {
      documentsList.add(convertDocumentToMapNode(entry.getKey(), entry.getValue()));
    }
    return objectMapper.writeValueAsString(documentsList);
  }

  /**
   * CAS 2 : Méthode surchargée pour la structure imbriquée (avec cid).
   * Elle prend une map de map et retourne un tableau de groupes cid.
   */
  public static String transformedMapNestedToJson(Map<String, Map<String, DocumentResultat>> nestedMap) throws JsonProcessingException {
    if (nestedMap == null) return "[]";

    List<Map<String, Object>> cidGroupsList = new ArrayList<>();
    for (Map.Entry<String, Map<String, DocumentResultat>> cidEntry : nestedMap.entrySet()) {
      Map<String, Object> cidNode = new LinkedHashMap<>();
      cidNode.put("cid", cidEntry.getKey());

      List<Map<String, Object>> documentsInCidList = new ArrayList<>();
      for (Map.Entry<String, DocumentResultat> docEntry : cidEntry.getValue().entrySet()) {
        documentsInCidList.add(convertDocumentToMapNode(docEntry.getKey(), docEntry.getValue()));
      }
      cidNode.put("documents", documentsInCidList);
      cidGroupsList.add(cidNode);
    }
    return objectMapper.writeValueAsString(cidGroupsList);
  }

  /**
   * HELPER PRIVÉ : Cœur de la logique de transformation pour UN SEUL document.
   * Cette méthode est réutilisée par les deux méthodes publiques ci-dessus.
   */
  private static Map<String, Object> convertDocumentToMapNode(String id, DocumentResultat document) {
    Map<String, Object> documentNode = new LinkedHashMap<>();
    if (document == null) return documentNode;

    documentNode.put("id", id);
    documentNode.put("titre", document.titre);

    List<Map<String, Object>> sectionsList = new ArrayList<>();
    if (document.sections != null) {
      for (DocumentSection section : document.sections) {
        if (section == null) continue;
        Map<String, Object> sectionNode = new LinkedHashMap<>();
        sectionNode.put("id", section.id);

        List<Map<String, Object>> extractsList = new ArrayList<>();
        if (section.extracts != null) {
          for (SearchExtract extract : section.extracts) {
            if (extract == null) continue;
            Map<String, Object> extractNode = new LinkedHashMap<>();
            extractNode.put("Article", extract.getId());
            extractsList.add(extractNode);
          }
        }
        sectionNode.put("extracts", extractsList);
        sectionsList.add(sectionNode);
      }
    }
    documentNode.put("sections", sectionsList);
    return documentNode;
  }

  private static DocumentResultat fromResult(SearchResult result) {
      Optional<SearchTitle> title = result.getTitles().stream().findFirst();
      String titre = title.map(SearchTitle::getTitle).orElse("");
      String id = title.map(SearchTitle::getId).orElse("");
      String cid = title.map(SearchTitle::getCid).orElse("");
      List<DocumentSection> docSections = result.getSections().stream()
            .map(s -> new DocumentSection(s)).collect(Collectors.toList());
      // TODO rawstrings
      DocumentResultat documentResultat = new DocumentResultat(id, titre, cid,
            ImmutableList.of(id, titre), docSections);
      documentResultat.sections.forEach(s -> s.parent = documentResultat);
      return documentResultat;
  }

  private static DocumentResultat mapToResultat(Map<String, Object> fieldMap) {
      if (fieldMap.containsKey(EsField.TITRE_LONG.getEsFieldName())) {
        return new DocumentResultat(getFieldValue(fieldMap, "id"),
              getFieldValue(fieldMap, EsField.TITRE_LONG.getEsFieldName()), "", rawStrings(fieldMap),
              Collections.emptyList());
      } else if (fieldMap.containsKey(EsField.TITRE_TEXTE.getEsFieldName())) {
        return new DocumentResultat(getFieldValue(fieldMap, "id"),
              getFieldValue(fieldMap, EsField.TITRE_TEXTE.getEsFieldName()), "", rawStrings(fieldMap),
              Collections.emptyList());
      }
      return new DocumentResultat(getFieldValue(fieldMap, "id"),
            getFieldValue(fieldMap, EsField.TITRE_SEARCH.getEsFieldName()), "", rawStrings(fieldMap),
            Collections.emptyList());
  }

  private static List<String> rawStrings(Map<String, Object> fieldMap) {
      List<String> rawStrings = fieldMap.entrySet().stream()
            .flatMap(o -> ((JSONArray) o.getValue()).stream()).map(Object::toString)
            .collect(Collectors.toList());
      rawStrings.addAll(fieldMap.keySet());
      return rawStrings;
  }

  private static String getFieldValue(Map<String, Object> fieldMap, String fieldName) {
      return ((JSONArray) fieldMap.get(fieldName)).get(0).toString();
  }

  @Override
  public String toString() {
      return String.format(TO_STRING_FORMAT, id, titre);
  }

  public record JsonEntry(String id, String titre) {
  }
}
