package fr.gouv.lf.search.util;

import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.SimpleArticle;
import fr.gouv.lf.commons.impl.model.sommaire.SommaireTexte;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;
import fr.gouv.lf.commons.impl.model.texte.FlatTexteVersion;
import fr.gouv.lf.engine.api.model.response.consult.ConsultTextResponse;
import org.apache.commons.collections4.CollectionUtils;

public class ElasticResponseUtil {

  private ElasticResponseUtil() {
    // NOP utility class
  }

  /**
   * Permet de récupérer le nom du premier critère de la requête auquel le résultat répond. Il faut
   * pour cela que les critères de la requête aient été définis avec des NamedQueries.
   *
   * @param hit
   *           résultat dans lequel rechercher le nom
   * @return le nom du premier critère auquel le résultat a répondu
   * @throws TechnicalException
   *            si le résultat ne contient aucun nom
   */
  public static String extractFirstMatchedQueryName(Hit<?> hit) {
    if (CollectionUtils.isEmpty(hit.matchedQueries())) {
      throw new TechnicalException(String.format(
        "Le résultat de requête [%s] ne contient pas de nom pour indiquer les critères auxquels il repond",
        hit.id())
      );
    }
    return hit.matchedQueries().getFirst();
  }

  /**
   * Transforme la source d'un hit d'article en objet Article
   *
   * @param hit
   *           le hit contenant une source d'article
   * @return l'objet article correspondant à la source
   * @throws TechnicalException
   *            si la déserialisation échoue
   */
  public static Article getArtileFromSource(Hit<JsonData> hit) {
    try {
      return hit.source().to(Article.class);
    } catch (Exception e) {
      throw new TechnicalException("Impossible de désérializer l'objet de type Article");
    }
  }

  /**
   * Transforme la source d'un hit d'article en objet Article
   *
   * @param hit
   *           le hit contenant une source de SimpleArticle
   * @return l'objet simpleArticle correspondant à la source
   * @throws TechnicalException
   *            si la déserialisation échoue
   */
  public static SimpleArticle deserializeSourceAsSimpleArticle(Hit<?> hit) {
    try {
      return JsonData.of(hit.source(), new JacksonJsonpMapper()).to(SimpleArticle.class);
    } catch (Exception e) {
      throw new TechnicalException("Impossible de désérializer l'objet de type SimpleArticle");
    }
  }

  /**
   * Transforme la source d'un hit d'article en objet Article
   *
   * @param hit
   *           le hit contenant une source d'Article
   * @return l'objet simpleArticle correspondant à la source
   * @throws TechnicalException
   *            si la déserialisation échoue
   */

  public static Article deserializeSourceAsArticle(Hit<?> hit) {
    try {
      return JsonData.of(hit.source(), new JacksonJsonpMapper()).to(Article.class);
    } catch (Exception e) {
      throw new TechnicalException("Impossible de désérializer l'objet de type SimpleArticle");
    }
  }

  /**
   * Transforme la source d'un hit de texte en objet FlatTexte
   *
   * @param hit
   *           le hit contenant la source d'un texte
   * @return l'objet article correspondant à la source
   * @throws TechnicalException
   *            si la désérialisation échoue
   */
  public static FlatTexte deserializeSourceAsFlatTexte(Hit<?> hit) {
    try {
      return JsonData.of(hit.source(), new JacksonJsonpMapper()).to(FlatTexte.class);
    } catch (Exception e) {
      throw new TechnicalException("Impossible de désérializer l'objet de type FlatTexte");
    }
  }

  public static FlatTexteVersion deserializeSourceAsFlatTexteVersion(Hit<?> hit) {
    try {
      return JsonData.of(hit.source(), new JacksonJsonpMapper()).to(FlatTexteVersion.class);
    } catch (Exception e) {
      throw new TechnicalException("Impossible de désérializer l'objet de type FlatTexte");
    }
  }

  /**
   * Transforme la source d'un hit de sommaire de code en objet ConsultTextResponse
   *
   * @param hit
   *           le hit contenant la source d'un sommaire de code
   * @return l'objet ConsultTextResponse correspondant à la source
   * @throws TechnicalException
   *            si la désérialisation échoue
   */
  public static ConsultTextResponse deserializeSourceAsConsultTextResponse(Hit<SommaireTexte> hit) {
    try {
      final ConsultTextResponse sommaire = JsonData.of(hit.source(), new JacksonJsonpMapper()).to(ConsultTextResponse.class);
      EtatJuridique etat = EtatJuridique.getEnumFromString(sommaire.getEtat());
      sommaire.setJurisState(etat.getValue());
      sommaire.setTextAbroge(EtatJuridique.ABROGE.equals(etat));
      sommaire.setJurisDate(sommaire.getDateDebutVersion(), sommaire.getDateFinVersion());
      return sommaire;
    } catch (Exception e) {
      throw new TechnicalException("Impossible de désérializer l'objet de type ConsultTextResponse");
    }
  }

}
