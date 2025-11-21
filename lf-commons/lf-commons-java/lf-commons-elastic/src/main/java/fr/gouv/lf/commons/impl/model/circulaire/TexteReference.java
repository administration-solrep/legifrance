package fr.gouv.lf.commons.impl.model.circulaire;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Schema(description = "Objet représentant un texte de référence")
public class TexteReference {

  @Schema(description="Texte de référence")
  private String texteReference;

  @Schema(description="Lien vers le texte")
  private String url;

  public String getTexteReference() {
      return texteReference;
  }

  public void setTexteReference(String texteReference) {
      this.texteReference = texteReference;
  }

  public String getUrl() throws UnsupportedEncodingException {
      if (url != null) {
        return URLDecoder.decode(url, StandardCharsets.UTF_8);
      }
      return null;
  }

  public void setUrl(String url) {
      this.url = url;
  }

}
