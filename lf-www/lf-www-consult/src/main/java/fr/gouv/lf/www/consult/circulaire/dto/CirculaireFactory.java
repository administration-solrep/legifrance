package fr.gouv.lf.www.consult.circulaire.dto;

import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.engine.api.model.response.consult.ConsultCirculaireResponse;

public class CirculaireFactory {

  private CirculaireFactory() {

  }

  public static CirculaireDTO buildTextDTO(ConsultCirculaireResponse response) {
      CirculaireDTO resText = new CirculaireDTO();

      resText.setDereferenced(response.isDereferenced());
      resText.setId(response.getCirculaire().getId());
      resText.setTitle(response.getCirculaire().getTitre());
      resText.setDomaine(response.getCirculaire().getDomaines().stream().map(Object::toString)
            .collect(Collectors.joining(", ")));
      resText.setDateSignature(response.getCirculaire().getDateSignature());
      resText.setDateDepot(response.getCirculaire().getDateExport());
      resText.setMinistereDepot(response.getCirculaire().getUtilisateurDeposantMinistere() + "");
      resText.setAutreMinistere(response.getCirculaire().getMinisteresDeposants().stream()
            .map(Object::toString).collect(Collectors.joining(", ")));
      resText.setDocumentInfos(response.getCirculaire().getSizeToDisplay());
      resText.setFileId(response.getCirculaire().getAttachmentName());
      resText.setResume(response.getCirculaire().getResume());
      resText.setNota(response.getCirculaire().getNotaHtml());
      if (StringUtils.isNotBlank(response.getCirculaire().getAnnexes())) {
        resText.setNbAnnexe(Integer.valueOf(response.getCirculaire().getAnnexes()));
      } else {
        resText.setNbAnnexe(0);
      }
      resText.setNor(response.getCirculaire().getNor());
      resText.setNumInterne(response.getCirculaire().getNumeroInterne());
      resText.setCerfa(response.getCirculaire().getNumeroCerfa());
      resText.setRefPubli(response.getCirculaire().getReferencePublicationJoBo());
      resText.setAuteur(response.getCirculaire().getAuteur());
      resText.setDestinataires(response.getCirculaire().getDestinataire());
      resText.setSignataire(response.getCirculaire().getSignataire());
      resText.setCategorie(response.getCirculaire().getCategories());
      resText.setTypeService(response.getCirculaire().getTypeService());
      resText.setTypeGouvernement(response.getCirculaire().getTypeGouv());
      resText.setMotsClefs(response.getCirculaire().getMotsCles());
      resText.setAutresMotsCles(response.getCirculaire().getMotsClesLibres());
      resText.setDateMiseAppli(response.getCirculaire().getDateMiseApplication());
      resText.setRemplace(response.getCirculaire().getRemplace());
      resText.setTextRef(response.getCirculaire().getTextesReferences());
      resText.setOpposable(response.getCirculaire().getOpposable());
      resText.setDateOpposabilite(response.getCirculaire().getDateOpposabilite());
      return resText;
  }

}
