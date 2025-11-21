package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.ParameterizedType;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.model.ArticleXml;

/**
 * Construit une entité à partir d'un fichier xml Instancier à chaque
 * utilisation pour la lecture d'un nouveau fichier
 *
 * @author gsimonet
 *
 * @param <T> objet construit
 */
public abstract class CustomFileReader<T> {

  /**
   * Logger
   */
  private static Logger logger = LoggerFactory.getLogger(CustomFileReader.class);

  private static final XMLInputFactory xmlInputFactory = XMLInputFactory.newInstance();
  private XMLEventReader xmlEventReader = null;

  private static final String XML_PATH_SEPARATOR = "/";
  protected StringBuilder currentXPath = new StringBuilder();
  private String currentData = StringUtils.EMPTY;

  private static final Pattern IDENTIFIER_PATTERN = Pattern
      .compile("([A-Z]{4})([A-Z]{4})([0-9]{2})([0-9]{2})([0-9]{2})([0-9]{2})([0-9]{2})([0-9]{2})");

  private static final Pattern IDENTIFIER_PATTERN_HASH_LEGI = Pattern
      .compile("([A-Z]{4})([A-Z]{4})([0-9]{2})([0-9]{2})([0-9]{2})([0-9]{2})([0-9]{2})([0-9]{2})([0-9\\-\\_]{0,11})");

  private static final String[] AUTOCLOSABLE_TAG_LIST = new String[] { "br" };
  private static final Pattern START_TAG_PATTERN = Pattern.compile("^<([a-zA-Z0-9]*)( .*)?>$");
  private static final Pattern END_TAG_PATTERN = Pattern.compile("^</([a-zA-Z0-9]*)>$");
  private static final Pattern RENVOI_NUM_PATTERN = Pattern.compile("\\((.*?)\\)");

  private static final String DEFAULT_SPACE_SEPARATOR = " ";

  protected T result = null;

  private  Class<T> persistentClass;

  public T process(String filePath) {
    try (FileInputStream inputStream = new FileInputStream(filePath)) {
      if (inputStream.available() == 0) {
        logger.warn("Fichier vide : {}", filePath);
      } else {
        result = process(inputStream);
      }
    } catch (FileNotFoundException e) {
      throw new TechnicalException("Fichier non trouvé : " + filePath, e);
    } catch (IOException e) {
      throw new TechnicalException("Erreur de lecture du fichier : " + filePath, e);
    }
    return result;
  }

  public T process(InputStream inputStream) {
    init(inputStream);
    read();
    close();
    return result;
  }

  protected void init(InputStream inputStream) {
    try {
      xmlInputFactory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
      xmlInputFactory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
      if (needCoaslescing()) {
        logger.debug("Activation du coaslescing");
        xmlInputFactory.setProperty(XMLInputFactory.IS_COALESCING, true);
      }
      xmlEventReader = xmlInputFactory.createXMLEventReader(inputStream);
    } catch (XMLStreamException e) {
      throw new TechnicalException("Format invalide", e);
    }
  }

  protected void read() {
    while (xmlEventReader.hasNext()) {
      try {
        XMLEvent nextEvent = xmlEventReader.nextEvent();
        currentData = StringUtils.EMPTY;

        switch (nextEvent.getEventType()) {
        case XMLEvent.START_ELEMENT:
          currentXPath.append(XML_PATH_SEPARATOR).append(nextEvent.asStartElement().getName().getLocalPart());
          manageStartElement(nextEvent);

          break;
        case XMLEvent.END_ELEMENT:
          manageEndElement(nextEvent);

          currentXPath = new StringBuilder(StringUtils.substringBeforeLast(currentXPath.toString(),
              XML_PATH_SEPARATOR + nextEvent.asEndElement().getName().getLocalPart()));
          break;
        case XMLEvent.CHARACTERS:
          currentData = nextEvent.asCharacters().getData();
          if (StringUtils.isNotBlank(currentData)) {
            manageCharacters();
          }
          break;
        default:
          break;
        }

      } catch (XMLStreamException e) {
        throw new TechnicalException("Impossible de lire le contenu du fichier xml", e);
      }
    }

  }

  protected void close() {
    try {
      if (xmlEventReader != null) {
        xmlEventReader.close();
      }
    } catch (XMLStreamException e) {
      logger.error("L'event reader est déjà fermé");
    }
  }

  public abstract void manageCharacters();

  public abstract void manageStartElement(XMLEvent nextEvent);

  public abstract void manageEndElement(XMLEvent nextEvent);

  protected boolean match(String pattern) {
    return currentXPath.toString().matches(pattern);
  }

  protected boolean match(String... patterns) {
    if (patterns != null && patterns.length > 0) {
      for (String pattern : patterns) {
        if (currentXPath.toString().matches(pattern)) {
          return true;
        }
      }
    }
    return false;
  }

  protected boolean start(String pattern) {
    String newPattern = String.format("^%s.*$", pattern);
    return currentXPath.toString().matches(newPattern);
  }

  protected boolean start(String... patterns) {
    if (patterns != null && patterns.length > 0) {
      for (String pattern : patterns) {
        if (start(pattern)) {
          return true;
        }
      }
    }
    return false;
  }

  protected boolean equal(String pattern) {
    return currentXPath.toString().equals(pattern);
  }

  protected boolean equal(String... patterns) {
    if (patterns != null && patterns.length > 0) {
      for (String pattern : patterns) {
        if (currentXPath.toString().equals(pattern)) {
          return true;
        }
      }
    }
    return false;
  }

  protected boolean match(Pattern pattern) {
    return pattern.matcher(currentXPath.toString()).matches();
  }

  protected boolean match(Pattern... patterns) {
    if (patterns != null && patterns.length > 0) {
      for (Pattern pattern : patterns) {
        if (pattern.matcher(currentXPath.toString()).matches()) {
          return true;
        }
      }
    }
    return false;
  }

  public Long getAttributeAsLong(Attribute attribute) {
    if (attribute != null && StringUtils.isNotEmpty(attribute.getValue())) {
      return Long.valueOf(attribute.getValue());
    }
    return null;
  }

  public Long getCurrentDataAsLong() {
    if (!StringUtils.isBlank(currentData)) {
      return Long.valueOf(currentData);
    }
    return null;
  }

  public Integer getCurrentDataAsInteger() {
    if (!StringUtils.isBlank(currentData)) {
      return Integer.valueOf(currentData);
    }
    return null;
  }

  public Date getCurrentDataAsDate() {
    if (!StringUtils.isBlank(currentData)) {
      return LegifranceDateUtils.asDate(currentData);
    }
    return null;

  }

  public Boolean getCurrentDataAsBoolean() {
    if (!StringUtils.isBlank(currentData)) {
      return Boolean.valueOf(currentData);
    }
    return null;
  }

  public String getCurrentDataAsText() {
    return currentData;
  }

  public String getCurrentRenvoiAsText() {
    StringBuilder currentRenvoiNum = new StringBuilder();
    Matcher matcher = RENVOI_NUM_PATTERN.matcher(currentData);
    while (matcher.find()) {
      currentRenvoiNum.append("("+matcher.group(1)+")");
    }
    return currentRenvoiNum.toString();
  }

    /**
     * Retourne la balise de départ sous forme de chaine de caractères
     *
     * @param startElement La balise de départ
     * @return La balise de départ sous forme de chaine de caractères
     */
    public String getTagAsString(StartElement startElement) {
      // Si la balise contient des attributs, un traitement alternatif est nécessaire
      // pour ne pas perdre d'information.
      if (startElement.getAttributes() != null && startElement.getAttributes().hasNext()) {
        return getTagWithAttributesAsString(startElement);
      }
      String openTag = startElement.toString();
      Matcher matcher = START_TAG_PATTERN.matcher(openTag);
      if (matcher.find() && StringUtils.equalsAny(matcher.group(1), AUTOCLOSABLE_TAG_LIST)) {
        if (StringUtils.isBlank(matcher.group(2))) {
          openTag = String.format("<%s/>", matcher.group(1));
        } else {
          openTag = String.format("<%s%s/>", matcher.group(1), matcher.group(2));
        }
      }
      return openTag;
    }

    /**
     * Retourne la balise de départ sous forme de chaine de caractères dans le cas
     * particulier où la balise contient des attributs.
     *
     * @param startElement La balise de départ avec des attributs
     * @return La balise de départ sous forme de chaine de caractères
     */
    private static String getTagWithAttributesAsString(StartElement startElement) {
      // Ce builder va permettre de reconstruire la chaine de caractère complète
      // de la balise StartElement.
      // Exemple : builder = ""
      StringBuilder builder = new StringBuilder();

      // Exemple : builder = "<baliseName"
      String baliseName = startElement.getName().getLocalPart();
      builder.append("<").append(baliseName);

      Iterator<Attribute> attributes = startElement.getAttributes();
      while (attributes.hasNext()) {
        Attribute attribute = attributes.next();
        // Les attributs sont réintégrés en utilisant des guillements échapés.
        // Exemple : builder = "<baliseName attribute=\"=value\""
        builder.append(" ")
            .append(attribute.getName().getLocalPart())
            .append("=\"")
            .append(attribute.getValue())
            .append("\"");
      }

      // Vérifie si la balise est dans la liste des balises auto-fermantes
      // Exemple : builder = "<baliseName attribute=\"=value\" /"
      if (Arrays.asList(AUTOCLOSABLE_TAG_LIST).contains(baliseName)) {
        builder.append(" /");
      }

      // Exemple : builder = "<baliseName attribute=\"=value\">"
      // Exemple : builder = "<baliseName attribute=\"=value\" />" (cas balise auto-fermantes)
      builder.append(">");
      return builder.toString();
    }

  public String getTagAsString(EndElement endElement) {
    String closeTag = endElement.toString();

    Matcher matcher = END_TAG_PATTERN.matcher(closeTag);
    if (matcher.find() && StringUtils.equalsAny(matcher.group(1), AUTOCLOSABLE_TAG_LIST)) {
      closeTag = StringUtils.EMPTY;
    }
    return closeTag;
  }

  public void appendText(StringBuilder sb, String newString) {
    if (sb.length() > 0) {
      sb.append(DEFAULT_SPACE_SEPARATOR);
    }
    sb.append(StringUtils.trim(newString));
  }

  public String appendAndReturnText(String origin, String newString) {
    StringBuilder sb;
    if (origin != null) {
      sb = new StringBuilder(origin);
    } else {
      sb = new StringBuilder();
    }
    appendText(sb, newString);
    return sb.toString();
  }

  public static String idToUrl(String id) {
    String url = StringUtils.EMPTY;
    Matcher m = IDENTIFIER_PATTERN.matcher(id);
    if (m.matches()) {
      for (int i = 1; i <= m.groupCount() - 1; i++) {
        url += "/" + m.group(i);
      }
    }
    url += "/" + id + ".xml";
    return url;
  }

  /**
   * Crée une URL vers le fichier pointé par l'id et termine son extension
   *
   * @param id        Identifiant de l'élément
   * @param extension Extension de fin
   * @return Le chemin vers l'élément, avec l'extension donné
   */
  public static String idToUrl(String id, String extension) {
    String url = StringUtils.EMPTY;
    Matcher m = IDENTIFIER_PATTERN.matcher(id);

    if (extension != null && !extension.startsWith(".")) {
      extension = "." + extension;
    }

    if (m.matches()) {
      for (int i = 1; i <= m.groupCount() - 1; i++) {
        url += "/" + m.group(i);
      }
    }
    url += "/" + id + extension;
    return url;
  }

  /**
   * Crée une URL vers le fichier pointé par l'id de hash et termine son extension
   *
   * @param id        Identifiant de l'élément
   * @param extension Extension de fin
   * @return Le chemin vers l'élément, avec l'extension donné
   */
  public static String idToHashUrl(String id, String extension) {
    String url = StringUtils.EMPTY;
    Matcher m = IDENTIFIER_PATTERN_HASH_LEGI.matcher(id);

    if (extension != null && !extension.startsWith(".")) {
      extension = "." + extension;
    }

    if (m.matches()) {
      for (int i = 1; i <= m.groupCount()-1; i++) {
        url += "/" + m.group(i);
      }
    }
    url += "/" + id + extension;
    return url;
  }

  /**
   * Methode permettant d'activer la propriete de coaslescing de l'XMLInputFactory,
   * utile pour la recuperation de certains contenus de balises, tel que les ACT_PRO
   * des KALIARTI, mappes avec {@link ArticleXml}
   *
   * @return {@code true} si la propriete de coaslescing de l'XMLInputFactory doit
   * etre activee, {@code false} sinon.
   */
  @SuppressWarnings("unchecked")
  private boolean needCoaslescing() {
    this.persistentClass = (Class<T>) ((ParameterizedType) this.getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    // Retourne true pour une persistenceClass correspondant a ArticleXml, garantissant
    // l'utilisation du reader d'XML ArticleReader.
    return this.persistentClass != null ? this.persistentClass.isAssignableFrom(ArticleXml.class) : false;
  }

}
