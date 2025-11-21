package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import fr.gouv.lf.pipeline.injector.model.DesindexationXml;

public class DesindexationReader extends CustomFileReader<DesindexationXml> {

  private static final String EQUAL_DESINDEXATIONS_DESINDEXATION = "/DESINDEXATIONS/DESINDEXATION";
  private static final String ID = "id";

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);
      result = new DesindexationXml();
  }

  @Override
  public void manageCharacters() {
      // Rien à faire ici

  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      StartElement startElement = nextEvent.asStartElement();

      if (equal(EQUAL_DESINDEXATIONS_DESINDEXATION)) {
        Attribute id = startElement.getAttributeByName(new QName(ID));
        if (id != null) {
            result.getIds().add(id.getValue());
        }
      }

  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      // rien à faire ici

  }

}
