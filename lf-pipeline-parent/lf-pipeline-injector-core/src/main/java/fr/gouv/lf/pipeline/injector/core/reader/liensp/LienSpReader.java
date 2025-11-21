package fr.gouv.lf.pipeline.injector.core.reader.liensp;

import fr.gouv.lf.pipeline.injector.core.reader.CustomFileReader;
import fr.gouv.lf.pipeline.injector.model.liensp.FicheSpXml;
import fr.gouv.lf.pipeline.injector.model.liensp.LienSpXml;
import org.apache.commons.lang3.StringUtils;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import java.io.InputStream;

public class LienSpReader extends CustomFileReader<FicheSpXml> {

    private static final String EQUAL_LIENSP_PUBLICATION = "/Publication";
    private static final String EQUAL_LIENSP_REFERENCE = "/Publication/Reference";
    private static final String EQUAL_LIENSP_TITLE = "/Publication/title";
    private static final String EQUAL_LIENSP_DATE = "/Publication/date";
    private static final String LEGIFRANCE_URL_REGEX = "((https|http):\\/\\/)www\\.legifrance\\.gouv\\.fr\\/(codes|loda|jorf)(.)*";
    private static final String LEGIFRANCE_ID_REGEX = "^((LEGI|JORF)[A-Z]{4}[0-9]{2}[0-9]{2}[0-9]{2}[0-9]{2}[0-9]{2}[0-9]{2})(.)*";

    private LienSpXml lienSpXml = new LienSpXml();

    private static final String URL = "URL";
    private static final String TYPEFICHE = "type";
    private static final String SPURL = "spUrl";

    @Override
    protected void init(InputStream inputStream) {
        super.init(inputStream);
        result = new FicheSpXml();
    }
// récupération des champs simples SpTitre et SpDate
    @Override
    public void manageCharacters() {
        if (equal(EQUAL_LIENSP_TITLE)) {
            result.setSpTitre(getCurrentDataAsText());
        } else if (equal(EQUAL_LIENSP_DATE)) {
            result.setDcDate(getCurrentDataAsText().split(" ")[1]);
        }
    }

    // récupération des attributs des champs Publication et reference
    @Override
    public void manageStartElement(XMLEvent nextEvent) {
        StartElement startElement = nextEvent.asStartElement();

        if (equal(EQUAL_LIENSP_PUBLICATION)) {
            // Attributs SpUrl et type fiche
            addAttributeFicheSp(startElement, result);
        } else if (equal(EQUAL_LIENSP_REFERENCE)) {
            // Attribut id et cid
            addAttributeLienSp(startElement, lienSpXml);
        }
    }

    @Override
    public void manageEndElement(XMLEvent nextEvent) {
        if (equal(EQUAL_LIENSP_REFERENCE)) {
            // Ajout du lienSpXml que si un id a pu être isolé d'un url légifrance
            if(lienSpXml.getId() != null) {
                result.getLiensSpList().add(lienSpXml);
            }
            lienSpXml = new LienSpXml();
        }

    }

    private void addAttributeFicheSp(StartElement startElement, FicheSpXml result) {
        Attribute spUrl = startElement.getAttributeByName(new QName(SPURL));
        Attribute typeFiche = startElement.getAttributeByName(new QName(TYPEFICHE));

        if(spUrl != null && StringUtils.isNotBlank(spUrl.getValue())) {
            result.setSpUrl(spUrl.getValue());
        }

        if(typeFiche != null && StringUtils.isNotBlank(typeFiche.getValue()) && typeFiche.getValue().toLowerCase()!="recherche guidée") {
            result.setTypeFiche(typeFiche.getValue());
        }
    }

    private void addAttributeLienSp(StartElement startElement, LienSpXml lien) {
        Attribute urlAttr = startElement.getAttributeByName(new QName(URL));

        // On traite l'url que si c'est un url Légifrance
        if(urlAttr != null && StringUtils.isNotBlank(urlAttr.getValue()) && urlAttr.getValue().matches(LEGIFRANCE_URL_REGEX)) {
            String url = urlAttr.getValue();
            String idSp = createIdLienSp(url);
            if(idSp != null && !idSp.isEmpty()) {
                lien.setId(idSp);
                // si l'id ciblé est de type JORF on set le path grace à l'id pour pouvoir lire le fichier dans le stock XML et récupéré le cid plus tard
                // si l'id n'est pas de type JORF id != cid
                if(idSp.contains("JORF")) {
                    lien.setCid(idSp);
                } else {
                    String path = idToUrl(idSp);
                    if(!path.isEmpty()){
                        lien.setPath(path);
                    }
                }
            }
        }
    }

    private String createIdLienSp(String url) {
        String id = null;
        String idSplit = null;
        String[] split = url.split("/");
        for (int i = split.length -1; i >= 0; i--) {
            if(split[i].startsWith("LEGI") || split[i].startsWith("JORF")) {
                idSplit = split[i];
                break;
            }
        }

        if(idSplit!=null && idSplit.matches(LEGIFRANCE_ID_REGEX)) {
            id = idSplit.replaceAll(LEGIFRANCE_ID_REGEX, "$1");
        }
        return id;
    }
}
