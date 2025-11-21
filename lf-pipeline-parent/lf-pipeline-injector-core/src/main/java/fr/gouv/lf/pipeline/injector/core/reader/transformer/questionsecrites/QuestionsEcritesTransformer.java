package fr.gouv.lf.pipeline.injector.core.reader.transformer.questionsecrites;

import java.util.Date;

import javax.xml.datatype.XMLGregorianCalendar;

import org.apache.commons.lang.StringUtils;

import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.pipeline.injector.core.generated.qep.META;
import fr.gouv.lf.pipeline.injector.core.generated.qep.METACOMMUN;
import fr.gouv.lf.pipeline.injector.core.generated.qep.METASPEC;
import fr.gouv.lf.pipeline.injector.core.generated.qep.PARUTIONQR;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.XmlToEsTransformer;

/**
 * Transformer du mapping du fichier XML vers une liste d'objets {@link EsQuestionsEcritesParlementaires}.
 *
 * @author Sopra-Steria.
 *
 */
public class QuestionsEcritesTransformer implements XmlToEsTransformer<PARUTIONQR, EsQuestionsEcritesParlementaires> {

  private QuestionsEcritesTransformer() {
    // Constructeur prive.
  }

  private static class QuestionsEcritesTransformerHolder {
    private static final QuestionsEcritesTransformer INSTANCE = new QuestionsEcritesTransformer();

    private QuestionsEcritesTransformerHolder() {
    }
  }

  public static QuestionsEcritesTransformer getInstance() {
    return QuestionsEcritesTransformerHolder.INSTANCE;
  }

  @Override
  public EsQuestionsEcritesParlementaires transform(PARUTIONQR xmlMapping) {
    EsQuestionsEcritesParlementaires esQep = new EsQuestionsEcritesParlementaires();
    if(xmlMapping == null) {
      return esQep;
    }
    // Recuperation du bloc "META".
    META meta = xmlMapping.getMETA();
    if(meta != null) {
      // Recuperation du bloc "METACOMMUN".
      METACOMMUN metaCommun = meta.getMETACOMMUN();
      if(metaCommun != null) {
        esQep.setId(checkOnValue(metaCommun.getID()));
        esQep.setOrigine(checkOnValue(metaCommun.getORIGINE()));
        esQep.setUrl(checkOnValue(metaCommun.getURL()));
      }
      // Recuperation du bloc "METASPEC".
      METASPEC metaSpec = meta.getMETASPEC();
      if(metaSpec != null) {
        esQep.setDateParution(convertXmlGregorianToDate(metaSpec.getDATEPARUTION()));
        esQep.setPdfName(checkOnValue(metaSpec.getPDF()));
        esQep.setEmetteur(checkOnValue(metaSpec.getEMETTEUR()));
        esQep.setNumeroParution(checkOnValue(metaSpec.getNUMEROPARUTION()));
      }
    }
    return esQep;
  }

  /**
   * Methode permettant de verifier si une valeur cible est nulle ou vide.
   * Si tel est le cas, on retourne une chaine vide.
   *
   * @param value Valeur cible.
   * @return Si non vide et non nulle, la valeur, une chaine vide autrement.
   */
  private String checkOnValue(String value) {
    return StringUtils.isNotBlank(value) ? value : StringUtils.EMPTY;
  }

  /**
   * Methode permettant de convertir une date {@link XMLGregorianCalendar} en
   * {@link Date}.
   *
   * @param xc Date au format {@link XMLGregorianCalendar}
   * @return Date au format {@link Date}.
   */
  private Date convertXmlGregorianToDate(XMLGregorianCalendar xc) {
    return xc.toGregorianCalendar().getTime();
  }

}
