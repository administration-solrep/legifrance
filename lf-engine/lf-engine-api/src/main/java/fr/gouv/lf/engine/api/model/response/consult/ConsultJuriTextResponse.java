package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.engine.api.util.TransformUtil;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "réponse de consultation d'un texte de Jurisprudence judiciaire")
public class ConsultJuriTextResponse extends ConsultResponse {

  @Schema(description="Texte")
  private TexteSimple text;

  public TexteSimple getText() {
      return text;
  }

  public void setText(TexteSimple text) {
      this.text = text;
  }

  @Override
  public void fieldSetter(String field, String value) {

    switch (field) {
    case "titreLong.searchwithstopwords" : this.getText().setTitre(value);
      break;
    case "texteHtml" : this.getText().setTexteHtml(value);
      break;
    case "num.search" : this.getText().setNum(value);
      break;
    case "nor.search" : this.getText().setNor(value);
      break;
    case "decisionAttaquee.formation.searchwithstopwords" : this.getText().getDecisionAttaquee().setFormation(value);
      break;
    case "solution" : this.getText().setSolution(value);
      break;
    case "rapporteur.searchwithstopwords" : this.getText().setRapporteur(value);
      break;
    case "commissaire.searchwithstopwords" : this.getText().setCommissaire(value);
      break;
    case "sommaire.autreResume.searchwithstopwords" :
    case "sommaire.abstrats.searchwithstopwords" :
    case "sommaire.resumePrincipal.searchwithstopwords" : TransformUtil.sommaireTreatment(field,value,this.getText().getSommaire());
      break;
    case "ecli.search" : this.getText().setEcli(value);
      break;
    case "citationJpHtml.searchhtmlwithstopwords" :
    case "citationJpHtml.searchwithstopwords" : this.getText().setCitationJpHtml(value);
      break;
    case "titreJo.searchwithstopwords" : this.getText().setTitreJo(value);
      break;
    case "president.searchwithstopwords" : this.getText().setPresident(value);
      break;
    case "avocatGl.searchwithstopwords" : this.getText().setAvocatGl(value);
      break;
    case "avocats.searchwithstopwords" : this.getText().setAvocats(value);
      break;
    case "numeroAffaire.search" : this.getText().setNumeroAffaire(TransformUtil.arrayFieldTreatment(this.getText().getNumeroAffaire(),value));
      break;
    case "liens.title.search" :
    case "liens.title.searchwithstopwords" : TransformUtil.liensTitleTreatment(field,value,this.getText().getLiens());
    break;
    default:break;
    }
  }

}
