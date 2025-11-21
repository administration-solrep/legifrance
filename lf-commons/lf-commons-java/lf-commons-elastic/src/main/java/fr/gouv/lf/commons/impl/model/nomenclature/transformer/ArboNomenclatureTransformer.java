package fr.gouv.lf.commons.impl.model.nomenclature.transformer;

import fr.gouv.lf.commons.impl.model.nomenclature.ArboNomenclature;
import fr.gouv.lf.commons.impl.model.nomenclature.Nomenclature;
import fr.gouv.lf.commons.impl.model.nomenclature.dto.ArboNomenclatureDTO;
import fr.gouv.lf.commons.impl.model.nomenclature.dto.NomenclatureDTO;

import java.util.*;

public class ArboNomenclatureTransformer {

  private ArboNomenclatureTransformer() {
  }

  private static class ArboNomenclatureTransformerHolder {
      private static final ArboNomenclatureTransformer INSTANCE = new ArboNomenclatureTransformer();

      private ArboNomenclatureTransformerHolder() {
      }
  }

  public static ArboNomenclatureTransformer getInstance() {
      return ArboNomenclatureTransformerHolder.INSTANCE;
  }

  public ArboNomenclature dtoToEs(ArboNomenclatureDTO dto) {
      ArboNomenclature es = new ArboNomenclature();

      es.setCidTexte(dto.getCidTexte());
      es.setTitreTexte(dto.getTitreTexte());
      es.setDateIndexation(dto.getDateIndexation());

      List<Nomenclature> nomenclatures = getEsListFromDtoMap(dto.getNomenclatures());
      es.getNomenclatures().addAll(nomenclatures);
      es.getLstIdNomeSucces().addAll(dto.getLstIdNomeSucces());
      es.getLstIdNomeError().addAll(dto.getLstIdNomeError());

      return es;
  }

  private List<Nomenclature> getEsListFromDtoMap(List<NomenclatureDTO> nomenclatures) {
      List<Nomenclature> listNomenclatures = new ArrayList<>();
      Nomenclature nomenclature = null;
      for(NomenclatureDTO nome: nomenclatures){
        nomenclature = new Nomenclature();
        nomenclature.setId(nome.getId());
        nomenclature.setArbo(nome.getArbo());
        nomenclature.setLibelleArbo(nome.getLibelleArbo());
        nomenclature.setNiveau(nome.getNiveau());
        nomenclature.setLibelleNiveau(nome.getLibelleNiveau());
        nomenclature.setParent(nome.getParent());
        nomenclature.setFeuille(nome.isFeuille());
        nomenclature.setIdJuritext(nome.getIdJuritext());
        nomenclature.setTitreJuritext(nome.getTitreJuritext());
        nomenclature.setRefInjection(nome.getRefInjection());
        listNomenclatures.add(nomenclature);
      }

      return listNomenclatures;
  }

}
