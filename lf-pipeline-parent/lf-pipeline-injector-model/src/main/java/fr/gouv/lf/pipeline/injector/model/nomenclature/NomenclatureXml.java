package fr.gouv.lf.pipeline.injector.model.nomenclature;

import java.util.ArrayList;
import java.util.List;

public class NomenclatureXml {

  private List<NomenclatureParentXml> parents = new ArrayList<>();
  private List<NomenclatureTitrageXml> titrages = new ArrayList<>();

  public List<NomenclatureParentXml> getParents() {
    return parents;
  }

  public List<NomenclatureTitrageXml> getTitrages() {
    return titrages;
  }

  public boolean isFilsExitInTitrages() {
    for(NomenclatureTitrageXml titrage:this.getTitrages()){
      if(titrage.getNbfils()==0)
        return true;
    }
    return false;
  }
}
