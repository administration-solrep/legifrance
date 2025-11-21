package fr.gouv.lf.www.utils;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Fournit uniquement les valeurs de constantes injectées par Spring.
 */
@Component
public class ConstantsValuesProvider {

  public static final String KEY_EXTERNAL_URL = "externalUrl";
  public static final String KEY_TRACKING_DOMAIN = "trackingDomain";

  public static final String CMS_CONTENT_PATH = "/contenu";
  public static final String KEY_CMS_CONTENT_PATH = "cmsContentPath";

  @Value("${server.externalUrl}")
  private String externalUrl;

  @Value("${eulerian.trackingDomain:1234.mon_sous_domain_tracking.com}")
  private String trackingDomain;

  private final Map<String, Object> allGlobalConstants = new HashMap<>();

  @PostConstruct
  public void initializeConstants() {
    // 1. Ajoute les valeurs @Value à la Map ---
    allGlobalConstants.put(KEY_EXTERNAL_URL, externalUrl);
    allGlobalConstants.put(KEY_TRACKING_DOMAIN, trackingDomain);
    allGlobalConstants.put(KEY_CMS_CONTENT_PATH, CMS_CONTENT_PATH);

    // 2. Rend la map non modifiable après l'initialisation
    Collections.unmodifiableMap(allGlobalConstants);
  }

  public Map<String, Object> getAllGlobalConstants() {
    return allGlobalConstants;
  }
}
