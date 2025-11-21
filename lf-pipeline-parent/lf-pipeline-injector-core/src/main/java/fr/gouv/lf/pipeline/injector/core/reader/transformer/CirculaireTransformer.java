package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.core.renderer.BytesRenderer;
import fr.gouv.lf.commons.impl.model.circulaire.Circulaire;
import fr.gouv.lf.commons.impl.model.circulaire.TexteReference;
import fr.gouv.lf.pipeline.injector.model.circulaire.CirculaireXml;
import fr.gouv.lf.pipeline.injector.model.circulaire.TexteReferenceXml;

public class CirculaireTransformer implements XmlToEsTransformer<CirculaireXml, Circulaire> {

  private CirculaireTransformer() {
  }

  private static class CirculaireTransformerHolder {
      private static final CirculaireTransformer INSTANCE = new CirculaireTransformer();

      private CirculaireTransformerHolder() {
      }
  }

  public static CirculaireTransformer getInstance() {
      return CirculaireTransformerHolder.INSTANCE;
  }

  @Override
  public Circulaire transform(CirculaireXml xml) {
      if (xml == null) {
        return null;
      }

      Circulaire es = new Circulaire();

      es.setId(xml.getId());
      es.setEmailDeposant(xml.getEmailDeposant());
      es.setUtilisateurDeposantMinistere(xml.getUtilisateurDeposantMinistere());
      es.setUtilisateurDeposantMinistereCode(xml.getUtilisateurDeposantMinistereCode());
      String[] url = xml.getAttachmentUrl().split("/");
      StringBuilder builder = new StringBuilder();
      for(int i=2;i<url.length;i++) {
        builder.append("/"+url[i]);
      }
      es.setAttachmentUrl(builder.toString());
      es.setAttachmentName(url[url.length-1]);
      es.setTailleFichierPdf(xml.getTailleFichierPdf());
      es.setSizeToDisplay(BytesRenderer.get().render(xml.getTailleFichierPdf()));
      es.setEtat(xml.getEtat());
      es.setDateDepot(xml.getDateDepot());
      es.setDateExport(chooseDate(xml));
      es.getMinisteresDeposants().addAll(xml.getMinisteresDeposants());
      es.getDomaines().addAll(xml.getDomaines());
      es.setTitre(xml.getTitre());
      es.setNor(xml.getNor());
      es.setNumeroInterne(xml.getNumeroInterne());
      es.setReferencePublicationJoBo(xml.getReferencePublicationJoBo());
      es.setDateSignature(xml.getDateSignature());
      es.setRelevantDate(xml.getDateSignature());
      es.setAuteur(xml.getAuteur());
      es.setDestinataire(xml.getDestinataire());
      es.setResume(xml.getResume());
      es.setNota(xml.getNota());
      es.setNotaHtml(xml.getNotaHtml());
      es.setTypeService(xml.getTypeService());
      es.setTypeGouv(xml.getTypeGouv());
      es.setAnnexes(xml.getAnnexes());
      es.setNumeroCerfa(xml.getNumeroCerfa());
      es.setMotsClesLibres(xml.getMotsClesLibres());
      es.getMotsCles().addAll(xml.getMotsCles());
      es.setRemplace(xml.getRemplace());
      es.setSignataire(xml.getSignataire());
      es.setDateMiseApplication(xml.getDateMiseApplication());
      es.getCategories().addAll(xml.getCategories());

      List<TexteReference> textesReferences = new ArrayList<>();
      if (!xml.getTextesReferences().isEmpty()) {
        for (TexteReferenceXml xmlTexteReference : xml.getTextesReferences()) {
            textesReferences.add(transform(xmlTexteReference));
        }
      }
      es.getTextesReferences().addAll(textesReferences);
      es.setOpposable(xml.getOpposable());
      es.setDateOpposabilite(xml.getDateOpposabilite());

      return es;
  }

  private TexteReference transform(TexteReferenceXml xml) {
      TexteReference es = new TexteReference();

      es.setTexteReference(xml.getTexteReference());
      es.setUrl(xml.getUrl());

      return es;
  }

  private Date chooseDate(CirculaireXml xml) {
    return (xml.getDateExport() == null && xml.getDateDepot() != null) ? xml.getDateDepot() : xml.getDateExport();
  }

}
