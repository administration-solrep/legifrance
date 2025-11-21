package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.impl.model.index.Desindexation;
import fr.gouv.lf.pipeline.injector.model.DesindexationXml;

public class DesindexationTransformer
      implements XmlToEsTransformer<DesindexationXml, List<Desindexation>> {

  private static class DesindexationTransformerHolder {
      private static final DesindexationTransformer INSTANCE = new DesindexationTransformer();

      private DesindexationTransformerHolder() {
      }
  }

  public static DesindexationTransformer getInstance() {
      return DesindexationTransformerHolder.INSTANCE;
  }

  @Override
  public List<Desindexation> transform(DesindexationXml xmlBean) {
      List<Desindexation> lstTextes = new ArrayList<>();

      if (xmlBean != null) {
        for (String id : xmlBean.getIds()) {
            Desindexation es = new Desindexation();
            es.setId(id);
            lstTextes.add(es);
        }
      }

      return lstTextes;
  }

}
