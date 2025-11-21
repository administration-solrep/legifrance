package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "réponse de consultation d'un texte CNIL")
public class ConsultCnilTextResponse extends ConsultResponse {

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

    switch(field) {
    case "titreLong.searchwithstopwords" : this.getText().setTitreLong(value);
                              break;
    case "titre.searchwithstopwords" : this.getText().setTitre(value);
        break;
    case "texteHtml" : this.getText().setTexteHtml(value);
        break;
    case "nor.search" : this.getText().setNor(value);
        break;
    default : break;
    }
  }
}
