package fr.gouv.lf.engine.util;

import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import org.jsoup.parser.Tag;

import java.util.List;
import java.util.stream.Collectors;

public class TransformUtils {
  private static final String SUSPENSION_POINTS = " [...]";

  public static  List<String> extractEsFieldNameToList(ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation) {
    return highlightFieldsConsultation.stream()
      .map(hlc -> hlc.getField().getEsFieldName())
      .collect(Collectors.toUnmodifiableList());
  }

  /**
   * Tronque le fragment HTML spécifié à la longueur de texte maximale spécifiée.
   *
   * @param fragmentHtml le fragment HTML
   * @param maxTextLength la longueur de texte maximale
   * @param ignoreUrlTagInMaxText permet d'ignorer les liens lors de la comptabilisation des caractères
   * @return le fragment HTML tronqué
   */
  public static String truncateHTML(final String fragmentHtml, int maxTextLength, boolean ignoreUrlTagInMaxText) {
    if (fragmentHtml!= null) {
      Document document = Jsoup.parse(fragmentHtml);
      Element elementSource = document.body();
      Element elementDest = new Element("body");

      truncateHTML(elementSource, elementDest, maxTextLength, ignoreUrlTagInMaxText);

      return elementDest.outerHtml().replace("<body>", "").replace("</body>", "");
    }
    return fragmentHtml;
  }

  /**
   * @param elementSource l'Element source
   * @param elementDest l'Element de destination
   * @param maxTextLength la longueur de texte maximale
   * @param ignoreUrlTagInMaxText permet d'ignorer les liens lors de la comptabilisation des caractères
   */
  private static void truncateHTML(Element elementSource, Element elementDest, int maxTextLength, boolean ignoreUrlTagInMaxText) {
    List<Node> sourceChildren = elementSource.childNodes();
    for (Node sourceChild : sourceChildren) {
      // Si c'est de type Element alors c'est une balise
      if (sourceChild instanceof Element) {
        Element sourceEl = (Element) sourceChild;
        Element destChild = createElement(sourceEl);

        if (ignoreUrlTagInMaxText) {
          if (!StringUtils.equals(sourceEl.tagName(), "a")) {
            int txt = elementDest.text().length();
            if (txt >= maxTextLength) {
              break;
            } else {
              maxTextLength = maxTextLength - txt;
            }
          } else {
            maxTextLength = maxTextLength + sourceEl.text().length();
          }
        } else {
          int txt = elementDest.text().length();
          if (txt >= maxTextLength) {
            break;
          } else {
            maxTextLength = maxTextLength - txt;
          }
        }

        elementDest.appendChild(destChild);

        truncateHTML(sourceEl, destChild, maxTextLength, ignoreUrlTagInMaxText);
      } else if (sourceChild instanceof TextNode) { // Si c'est de type TextNode alors c'est du texte
        int destLeng = elementDest.text().length();
        if (destLeng >= maxTextLength) {
          break;
        }

        TextNode sourceText = (TextNode) sourceChild;
        int txtLeng = sourceText.getWholeText().length();
        if ((destLeng + txtLeng) > maxTextLength) {
          int tmp = maxTextLength - destLeng;
          String txt = sourceText.getWholeText().substring(0, tmp) + SUSPENSION_POINTS;
          TextNode destText = new TextNode(txt);
          elementDest.appendChild(destText);
          break;
        } else {
          TextNode destText = new TextNode(sourceText.getWholeText());
          elementDest.appendChild(destText);
        }
      }
    }
  }

  /**
   * Crée un nouvel Element sans contenu depuis l'Element source
   *
   * @param sourceEl l'Element source
   * @return un nouvel Element identique à l'Element source sans contenu
   */
  private static Element createElement(Element sourceEl) {
    // On récupère le tag
    String sourceTag = sourceEl.tagName();

    // On récupère tous les attributs du tag
    Attributes destAttrs = new Attributes();
    Attributes sourceAttrs = sourceEl.attributes();
    for (Attribute sourceAttr : sourceAttrs) {
      destAttrs.put(sourceAttr);
    }

    return new Element(Tag.valueOf(sourceTag), sourceEl.baseUri(), destAttrs);
  }
}
