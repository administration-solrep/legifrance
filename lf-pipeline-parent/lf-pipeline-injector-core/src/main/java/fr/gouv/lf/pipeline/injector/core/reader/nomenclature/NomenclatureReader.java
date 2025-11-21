package fr.gouv.lf.pipeline.injector.core.reader.nomenclature;

import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;
import fr.gouv.lf.pipeline.injector.model.nomenclature.NomenclatureParentXml;
import fr.gouv.lf.pipeline.injector.model.nomenclature.NomenclatureTitrageXml;
import fr.gouv.lf.pipeline.injector.model.nomenclature.NomenclatureXml;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import java.io.InputStream;

public class NomenclatureReader extends CustomFileReader<NomenclatureXml> {
  private static final String EQUAL_PARENT_LINK_PATH = "/NOMENCLATURES/PARENTS/PARENT";
  private static final String EQUAL_TITRAGE_LINK_PATH = "/NOMENCLATURES/TITRAGES/TITRAGE";
  private static final String ID = "id";
  private static final String R_OBJECT_ID = "r_object_id";
  private static final String NB_FILS = "nb_fils";

  private NomenclatureParentXml currentParent;
  private NomenclatureTitrageXml currentTitrage;

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);
      result = new NomenclatureXml();
  }

  @Override
  public void manageCharacters() {
      // Récupération simple des contenus de balises
      // NOP

      // Récupération d'objet complexe
      if (equal(EQUAL_PARENT_LINK_PATH)) {
        currentParent.setTitre(getCurrentDataAsText());
      } else if (equal(EQUAL_TITRAGE_LINK_PATH)) {
        currentTitrage.setTitre(getCurrentDataAsText());
      }
  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      StartElement startElement = nextEvent.asStartElement();

      // Récupération d'attributs de balises
      if (equal(EQUAL_PARENT_LINK_PATH)) {
        currentParent = new NomenclatureParentXml();
        Attribute id = startElement.getAttributeByName(new QName(ID));
        currentParent.setId(id.getValue());

      } else if (equal(EQUAL_TITRAGE_LINK_PATH)) {
        currentTitrage = new NomenclatureTitrageXml();
        Attribute id = startElement.getAttributeByName(new QName(R_OBJECT_ID));
        Attribute nbFils = startElement.getAttributeByName(new QName(NB_FILS));
        currentTitrage.setId(id.getValue());
        currentTitrage.setNbfils(getAttributeAsLong(nbFils));
      }

  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      // Assignation d'objet complexe
      if (equal(EQUAL_PARENT_LINK_PATH)) {
        result.getParents().add(currentParent);
        currentParent = null;
      } else if (equal(EQUAL_TITRAGE_LINK_PATH)) {
        result.getTitrages().add(currentTitrage);
        currentTitrage = null;
      }
  }

}
