package fr.gouv.lf.engine.service;

import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import co.elastic.clients.elasticsearch.core.search.InnerHitsResult;
import co.elastic.clients.json.JsonData;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.engine.api.model.response.consult.ConsultArticle;
import fr.gouv.lf.engine.api.model.response.consult.ConsultSection;
import fr.gouv.lf.engine.api.model.response.consult.ConsultTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.IFieldManager;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.kali.KaliConfiguration;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class HighlightProcessService {

  private static final Logger logger = LoggerFactory.getLogger(HighlightProcessService.class);
  public static final String MARK_START="<mark>";
  public static final String MARK_END="</mark>";


  /**
   *   highlightProcess modify
   * @param consultResponse
   * @param esHlight
   * @param innerHits
   * @param highlightFieldsConsultation
   * @param highlightNestedFieldsConsultation
   *
   */
  public static void highlightProcess(ConsultTextResponse consultResponse, final Map<String, List<String>> esHlight,
                                      final  Map<String, InnerHitsResult> innerHits,
                                      final ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation,
                                      final ImmutableSet<HighlightFieldConfiguration> highlightNestedFieldsConsultation) {
    // treat global highlight
    if (!esHlight.isEmpty()) {
      highlightFieldsConsultation.stream()
        .filter(hfc -> esHlight.containsKey(hfc.getField().getEsFieldName()))
        .forEach(hfc -> addHighlightToResponse(hfc.getField().getEsFieldName(), esHlight,consultResponse));
    }

    //treat nested Hightlight in innerHits
    if (Objects.nonNull(innerHits) && !innerHits.isEmpty()) {
      HitsMetadata<JsonData> hits = innerHits.get("articles").hits();
      if (Objects.nonNull(hits)) {
        List<Hit<JsonData>> hitsList = hits.hits();
        hitsList.stream()
          .filter(hit -> !hit.highlight().isEmpty())
          .forEach(hit -> {
            checkAndReplaceFieldWithHighLight(consultResponse, highlightNestedFieldsConsultation, hit);
          });
      }
    }
  }


  /**
   *   highlightProcess modify
   * @param consultResponse
   * @param esHlight
   * @param highlightFieldsConsultation
   *
   */
  public static void highlightProcess(IFieldManager consultResponse, final Map<String, List<String>> esHlight,
                                      final ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation) {

    if(!esHlight.isEmpty()) {
      // treat global highlight
      highlightFieldsConsultation.stream()
        .filter(hfc -> esHlight.containsKey(hfc.getField().getEsFieldName()))
        .forEach(hfc -> addHighlightToResponse(hfc.getField().getEsFieldName(), esHlight,consultResponse));
    }

  }

  /*
   * checkAndReplaceFieldWithHighLight checks in the nested Fields that the highlighted field correspond , if any then call the replaceFieldWithHighlight.
   *
   * */
  private static void checkAndReplaceFieldWithHighLight(ConsultTextResponse consultResponse,
                                                        ImmutableSet<HighlightFieldConfiguration> highlightNestedFieldsConsultation,
                                                        Hit<JsonData> hit) {

    //check hit highlight with the nestedHighlightFieldsConfiguration
    if(highlightFieldChecker(highlightNestedFieldsConsultation, hit)) {
      replaceFieldWithHighlight(hit, consultResponse);
    }
  }


  private static boolean highlightFieldChecker(
    ImmutableSet<HighlightFieldConfiguration> highlightNestedFieldsConsultation, Hit<JsonData> hit) {
    return hit.highlight().entrySet().stream()
      .anyMatch(entry -> highlightNestedFieldsConsultation.stream()
        .anyMatch(hlc -> hlc.getField().getEsFieldName().equals(entry.getKey())));
  }

  /*
   * this method replaces the nested field in consultResponse
   *
   * */
  private static  void replaceFieldWithHighlight(Hit<JsonData> hit, ConsultTextResponse consultResponse) {
    Object hitSource = hit.source().to(Object.class);
    if(Objects.isNull(hitSource) && !(hitSource instanceof Map)) {
      logger.error("Object hit.source() en entree de fonction non conforme ou null");
    }

    Map<String, Object> sourceMap = (Map<String, Object>) hitSource;
    Map<String, List<String>> highlightFields = hit.highlight();
    String idArticle = "";
    Optional<String> id = Optional.ofNullable(sourceMap.get("id"))
      .filter(obj -> obj instanceof String)
      .map(obj -> (String) obj);
    if (id.isPresent()) {
      idArticle = id.get();
    } else {
      logger.error("id article non présent dans le json hit");
    }

    List<String> pathCid = new ArrayList<>();
    Optional<List> cid = Optional.ofNullable(sourceMap.get("pathCid"))
      .filter(obj -> obj instanceof List)
      .map(obj -> (List) obj);
    if (id.isPresent()) {
      pathCid = cid.get();
    } else {
      logger.error("pathCid non présent dans le json hit");
    }

    // articles treatment
    Set<ConsultArticle> articles = consultResponse.getArticles();
    if(!idArticle.isEmpty() && !articles.isEmpty()) {
      articleTreatment(idArticle, articles,highlightFields);
    }

    //sections treatment
    Set<ConsultSection> sections = consultResponse.getSections();
    if(!sections.isEmpty()) {
      sectionTreatment(idArticle,pathCid, sections,highlightFields);
    }

  }


  private static void sectionTreatment(String idArticle, List<String> pathCid, Set<ConsultSection> sections, Map<String, List<String>> highlightFields) {
    sections.stream()
      .filter(section -> pathCid.stream()
        .anyMatch(cid -> StringUtils.equals(section.getCid(),cid)))
      .forEach(section -> {
          highlightFields.forEach((key, value) -> section.fieldSetter(key, getFirstFragmentText(value)));

          if(!section.getArticles().isEmpty()) {
            articleTreatment(idArticle, section.getArticles(), highlightFields);
          }
          if(!section.getSections().isEmpty()) {
            sectionTreatment(idArticle, pathCid, section.getSections(), highlightFields);
          }
        }
      );
  }


  private static void articleTreatment(String idArticle, Set<ConsultArticle> articles, Map<String, List<String>> highlightFields) {
    List<String> highlightFieldsList = new ArrayList<>();
    String fond = idArticle.split("ARTI")[0];
    if (fond.equals("KALI")) {
      highlightFieldsList.addAll(KaliConfiguration.HIGHLIGHT_NESTED_FIELDS_LIST_CONSULTATION);
    }

    articles.stream()
      .filter(article -> StringUtils.equals(article.getId(),idArticle))
      .forEach(article ->
        highlightFields.forEach((key, value) ->
          article.fieldSetter(key, highlightFieldsList.contains(key) ? getAllFragmentsText(value) : getFirstFragmentText(value))
        )
      );

  }

  /*
   * addHighlightToResponse
   *
   * */

  private  static void addHighlightToResponse(String field, Map<String, List<String>> esHlight, IFieldManager consultResponse) {

    List<String> highlightedField = esHlight.get(field);
    if(Objects.nonNull(highlightedField)) {
      //Correction des highlights sur les numéros d'article
      List<String> correctedFragmentTexts = correctHighlight(highlightedField);
      if(!correctedFragmentTexts.isEmpty()) {
        correctedFragmentTexts.stream().
          filter(Objects::nonNull)
          .forEach(fragment -> consultResponse.fieldSetter(field,fragment));
      }

    }
  }

  /**
   * Cette Méthode a été conçu pour répondre au besoin du mantis 13845, sur des soucis de highlight lors de la consultation sur les numéros d'article
   * Le highlight été fait partiellement ex: <mark>L. 211</mark>-5.
   * L'objectif derrière cette méthode est de justement corriger ce highlight mal fait par elasticsearch (limitation elastic)
   * en venant déplacer la balise </mark> à la fin du numéro.
   * */
  public static List<String> correctHighlight(List<String> highlightedField) {
    List<String> listFragmentTexts = new ArrayList<>();
    if(highlightedField != null && !highlightedField.isEmpty()) {
      // pour chaque fragment on va venir corriger le highlight
      for (String text :highlightedField) {
        // on récupère le nombre de balise à corriger pour optimiser l'algorithme pour info un highlight mal fait sur un numéro d'article
        // se traduit par <mark>L. 211</mark>-1 à <mark>L. 211</mark>-3, l'objectif est de déplacer la balise de fin pour corriger le highlight
        //mal fait côté elasticsearch c'est une limitation.

        //pattern de droite </mark>-  pour corriger tous les highlight de type <mark>L. 211</mark>-5.
        int nbBaliseACorrigerPatternDroit = StringUtils.countMatches(text, MARK_END + "-");
        for (int i = 0; i < nbBaliseACorrigerPatternDroit; i++) {
          text = getHighlight(text,MARK_END+"-");
        }
        //pattern gauche -</mark> pour corriger tous  les highlight de type <mark>L. 211-</mark>5.
        int nbBaliseACorrigerPatternGauche = StringUtils.countMatches(text, "-"+MARK_END);
        for (int i = 0; i < nbBaliseACorrigerPatternGauche; i++) {
          text = getHighlight(text,"-"+MARK_END);
        }
        // pour corriger tous les highlight de type <mark>retraite</mark><br/>64514 [...] par <mark>retraite</mark> <br/>64514 [...]
        text = text.replaceAll(MARK_END+"<", MARK_END+ " <");

        // Pour corriger les highlight de type <br clear='none'/><mark>Dans</mark> [...] Mantis 17668
        text = text.replaceAll(">"+MARK_START, "> "+MARK_START);

        // pour corriger tous les highlight de type <mark>D 21</mark>4 [...]
        text = ResponseTransformer.computeMarkHighlight(text);
        listFragmentTexts.add(text);
      }
    }
    return  listFragmentTexts;
  }

  /**Cette méthode est le coeur de l'algorithme qui permet le déplacement de la balise </mark> pour corriger les numéros d'article.
   * */
  private static String getHighlight(String text,String pattern){
    StringBuilder stringBuilder = new StringBuilder();
    //récupération de la position du pattern
    int index = text.indexOf(pattern);
    //si le pattern passé en paramètre correspond à celui de -</mark> alors on rajoute +1 à la position pour garder la tiret.
    if(pattern.equals("-"+MARK_END)){
      index += 1;
    }
    // On découpe la phrase jusqu'à l'index ensuite on redécoupe pour enlever la balise </mark> (c'est le fait de faire une substring avec un end sur la position 7)
    String tempText = StringUtils.substring(StringUtils.substring(text, index),7);
    //Ensuite on commence la correction en concaténant les morceaux.
    //on prend tout le text de la position de départ (0) jusqu'à l'index qui correspond à </mark>
    stringBuilder.append(StringUtils.substring(text, 0, index));
    //ensuite on concatene avec le bout qui n'est pas bien highlighté, pour celà on fait appelle à la méthode findFirstChar pour savoir où est ce qu'on s'arrête
    int indexFirstChar = tempText.indexOf(findFirstChar(tempText));
    stringBuilder.append(StringUtils.substring(tempText, 0, indexFirstChar));
    //ensuite on concatene avec la balise fermante </mark>
    stringBuilder.append(MARK_END);
    //finalement en rajoute ce qui reste du texte à partir de là méthode findFirstChar.
    stringBuilder.append(StringUtils.substring(tempText, indexFirstChar));
    return stringBuilder.toString();

  }

  /**Cette Méthode renvoie le premier caractère d'une liste de caractère trouvé dans une chaine de caractère
   * Ceci a pour but de savoir où arrêter la balise de highlight
   * */
  private static char findFirstChar(String str) {
    // Liste des caractères à ne pas highlighter et devant lesquels on est censé s'arrêter.
    List<Character> characterList = List.of(' ',',','.','<','!','?',';','(',')','[',']','{','}','°','&');
    for (char c : str.toCharArray())
      if (characterList.contains(c))
        return c;
    return 0;
  }

  /*
   * method that returns the first text of a fragment
   * */
  private static String getFirstFragmentText(List<String> fragmentTexts) {
    if(Objects.nonNull(fragmentTexts) && !fragmentTexts.isEmpty()) {
      //correct the highlight for article number
      List<String> correctedFragmentTexts = correctHighlight(fragmentTexts);
      return correctedFragmentTexts.getFirst();
    }

    return StringUtils.EMPTY;
  }

  /*
   * method that returns all the text of a fragment
   * */
  private static String getAllFragmentsText(List<String> list) {
    if(Objects.nonNull(list) && !list.isEmpty()) {
      List<String> correctedFragmentTexts = correctHighlight(list);
      return correctedFragmentTexts.toString();
    }
    return StringUtils.EMPTY;
  }
}
