package fr.gouv.lf.www.shared.dto;

import static org.junit.Assert.assertEquals;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.junit.Test;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;

public class URLBuilderTextTest {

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

  private static final String natureCode = "CODE";
  private static final String natureLODA = "LODA";
  private static final String natureAutre = "AUTRE";

  private static final Date dateVersion = LegifranceDateUtils.asDate("1990-01-01");

  @Test
  public void textURLNoId() throws Exception {

      String url = URLBuilder.defineTextUrlForVersion("", originLEGI, natureCode, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);

      url = URLBuilder.defineTextUrlForVersion(null, originLEGI, natureCode, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);
  }

  @Test
  public void textURLNoOrigin() throws Exception {

      String url = URLBuilder.defineTextUrlForVersion(idText, null, natureCode, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);
  }

  @Test
  public void textURLNullDate() throws Exception {

      String url = URLBuilder.defineTextUrlForVersion(idText, originLEGI, natureCode, null, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/codes/texte_lc/" + idText, url);
  }

  @Test
  public void textURLLegiCode() throws Exception {
    String dateText = "";
    if (dateVersion != null && !LegifranceDateUtils.isDateOfTheDay(dateVersion)) {
      dateText = LegifranceDateUtils.formatDate(dateVersion);
      }
      String url = URLBuilder.defineTextUrlForVersion(idText, originLEGI, natureCode, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/codes/texte_lc/" + idText + "/" + dateText, url);
  }

  @Test
  public void textURLLegiLODA() throws Exception {
    String dateText = "";
    if (dateVersion != null && !LegifranceDateUtils.isDateOfTheDay(dateVersion)) {
      dateText = LegifranceDateUtils.formatDate(dateVersion);
      }
      String url = URLBuilder.defineTextUrlForVersion(idText, originLEGI, natureLODA, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/loda/id/" + idText + "/" + dateText, url);
  }

  @Test
  public void textURLLegiAutre() throws Exception {
    String dateText = "";
    if (dateVersion != null && !LegifranceDateUtils.isDateOfTheDay(dateVersion)) {
      dateText = LegifranceDateUtils.formatDate(dateVersion);
      }
      String url = URLBuilder.defineTextUrlForVersion(idText, originLEGI, natureAutre, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/loda/id/" + idText + "/" + dateText, url);
  }

  @Test
  public void textURLLegiNoNature() throws Exception {
    String dateText = "";
    if (dateVersion != null && !LegifranceDateUtils.isDateOfTheDay(dateVersion)) {
      dateText = LegifranceDateUtils.formatDate(dateVersion);
      }
      String url = URLBuilder.defineTextUrlForVersion(idText, originLEGI, null, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/loda/id/" + idText + "/" + dateText, url);
  }

  @Test
  public void textURLCeta() throws Exception {

      String url = URLBuilder.defineTextUrlForVersion(idText, originCETA, null, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/ceta/id/" + idText, url);
  }

  @Test
  public void textURLCnil() throws Exception {

      String url = URLBuilder.defineTextUrlForVersion(idText, originCNIL, null, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/cnil/id/" + idText, url);
  }

  @Test
  public void textURLConstit() throws Exception {

      String url = URLBuilder.defineTextUrlForVersion(idText, originCONSTIT, null, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/cons/id/" + idText, url);
  }

  @Test
  public void textURLJorf() throws Exception {

      String url = URLBuilder.defineTextUrlForVersion(idText, originJORF, null, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/jorf/id/" + idText, url);
  }

  @Test
  public void textURLJufi() throws Exception {

      String url = URLBuilder.defineTextUrlForVersion(idText, originJUFI, null, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/jufi/id/" + idText, url);
  }

  @Test
  public void textURLJuri() throws Exception {

      String url = URLBuilder.defineTextUrlForVersion(idText, originJURI, null, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/juri/id/" + idText, url);
  }

  @Test
  public void textURLKali() throws Exception {

      String url = URLBuilder.defineTextUrlForVersion(idText, originKALI, null, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/conv_coll/id/" + idText, url);
  }

  @Test
  public void textURLUnknownOrigin() throws Exception {

      String url = URLBuilder.defineTextUrlForVersion(idText, originUNKNOWN, null, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("", url);
  }

}
