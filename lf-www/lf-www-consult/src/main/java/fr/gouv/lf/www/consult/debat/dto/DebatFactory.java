package fr.gouv.lf.www.consult.debat.dto;

import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.engine.api.model.response.consult.ConsultDebatResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Classe utilisee pour construire le DTO utilise pour la recuperation du PDF lie a un debat parlementaire.
 *
 * @author Sopra-Steria.
 */
public class DebatFactory {

  private static final Logger LOGGER = LoggerFactory.getLogger(DebatFactory.class);

  // Constructeur prive.
  private DebatFactory() {

  }

  /**
   * Methode permettant de construire le DTO utilise pour la recuperation du PDF lie a un debat parlementaire.
   *
   * @param response Reponse issue d'ElasticSearch.
   * @return DTO utilise pour la recuperation du PDF lie a un debat parlementaire.
   */
  public static DebatDTO buildDebatDTO(ConsultDebatResponse response) {
    DebatDTO dto = new DebatDTO();
    if(response != null && response.getDebat() != null) {
      Debat debat = response.getDebat();
      dto.setId(debat.getAttachmentUrl());
      dto.setDateSeance(debat.getDateSeance());
      dto.setOrigine(debat.getOrigine());
      dto.setTitle(buidTitleDebatParlementaire(dto.getOrigine(), dto.getDateSeance()));
      dto.setAttachmentUrl(debat.getAttachmentUrl());
      if(debat.getAttachment() != null && StringUtils.isNotEmpty(debat.getAttachment().getTitle())){
        debat.getAttachment().setTitle("DEBAT");
      }
    }
    return dto;
  }

  /**
   * Methode permettant de construire le titre du document en fonction de son origine.
   *
   * @param origine Origine du debat.
   * @param dateSeance Date de la seance.
   * @return Titre du document.
   */
  private static String buidTitleDebatParlementaire(String origine, Date dateSeance) {
    String title = StringUtils.EMPTY;
    String formatedDate = StringUtils.EMPTY;
    if(dateSeance != null) {
      SimpleDateFormat sdf = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy");
          Date date;
      try {
        date = sdf.parse(dateSeance.toString());
        formatedDate = new SimpleDateFormat("dd/MM/yyyy").format(date);
      } catch (ParseException e) {
        LOGGER.error("Erreur survenue lors de la conversion de la date {} : ", dateSeance, e);
      }
    }

    switch (origine) {
    case "Assemblée nationale":
      title = String.format("Compte rendu des débats de l'Assemblée du %s", formatedDate);
      break;
    case "Sénat":
      title = String.format("Compte rendu des débats du Sénat du %s", formatedDate);
      break;
    case "Congrès":
      title = String.format("Compte rendu des débats du Congrès du %s", formatedDate);
      break;
    default:
      break;
    }
    return title;
  }


}
