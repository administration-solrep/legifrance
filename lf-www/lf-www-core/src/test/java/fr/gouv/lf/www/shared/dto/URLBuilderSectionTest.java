package fr.gouv.lf.www.shared.dto;

import static org.junit.Assert.assertEquals;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;

public class URLBuilderSectionTest {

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

  private static final String natureCode = "CODE";
  private static final String natureLODA = "LODA";
  private static final String natureAutre = "AUTRE";

  private static final Date dateVersion = LegifranceDateUtils.asDate("1990-01-01");

  @Test
  public void sectionURLNoId() throws Exception {

      /*String idSection, Base sectionOrigin, String nature,
              String idText, Date dateVersion, DateFormat dateFormat*/
      String url = URLBuilder.defineSectionUrl("", originLEGI, natureCode, "", dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);

      url = URLBuilder.defineSectionUrl(idSection, originLEGI, natureCode, "", dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);

      url = URLBuilder.defineSectionUrl("", originLEGI, natureCode, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);

      url = URLBuilder.defineSectionUrl(null, originLEGI, natureCode, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);

      url = URLBuilder.defineSectionUrl(idSection, originLEGI, natureCode, null, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);

      url = URLBuilder.defineSectionUrl(null, originLEGI, natureCode, null, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);
  }

  @Test
  public void sectionURLNoOrigin() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, null, natureCode, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);
  }

  @Test
  public void sectionURLNullDate() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originLEGI, natureCode, idText, null, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/codes/section_lc/" + idText + "/" + idSection + "#" + idSection, url);
  }

  @Test
  public void sectionURLLegiCode() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originLEGI, natureCode, idText,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/codes/section_lc/" + idText + "/" + idSection + "/"
            + LegifranceDateUtils.formatDate(dateVersion) + "#" + idSection, url);
  }

  @Test
  public void sectionURLLegiLODA() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originLEGI, natureLODA, idText,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/loda/id/" + idText + "/" + LegifranceDateUtils.formatDate(dateVersion)
            + "#" + idSection, url);
  }

  @Test
  public void sectionURLLegiAutre() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originLEGI, natureAutre, idText,
            dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/loda/id/" + idText + "/" + LegifranceDateUtils.formatDate(dateVersion)
            + "#" + idSection, url);
  }

  @Test
  public void sectionURLLegiNoNature() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originLEGI, null, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/loda/id/" + idText + "/" + LegifranceDateUtils.formatDate(dateVersion)
            + "#" + idSection, url);
  }

  @Test
  public void sectionURLCeta() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originCETA, null, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);
  }

  @Test
  public void sectionURLCnil() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originCNIL, null, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);
  }

  @Test
  public void sectionURLConstit() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originCONSTIT, null, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);
  }

  @Test
  public void sectionURLJorf() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originJORF, null, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/jorf/id/" + idText + "#" + idSection, url);
  }

  @Test
  public void sectionURLJufi() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originJUFI, null, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);
  }

  @Test
  public void sectionURLJuri() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originJURI, null, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);
  }

  @Test
  public void sectionURLKali() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originKALI, null, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals("/conv_coll/id/" + idSection, url);
  }

  @Test
  public void sectionURLUnknownOrigin() throws Exception {

      String url = URLBuilder.defineSectionUrl(idSection, originUNKNOWN, null, idText, dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT)));
      assertEquals(StringUtils.EMPTY, url);
  }

}
