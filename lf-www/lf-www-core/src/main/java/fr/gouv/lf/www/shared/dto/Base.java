package fr.gouv.lf.www.shared.dto;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public enum Base {
  JORF,
  CETAT,
  LEGI,
  KALI,
  JURI,
  JUFI,
  CNIL,
  CONSTIT,
  CIRC,
  ACCO,
  UNKNOWN;

  private static Logger logger = LoggerFactory.getLogger(Base.class);

  public static Base getBaseFromString(String value, String id) {
      Base origin = Base.UNKNOWN;

      // Si on n'a pas le champ origin qui est renseigné on tente ensuite de passer via l'id
      if (StringUtils.isNotBlank(value)) {
        try {
            origin = Base.valueOf(value);
        } catch (Exception e) {
            if (logger.isDebugEnabled()) {
              logger.debug("Erreur de récupération du fond, conversion en \"inconnu\"", e);
            }
        }
      } else if (StringUtils.isNotBlank(id)) {
        String truncatedId = id.substring(0, 4);
        try {
            origin = Base.valueOf(truncatedId);
        } catch (Exception e) {
            if (logger.isDebugEnabled()) {
              logger.debug("Erreur de récupération du fond à partir de l'id " + id
                    + ", conversion en \"inconnu\"", e);
            }
        }
      }
      return origin;

  }

}
