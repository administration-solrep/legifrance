package fr.gouv.lf.commons.core.util;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.LinkedList;

import javax.xml.XMLConstants;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import org.apache.commons.lang3.StringUtils;

public class XmlToHtmlUtil {

  private XmlToHtmlUtil() {
  }

  public static String convertXMLtoHTML(String xml, String xslPath) {
      StreamSource xslSource = new StreamSource(XmlToHtmlUtil.class.getResourceAsStream(xslPath));

      if (xml != null && StringUtils.isNotEmpty(xml)) {
        StringWriter sw = new StringWriter();
        StringBuilder result = new StringBuilder();

        try {
            StreamSource xmlSource = new StreamSource(new StringReader(xml));
            TransformerFactory factory = TransformerFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            Transformer transformer = factory.newTransformer(xslSource);
            transformer.transform(xmlSource, new StreamResult(sw));
            result.append(fixAutoclosingTag(sw.toString()));
        } catch (Exception e) {
            return StringUtils.EMPTY;
        }
        return result.toString();
      } else {
        return StringUtils.EMPTY;
      }

  }

  /**
   * Permet de remplacer toutes les balises autofermantes d'un HTML par leurs equivalents ouvert/fermé
   *
   * @param rawHtml
   * @return
   */
  public static String fixAutoclosingTag(String rawHtml) {

      String fixedHTML = rawHtml;
      String[] split = rawHtml.split("<");
      LinkedList<String> tagsToFix = new LinkedList<>();

      for (String currentTag : split) {
        int indexEnd = currentTag.indexOf("/>");
        if (indexEnd > -1) {
            tagsToFix.add(currentTag.substring(0, (indexEnd)));
        }
      }

      for (String tag : tagsToFix) {
        fixedHTML = fixedHTML.replaceAll("<" + tag + "/>", "<" + tag + "></" + tag + ">");
      }

      return fixedHTML;
  }

}
