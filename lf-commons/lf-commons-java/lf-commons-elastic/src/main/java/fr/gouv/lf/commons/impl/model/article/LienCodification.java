package fr.gouv.lf.commons.impl.model.article;

public class LienCodification extends Lien {

  public LienCodification() {
      super();
  }

  public LienCodification(String textCid, String textTitle, String linkType, String linkOrientation,
        String articleNum, String articleId, String natureText) {
      super(textCid, textTitle, linkType, linkOrientation, articleNum, articleId, natureText);
  }

}
