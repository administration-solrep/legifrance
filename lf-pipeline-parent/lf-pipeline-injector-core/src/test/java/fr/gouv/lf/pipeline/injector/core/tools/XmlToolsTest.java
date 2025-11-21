package fr.gouv.lf.pipeline.injector.core.tools;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.Test;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.Text;

import fr.gouv.lf.pipeline.injector.core.exceptions.DeltaModeException;
import fr.gouv.lf.pipeline.injector.enums.FondsEnum;
import fr.gouv.lf.pipeline.injector.enums.TypeElementEnum;

/**
 * Classe de tests pour {@link XmlTools}.
 *
 * @author Sopra-Steria
 */
public class XmlToolsTest {

  @Test
  public void testGetTypeElementFromFileName() {
    TypeElementEnum typeElement = XmlTools.getTypeElementFromFilename("QRASTEXT000039667344.xml");
    assertNotNull("Le typeElement calculé est nul.", typeElement);
    assertEquals(TypeElementEnum.ANQUE_SENQUE, typeElement);
  }

  @Test
  public void testParseDocument() throws DeltaModeException {
    Path path = Paths.get("src/test/resources/image_stock/platform/data/files/XML/bocc/CCO20100001.xml");
    Document document = XmlTools.parseDocument(path, FondsEnum.BOCC);
    assertNotNull("Le document généré est nul.", document);
    afficherDocument(document);
  }

  private static void afficherDocument(Document doc) {
    Element e = doc.getDocumentElement();
    afficherElement(e);
  }

  private static void afficherElement(Element e) {
    System.out.print("<" + e.getNodeName() + " ");

    NamedNodeMap attr = e.getAttributes();
    for(int i=0; i<attr.getLength(); i++) {
      Attr a = (Attr)attr.item(i);
      System.out.print(a.getName() + "=\"" + a.getNodeValue() + "\" ");
    }
    System.out.println(">");

    for(Node n = e.getFirstChild(); n != null; n = n.getNextSibling()) {
      switch(n.getNodeType()) {
      case Node.ELEMENT_NODE:
        afficherElement((Element)n);
        break;
      case Node.TEXT_NODE:
        String data = ((Text)n).getData();
        System.out.print(data);
        break;
      }
    }
    System.out.println("</" + e.getNodeName() + ">");
  }

}
