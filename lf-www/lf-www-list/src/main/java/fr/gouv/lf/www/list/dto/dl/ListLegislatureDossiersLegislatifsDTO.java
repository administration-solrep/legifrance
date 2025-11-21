package fr.gouv.lf.www.list.dto.dl;

import java.beans.Transient;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

import fr.gouv.lf.commons.core.enums.DossierLegislatifCategorie;
import fr.gouv.lf.commons.core.enums.DossierLegislatifType;
import fr.gouv.lf.www.shared.legislature.dto.LegislatureDTO;

public class ListLegislatureDossiersLegislatifsDTO implements Serializable {

  private static final long serialVersionUID = -3868274449365500074L;

  private LegislatureDTO legislature;

  private DossierLegislatifType type;

  private Map<Integer, List<ListDossierLegislatifDTO>> dossiersLegislatifs;

  public ListLegislatureDossiersLegislatifsDTO() {
      // nothing to do
  }

  public LegislatureDTO getLegislature() {
      return legislature;
  }

  public void setLegislature(LegislatureDTO legislature) {
      this.legislature = legislature;
  }

  @Transient
  public DossierLegislatifCategorie getCategorie() {
      if (type == null) {
        return null;
      }

      return type.getCategorie();
  }

  public DossierLegislatifType getType() {
      return type;
  }

  public void setType(DossierLegislatifType type) {
      this.type = type;
  }

  public Map<Integer, List<ListDossierLegislatifDTO>> getDossiersLegislatifs() {
      return dossiersLegislatifs;
  }

  public void setDossiersLegislatifs(Map<Integer, List<ListDossierLegislatifDTO>> dossiersLegislatifs) {
      this.dossiersLegislatifs = dossiersLegislatifs;
  }

}
