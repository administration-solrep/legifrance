package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import fr.gouv.lf.commons.impl.model.da.DocumentAdministratif;
import fr.gouv.lf.pipeline.injector.model.da.DocumentAdministratifXml;

public class DocumentAdministratifTransformer
      implements XmlToEsTransformer<DocumentAdministratifXml, DocumentAdministratif> {

  private DocumentAdministratifTransformer() {
  }

  private static class DocumentAdministratifTransformerHolder {
      private static final DocumentAdministratifTransformer INSTANCE = new DocumentAdministratifTransformer();

      private DocumentAdministratifTransformerHolder() {
      }
  }

  public static DocumentAdministratifTransformer getInstance() {
      return DocumentAdministratifTransformerHolder.INSTANCE;
  }

  @Override
  public DocumentAdministratif transform(DocumentAdministratifXml xmlBean) {

      if (xmlBean == null) {
        return null;
      }

      DocumentAdministratif es = new DocumentAdministratif();

      es.setId(xmlBean.getId());
      es.setDateDocument(xmlBean.getDateDocument());
      es.setDateJO(xmlBean.getDateJO());
      es.setOrigine(xmlBean.getOrigine());
      es.setUrl(xmlBean.getUrl());
      es.setNumero(xmlBean.getNumero());
      es.setTitre(xmlBean.getTitre());
      es.setSousTitre(xmlBean.getSousTitre());
      es.setAttachmentUrl(xmlBean.getAttachmentUrl());

      if (xmlBean.getNor() != null) {
        es.setNor(xmlBean.getNor());
      }
      if (xmlBean.getAncienId() != null) {
        es.setAncienId(xmlBean.getAncienId());
      }

      if (xmlBean.getNature() != null) {
        es.setNature(xmlBean.getNature());
      }

      return es;
  }

}
