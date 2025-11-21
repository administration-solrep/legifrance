package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.circulaire.Circulaire;
import fr.gouv.lf.engine.api.util.TransformUtil;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Réponse à une requête de consultation d'une circulaire")
public class ConsultCirculaireResponse extends ConsultResponse {

  @Schema(description="Circulaire")
  private Circulaire circulaire;

  public Circulaire getCirculaire() {
      return circulaire;
  }

  public void setCirculaire(Circulaire circulaire) {
      this.circulaire = circulaire;
  }

  @Override
  public void fieldSetter(String field, String value) {

    switch(field) {
    case "titre.searchwithstopwords" : this.getCirculaire().setTitre(value);
                              break;
    case "nor.search" : this.getCirculaire().setNor(value);
                  break;
    case "resume.searchwithstopwords" : this.getCirculaire().setResume(value);
    break;
    case "notaHtml" : this.getCirculaire().setNotaHtml(value);
    break;
    case "typeService" : this.getCirculaire().setTypeService(value);
    break;
    case "typeGouv" : this.getCirculaire().setTypeGouv(value);
    break;
    case "remplace.searchwithstopwords" : this.getCirculaire().setRemplace(value);
    break;
    case "numeroCerfa" : this.getCirculaire().setNumeroCerfa(value);
    break;
    case "utilisateurDeposantMinistere.searchwithstopwords" : this.getCirculaire().setUtilisateurDeposantMinistere(value);
    break;
    case "numeroInterne.search" : this.getCirculaire().setNumeroInterne(value);
    break;
    case "referencePublicationJoBo.searchwithstopwords" : this.getCirculaire().setReferencePublicationJoBo(value);
    break;
    case "auteur.searchwithstopwords" : this.getCirculaire().setAuteur(value);
    break;
    case "destinataire.searchwithstopwords" : this.getCirculaire().setDestinataire(value);
    break;
    case "signataire.searchwithstopwords" : this.getCirculaire().setSignataire(value);
    break;
    case "motsClesLibres.searchwithstopwords" : this.getCirculaire().setMotsClesLibres(value);
    break;
    case "categories.searchwithstopwords" : this.getCirculaire().setCategories(TransformUtil.arrayFieldTreatment(this.getCirculaire().getCategories(),value));
                              break;
    case "ministeresDeposants.searchwithstopwords" : this.getCirculaire().setMinisteresDeposants(TransformUtil.arrayFieldTreatment(this.getCirculaire().getMinisteresDeposants(),value));
                          break;
    case "domaines.searchwithstopwords" : this.getCirculaire().setDomaines( TransformUtil.arrayFieldTreatment(this.getCirculaire().getDomaines(),value));
                break;
    case "motsCles.searchwithstopwords" : this.getCirculaire().setMotsCles( TransformUtil.arrayFieldTreatment(this.getCirculaire().getMotsCles(),value));
                break;
    case "textesReferences.texteReference.searchwithstopwords" :  TransformUtil.textReferenceTreatment(value,this.getCirculaire().getTextesReferences());
    break;
    default : break;
    }
  }

}
