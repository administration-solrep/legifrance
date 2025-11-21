package fr.gouv.lf.pipeline.injector.core.reader;

import static org.junit.Assert.assertEquals;

import java.io.StringReader;
import java.util.Arrays;
import java.util.Collection;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

@RunWith(value = Parameterized.class)
public class CustomFileReaderTest {
    // on utilise ArticleReader car CustomFileReader est une classe abstraite
    private ArticleReader articleReader;
    private static XMLEventReader eventReader;
    private static XMLInputFactory factory;

    /* ----------------------------------
     * Variables paramètres cas de test
     * ----------------------------------
     */
    private String xmlEntrante;
    private String resultatAttendu;

    public CustomFileReaderTest(String xmlEntrante, String resultatAttendu) {
      this.xmlEntrante = xmlEntrante;
      this.resultatAttendu = resultatAttendu;
    }

    @Before
    public void setUp() throws XMLStreamException {
        this.articleReader = new ArticleReader();
        factory = XMLInputFactory.newInstance();

    }

    @Parameterized.Parameters(name = "{index}: input({1}) output({2})")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {
                  "<tr><td>test 1</td><td>test 2</td></tr>",
                  "<tr><td><td>"
                },
                {
                  "<tr><td class=\"classtest\">test 1</td><td>test 2</td></tr>",
                  "<tr><td class=\"classtest\"><td>"
                },
                {
                  "<tr><td class=\"classtest\"><a title=\"l'histoire de legifrance\"></a>test 1</td><td>test 2</td></tr>",
                  "<tr><td class=\"classtest\"><a title=\"l'histoire de legifrance\"><td>"
                },
                {
                  "<br/>",
                  "<br/>"
                },
                {
                  "<br />",
                  "<br/>"
                },
                {
                  "<br class=\"test\" />",
                  "<br class=\"test\" />"
                },
                {
                  "<br class=\"\" />",
                  "<br class=\"\" />"
                }
        });
    }

    @Test
    public void testGetTagAsString() throws XMLStreamException {

        StringBuilder tag = new StringBuilder();
        eventReader = factory.createXMLEventReader(new StringReader(this.xmlEntrante));
        while (eventReader.hasNext()) {
            XMLEvent event = eventReader.nextEvent();
            if (event.isStartElement()) {
                StartElement startElement = event.asStartElement();
                tag.append(articleReader.getTagAsString(startElement));
            }
        }

        assertEquals(tag.toString(), this.resultatAttendu);
    }
}
