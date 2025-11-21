package fr.gouv.lf.pipeline.injector.core.reader;

import java.io.InputStream;
import java.util.Stack;
import java.util.regex.Pattern;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.model.conteneur.ConteneurLienTexteXml;
import fr.gouv.lf.pipeline.injector.model.conteneur.TmXml;
import fr.gouv.lf.pipeline.injector.model.kali.KaliContXml;

public class KaliContReader extends CustomFileReader<KaliContXml> {
  private static final String EQUAL_IDCC_META_META_COMMUN_ID = "/IDCC/META/META_COMMUN/ID";
  private static final String EQUAL_IDCC_META_META_COMMUN_ANCIEN_ID = "/IDCC/META/META_COMMUN/ANCIEN_ID";
  private static final String EQUAL_IDCC_META_META_COMMUN_ORIGINE = "/IDCC/META/META_COMMUN/ORIGINE";
  private static final String EQUAL_IDCC_META_META_COMMUN_URL = "/IDCC/META/META_COMMUN/URL";
  private static final String EQUAL_IDCC_META_META_COMMUN_NATURE = "/IDCC/META/META_COMMUN/NATURE";
  private static final String EQUAL_IDCC_META_META_COMMUN_ID_ELI = "/IDCC/META/META_COMMUN/ID_ELI";
  private static final String EQUAL_IDCC_META_META_SPEC_META_CONTENEUR_TITRE = "/IDCC/META/META_SPEC/META_CONTENEUR/TITRE";
  private static final String EQUAL_IDCC_META_META_SPEC_META_CONTENEUR_ETAT = "/IDCC/META/META_SPEC/META_CONTENEUR/ETAT";
  private static final String EQUAL_IDCC_META_META_SPEC_META_CONTENEUR_NUM = "/IDCC/META/META_SPEC/META_CONTENEUR/NUM";
  private static final String EQUAL_IDCC_META_META_SPEC_META_CONTENEUR_NUMERO = "/IDCC/META/META_SPEC/META_CONTENEUR/NUMERO";
  private static final String EQUAL_IDCC_META_META_SPEC_META_CONTENEUR_DATE_PUBLI = "/IDCC/META/META_SPEC/META_CONTENEUR/DATE_PUBLI";
  private static final String EQUAL_IDCC_ACTS_PRO_ACT_PRO = "/IDCC/ACTS_PRO/ACT_PRO";
  private static final String EQUAL_IDCC_NUMS_BROCH_NUM_BROCH = "/IDCC/NUMS_BROCH/NUM_BROCH";
  private static final String EQUAL_IDCC_MCS_TXT_MC = "/IDCC/MCS_TXT/MC";

  private static final Pattern MATCH_IDCC_STRUCTURE_TXT_TITRE_TM = Pattern.compile("/IDCC/STRUCTURE_TXT[/TM]+/TITRE_TM");
  private static final Pattern MATCH_IDCC_STRUCTURE_TXT_LIEN_TXT = Pattern.compile("/IDCC/STRUCTURE_TXT[/TM]+/LIEN_TXT");
  private static final Pattern MATCH_IDCC_STRUCTURE_TXT = Pattern.compile("/IDCC/STRUCTURE_TXT[/TM]+");

  private static final String IDTXT = "idtxt";
  private static final String ORDRE = "ordre";
  private static final String ETAT = "etat";
  private static final String NUM_SEQUENCE = "num_sequence";
  private static final String DERNIERE_MODIFICATION = "derniere_modification";
  private static final String TITRELONG = "titrelong";
  private static final String TITRETXT = "titretxt";
  private static final String NIV = "niv";

  private String rootElement;

  private ConteneurLienTexteXml currentLienTexte;
  private Stack<TmXml> file = new Stack<>();
  private StringBuilder descriptionFusion = new StringBuilder();
  private StringBuilder descriptionFusionHtml = new StringBuilder();
  private static final String DESCRIPTION_FUSION_CONTENU = "/IDCC/META/META_SPEC/DESCRIPTION_FUSION/CONTENU";

  public KaliContReader(String rootElement) {
      this.rootElement = rootElement;
  }

  @Override
  protected void init(InputStream inputStream) {
      super.init(inputStream);
      result = new KaliContXml();
  }

  @Override
  public void manageCharacters() {
      // Récupération simple des contenus de balises
      if (equal(EQUAL_IDCC_META_META_COMMUN_ID)) {
        result.setId(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_META_META_COMMUN_ANCIEN_ID)) {
        result.setAncienId(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_META_META_COMMUN_ORIGINE)) {
        result.setOrigine(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_META_META_COMMUN_URL)) {
        result.setUrl(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_META_META_COMMUN_NATURE)) {
        result.setNature(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_META_META_COMMUN_ID_ELI)) {
        result.setIdEli(getCurrentDataAsText());
      } else if (start("/" + rootElement + "/META/META_SPEC/DESCRIPTION_FUSION/CONTENU")) {
        appendText(descriptionFusion, getCurrentDataAsText());
        descriptionFusionHtml.append(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_META_META_SPEC_META_CONTENEUR_TITRE)) {
        result.setTitre(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_META_META_SPEC_META_CONTENEUR_ETAT)) {
        result.setEtat(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_META_META_SPEC_META_CONTENEUR_NUM)) {
        result.setNum(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_META_META_SPEC_META_CONTENEUR_NUMERO)) {
        result.setNumero(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_META_META_SPEC_META_CONTENEUR_DATE_PUBLI)) {
        result.setDatePubli(getCurrentDataAsDate());
      } else if (match(MATCH_IDCC_STRUCTURE_TXT_TITRE_TM)) {
        file.peek().setTitre(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_ACTS_PRO_ACT_PRO)) {
        result.getActivitePro().add(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_NUMS_BROCH_NUM_BROCH)) {
        result.getNumsBroch().add(getCurrentDataAsText());
      } else if (equal(EQUAL_IDCC_MCS_TXT_MC)) {
        result.getMotsCles().add(getCurrentDataAsText());
      }

      // Récupération d'objet complexe
      // Pas de contenu textuel pour currentLienTexte
      // match(MATCH_IDCC_STRUCTURE_TXT_LIEN_TXT)
  }

  @Override
  public void manageStartElement(XMLEvent nextEvent) {
      StartElement startElement = nextEvent.asStartElement();

      // Récupération d'attributs de balises
      if (match(MATCH_IDCC_STRUCTURE_TXT_LIEN_TXT)) {
        currentLienTexte = new ConteneurLienTexteXml();

        Attribute id = startElement.getAttributeByName(new QName(IDTXT));
        Attribute ordre = startElement.getAttributeByName(new QName(ORDRE));
        Attribute etat = startElement.getAttributeByName(new QName(ETAT));
        Attribute numSeq = startElement.getAttributeByName(new QName(NUM_SEQUENCE));
        Attribute dateModif = startElement.getAttributeByName(new QName(DERNIERE_MODIFICATION));
        Attribute titre = startElement.getAttributeByName(new QName(TITRELONG));
        if(StringUtils.isBlank(titre.getValue())) {
          titre = startElement.getAttributeByName(new QName(TITRETXT));
        }

        currentLienTexte.setId(id.getValue());
        currentLienTexte.setTitre(titre.getValue());
        currentLienTexte.setOrdre(getAttributeAsLong(ordre));
        currentLienTexte.setNumSequence(getAttributeAsLong(numSeq));
        currentLienTexte.setEtat(etat.getValue());
        currentLienTexte.setDateModif(LegifranceDateUtils.asDate(dateModif.getValue(),
              LegifranceDateUtils.DEFAULT_FORMAT));

      } else if (match(MATCH_IDCC_STRUCTURE_TXT)) {
        TmXml tm = new TmXml();
        Attribute niv = startElement.getAttributeByName(new QName(NIV));
        Attribute ordre = startElement.getAttributeByName(new QName(ORDRE));

        tm.setNiv(niv.getValue());
        tm.setOrdre(ordre.getValue());

        file.push(tm);
      }

      // Récupération des contenu HTML : balise ouvrante
      else if (start("/" + rootElement + "/META/META_SPEC/DESCRIPTION_FUSION/CONTENU/")) {
        descriptionFusionHtml.append(getTagAsString(startElement));
      }

  }

  @Override
  public void manageEndElement(XMLEvent nextEvent) {
      // Assignation d'objet complexe
      if (match(MATCH_IDCC_STRUCTURE_TXT_LIEN_TXT)) {
        if (!file.empty()) {
            file.peek().getLiensTxt().add(currentLienTexte);
        } else {
            result.getStructureTxt().getLiens().add(currentLienTexte);
        }
        currentLienTexte = null;
      } else if (match(MATCH_IDCC_STRUCTURE_TXT)) {
        TmXml pop = file.pop();
        if (!file.empty()) {
            file.peek().getTms().add(pop);
        } else {
            result.getStructureTxt().getTms().add(pop);
        }
      }

      EndElement endElement = nextEvent.asEndElement();

      // Assignation de la valeur contenu HTML
      if (match(DESCRIPTION_FUSION_CONTENU)) {
        result.setDescriptionFusion(descriptionFusion.toString());
        result.setDescriptionFusionHtml(descriptionFusionHtml.toString());
      }

      // Récupération du contenu HTML : balise fermante
      if (start(DESCRIPTION_FUSION_CONTENU)) {
        descriptionFusionHtml.append(getTagAsString(endElement));
      }
  }

}
