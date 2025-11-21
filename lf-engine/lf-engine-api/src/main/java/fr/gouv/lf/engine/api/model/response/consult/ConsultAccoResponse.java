package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.accord.Accord;
import fr.gouv.lf.engine.api.util.TransformUtil;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Réponse à une requête de consultation d'un accord d'entreprise")
public class ConsultAccoResponse extends ConsultResponse {

  @Schema(description="Accord d'entreprise")
  private Accord acco;

  public Accord getAcco() {
      return acco;
  }

  public void setAcco(Accord acco) {
      this.acco = acco;
  }

  @Override
  public void fieldSetter(String field, String value) {

    switch(field) {
    case "titreTexte.searchwithstopwords" : this.getAcco().setTitreTexte(value);
                              break;
    case "raisonSociale.searchwithstopwords" : this.getAcco().setRaisonSociale(value);
        break;
    case "siret.search" : this.getAcco().setSiret(value);
        break;
    case "codeIdcc.search" : this.getAcco().setCodeIdcc(value);
        break;
    case "codeApe.search" : this.getAcco().setCodeApe(value);
        break;
    case "numero.search" : this.getAcco().setNumero(value);
        break;
    case "themes.libelle.searchwithstopwords" : TransformUtil.themesTreatment(this.getAcco().getThemes(), field, value);
    break;
    case "syndicats.libelle" : TransformUtil.syndicatsTreatment(this.getAcco().getSyndicats(), field, value);
    break;
    default : break;
    }
  }

}
