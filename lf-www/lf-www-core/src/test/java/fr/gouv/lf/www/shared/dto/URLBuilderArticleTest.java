package fr.gouv.lf.www.shared.dto;

import static org.junit.Assert.assertEquals;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.junit.Test;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;

public class URLBuilderArticleTest {

  private static final Base originLEGI = Base.LEGI;
  private static final Base originCETA = Base.CETAT;
  private static final Base originCNIL = Base.CNIL;
  private static final Base originCONSTIT = Base.CONSTIT;
  private static final Base originJORF = Base.JORF;
  private static final Base originJUFI = Base.JUFI;
  private static final Base originJURI = Base.JURI;
  private static final Base originKALI = Base.KALI;
  private static final Base originUNKNOWN = Base.UNKNOWN;

  private static final String idText = "idText";
  private static final String idSection = "idSection";
  private static final String idArticle = "idArticle";

  private static final String natureCode = "CODE";
  private static final String natureLODA = "LODA";
  private static final String natureAutre = "AUTRE";

  private static final Date dateVersion = LegifranceDateUtils.asDate("1990-01-01");

  @Test
  public void articleURLNoId() throws Exception {

      String url = URLBuilder.defineArticleUrl("", originLEGI, natureCode, "", "", dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);

      url = URLBuilder.defineArticleUrl(idArticle, originLEGI, natureCode, "", "", dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);

      url = URLBuilder.defineArticleUrl("", originLEGI, natureCode, idText, "", dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);

      url = URLBuilder.defineArticleUrl(null, originLEGI, natureCode, idText, "", dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);

      url = URLBuilder.defineArticleUrl(idArticle, originLEGI, natureCode, null, "", dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);

      url = URLBuilder.defineArticleUrl(null, originLEGI, natureCode, null, "", dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);
  }

  @Test
  public void articleURLNoOrigin() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, null, natureCode, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);
  }

  @Test
  public void articleURLNullDate() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originLEGI, natureCode, idText, idSection,
            null, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/codes/section_lc/" + idText + "/" + idSection + "#" + idArticle, url);
  }

  @Test
  public void articleURLLegiCode() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originLEGI, natureCode, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/codes/section_lc/" + idText + "/" + idSection + "/" + LegifranceDateUtils.formatDate(dateVersion) + "#" + idArticle, url);
  }

  @Test
  public void articleURLLegiLODA() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originLEGI, natureLODA, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/loda/id/" + idArticle + "/" + LegifranceDateUtils.formatDate(dateVersion)
            + "#" + idArticle, url);
  }

  @Test
  public void articleURLLegiAutre() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originLEGI, natureAutre, idText,
            idSection, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/loda/id/" + idArticle + "/" + LegifranceDateUtils.formatDate(dateVersion)
            + "#" + idArticle, url);
  }

  @Test
  public void articleURLLegiNoNature() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originLEGI, null, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/loda/id/" + idArticle + "/" + LegifranceDateUtils.formatDate(dateVersion)
            + "#" + idArticle, url);
  }

  @Test
  public void articleURLCeta() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originCETA, null, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);
  }

  @Test
  public void articleURLCnil() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originCNIL, null, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);
  }

  @Test
  public void articleURLConstit() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originCONSTIT, null, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);
  }

  @Test
  public void articleURLJorf() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originJORF, null, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/jorf/id/" + idArticle, url);
  }

  @Test
  public void articleURLJufi() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originJUFI, null, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);
  }

  @Test
  public void articleURLJuri() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originJURI, null, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);
  }

  @Test
  public void articleURLKali() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originKALI, null, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/conv_coll/id/" + idArticle, url);
  }

  @Test
  public void articleURLUnknownOrigin() throws Exception {

      String url = URLBuilder.defineArticleUrl(idArticle, originUNKNOWN, null, idText, idSection,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);
  }

}
