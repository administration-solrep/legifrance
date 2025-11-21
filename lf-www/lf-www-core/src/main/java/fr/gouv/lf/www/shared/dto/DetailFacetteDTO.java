package fr.gouv.lf.www.shared.dto;

import java.io.Serializable;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DetailFacetteDTO implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = 1L;

  private Integer nombre;

  private boolean cochee = false;

  private String label;

  private Map<String, DetailFacetteDTO> enfants;

  public Integer getNombre() {
      return nombre;
  }

  public void setNombre(Integer nombre) {
      this.nombre = nombre;
  }

  public boolean getCochee() {
      return cochee;
  }

  public void setCochee(boolean cochee) {
      this.cochee = cochee;
  }

  public void setCocheeEnFonctionListeFacettes(String key, String[] listeFacettes, Integer value) {
      this.cochee = false;
      if (listeFacettes != null && value >= 0) {
        for (int i = 0; i < listeFacettes.length; i++) {
            if (listeFacettes[i].equals(key)) {
              this.cochee = true;
            }
        }
      }
  }

  public String getLabel() {
      return label;
  }

  public void setLabel(String label) {
      this.label = label;
  }

  public Map<String, DetailFacetteDTO> getEnfants() {
      return enfants;
  }

  public void setEnfants(Map<String, DetailFacetteDTO> enfants) {
      this.enfants = enfants;
  }

  public Integer nbChildTermWithoutZero() {
      Integer nb = 0;
      if (this.enfants != null) {
        for (Entry<String, DetailFacetteDTO> enfant : this.enfants.entrySet()) {
            if (enfant.getValue().getNombre() > 0) {
              nb++;
            }
        }
      }
      return nb;
  }

  public String generateKeyFromLabel() {
      StringBuilder retour = new StringBuilder();
      if (this.label != null) {
        Pattern p = Pattern.compile("[a-zA-Z0-9]");
        for (char c : this.label.toCharArray()) {
            Matcher m = p.matcher(Character.toString(c));
            if (m.matches()) {
              retour.append(Character.toUpperCase(c));
            }
        }
      } else {
        retour.append("UnknowLabel");
      }
      return retour.toString();
  }

}
