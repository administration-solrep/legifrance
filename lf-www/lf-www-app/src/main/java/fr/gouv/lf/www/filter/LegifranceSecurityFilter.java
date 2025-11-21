package fr.gouv.lf.www.filter;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 *
 * Filtre permettant de :
 * <ul>
 * <li>Positionner l'encodage des caractères à UTF-8 pour toutes les requetes,</li>
 * <li>Vérifier que du code malicieux Javascript ne soit pas injecté,</li>
 * </ul>
 *
 * @author jvila
 *
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LegifranceSecurityFilter implements Filter {

  private static final Logger LOGGER = LoggerFactory.getLogger(LegifranceSecurityFilter.class);

  private static final Object DATETEXTE_PARAMETER = "dateTexte";
  private static final Object DATETEXTE_VIGUEUR = "vig";

  @Autowired
  private XssSanitizer xssSanitizer;

  /**
   * Initialisation (ne fais rien dans notre cas).
   */
  public void init(FilterConfig config) throws ServletException {
      // NOP
  }

  /**
   * Requete : Encoding = UTF-8 Filtrage : si les caractères &lt; et &gt; sont détectés, le
   * paramètre prend une valeur vide et unique (cas des donées multivaluées).
   *
   */
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain next)
        throws IOException, ServletException {

      // Positionne la request avec encoding UTF-8
      request.setCharacterEncoding("UTF-8");

      SecurityRequest securityRequest = new SecurityRequest((HttpServletRequest) request);

      Enumeration<String> names = securityRequest.getParameterNames();
      SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
      while (names.hasMoreElements()) {
        String element = names.nextElement();
        String[] values = securityRequest.getParameterValues(element);
        int nb = values.length;
        for (int i = 0; i < nb; i++) {
            String value = values[i];

            String cleanValue = xssSanitizer.stripXSS(value);

            if (!cleanValue.equals(value)) {
              // Valeur a risque on la supprime
              LOGGER.warn("Valeur a risque " + element + " : " + value);
              securityRequest.setParameter(element, "");
            }

            // Traitement de la dateTexte avec la date en vigueur à la date du jour
            if (element.equals(DATETEXTE_PARAMETER) && value.equals(DATETEXTE_VIGUEUR)) {
              String val = sdf.format(Calendar.getInstance().getTime());
              securityRequest.setParameter(element, val);
            }

        }
      }
      next.doFilter(securityRequest, response);
  }

  /**
   * Destruction du filtre
   */
  public void destroy() {
      // NOP
  }

}

/**
 * Wrapper permettant la surcharge de get/setParameter de la request
 *
 * @author jvila
 *
 */
class SecurityRequest extends HttpServletRequestWrapper {
  private HashMap<String, String[]> fakedParameters;

  /**
   * Constructeur
   *
   * @param nested
   */
  public SecurityRequest(HttpServletRequest nested) {
      super(nested);
      fakedParameters = new HashMap<>();
  }

  /**
   * Positionne une nouvelle valeur
   *
   * @param key
   * @param value
   */
  public void setParameter(String key, String value) {
      fakedParameters.put(key, new String[] { value });
  }

  /**
   *
   */
  public String getParameter(String name) {
      String[] res = fakedParameters.get(name);
      if (res == null) {
        return super.getParameter(name);
      }
      return res[0];
  }

  /**
   *
   */
  public String[] getParameterValues(String name) {
      String[] res = fakedParameters.get(name);
      if (res == null) {
        return super.getParameterValues(name);
      }
      return res;
  }

  /**
   *
   */
  public Map<String, String[]> getParameterMap() {
      HashMap<String, String[]> hm = new HashMap<>(super.getParameterMap());
      hm.putAll(fakedParameters);
      return hm;
  }

}
