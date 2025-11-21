package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;
import java.util.Stack;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.pipeline.injector.model.ConteneurXml;
import fr.gouv.lf.pipeline.injector.model.conteneur.ConteneurLienTexteXml;
import fr.gouv.lf.pipeline.injector.model.conteneur.TmXml;

public class ConteneurReader extends CustomFileReader<ConteneurXml> {

  private String rootElement;

  private ConteneurLienTexteXml currentLienTexte;
  private Stack<TmXml> file = new Stack<>();

  public ConteneurReader(String rootElement) {
      this.rootElement = rootElement;
  }

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);

      result = new ConteneurXml();
  }

  @Override
  public void manageCharacters() {
      // Récupération simple des contenus de balises
      if (match("/" + rootElement + "/META/META_COMMUN/ID")) {
        result.setId(getCurrentDataAsText());
      } else if (match("/" + rootElement + "/META/META_COMMUN/ANCIEN_ID")) {
        result.setAncienId(getCurrentDataAsText());
      } else if (match("/" + rootElement + "/META/META_COMMUN/ORIGINE")) {
        result.setOrigine(getCurrentDataAsText());
      } else if (match("/" + rootElement + "/META/META_COMMUN/URL")) {
        result.setUrl(getCurrentDataAsText());
      } else if (match("/" + rootElement + "/META/META_COMMUN/NATURE")) {
        result.setNature(getCurrentDataAsText());
      } else if (match("/" + rootElement + "/META/META_COMMUN/ID_ELI")) {
        result.setIdEli(getCurrentDataAsText());
      } else if (match("/" + rootElement + "/META/META_SPEC/META_CONTENEUR/TITRE")) {
        result.setTitre(getCurrentDataAsText());
      } else if (match("/" + rootElement + "/META/META_SPEC/META_CONTENEUR/ETAT")) {
        result.setEtat(getCurrentDataAsText());
      } else if (match("/" + rootElement + "/META/META_SPEC/META_CONTENEUR/NUM")) {
        result.setNum(getCurrentDataAsText());
      } else if (match("/" + rootElement + "/META/META_SPEC/META_CONTENEUR/NUMERO")) {
        result.setNumero(getCurrentDataAsText());
      } else if (match("/" + rootElement + "/META/META_SPEC/META_CONTENEUR/DATE_PUBLI")) {
        result.setDatePubli(getCurrentDataAsDate());
      } else if (match("/" + rootElement + "/STRUCTURE_TXT[/TM]+/TITRE_TM")) {
        file.peek().setTitre(getCurrentDataAsText());
      }

      // Récupération d'objet complexe
      if (match("/" + rootElement + "/STRUCTURE_TXT[/TM]+/LIEN_TXT")) {
        // Pas de contenu textuel pour currentLienTexte
      }

  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      StartElement startElement = nextEvent.asStartElement();

      // Récupération d'attributs de balises
      if (match("/" + rootElement + "/STRUCTURE_TXT[/TM]*/LIEN_TXT")) {
        currentLienTexte = new ConteneurLienTexteXml();

        Attribute id = startElement.getAttributeByName(new QName("idtxt"));
        Attribute titre = startElement.getAttributeByName(new QName("titretxt"));
        Attribute ordre = startElement.getAttributeByName(new QName("ordre"));
        Attribute numSeq = startElement.getAttributeByName(new QName("num_sequence"));
        Attribute ministere = startElement.getAttributeByName(new QName("ministere"));
        Attribute autorite = startElement.getAttributeByName(new QName("autorite"));
        Attribute nature = startElement.getAttributeByName(new QName("nature"));

        currentLienTexte.setId(id.getValue());
        currentLienTexte.setTitre(titre.getValue());
        currentLienTexte.setOrdre(getAttributeAsLong(ordre));
        currentLienTexte.setNumSequence(getAttributeAsLong(numSeq));
        if (ministere != null) {
            String value = ministere.getValue();
            currentLienTexte.setMinistere(value);
            if (StringUtils.isNotBlank(value)) {
              currentLienTexte.setEmetteur(value);
            }
        }
        if (nature != null) {
            currentLienTexte.setNature(nature.getValue());
        }
        if (autorite != null) {
            String value = autorite.getValue();
            currentLienTexte.setAutorite(value);
            if (StringUtils.isNotBlank(value)) {
              currentLienTexte.setEmetteur(value);
            }
        }

      } else if (match("/" + rootElement + "/STRUCTURE_TXT[/TM]+")) {
        TmXml tm = new TmXml();
        Attribute niv = startElement.getAttributeByName(new QName("niv"));
        Attribute ordre = startElement.getAttributeByName(new QName("ordre"));

        tm.setNiv(niv.getValue());
        tm.setOrdre(ordre.getValue());

        file.push(tm);
      }

  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      // Assignation d'objet complexe
      if (match("/" + rootElement + "/STRUCTURE_TXT[/TM]*/LIEN_TXT")) {
        if (!file.empty()) {
            file.peek().getLiensTxt().add(currentLienTexte);
        } else {
            result.getStructureTxt().getLiens().add(currentLienTexte);
        }
        currentLienTexte = null;
      } else if (match("/" + rootElement + "/STRUCTURE_TXT[/TM]+")) {
        TmXml pop = file.pop();
        if (!file.empty()) {
            file.peek().getTms().add(pop);
        } else {
            result.getStructureTxt().getTms().add(pop);
        }
      }
  }

}
