package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import co.elastic.clients.elasticsearch.core.search.TotalHits;
import co.elastic.clients.elasticsearch.core.search.TotalHitsRelation;
import fr.gouv.lf.commons.impl.model.accord.Accord;
import fr.gouv.lf.commons.impl.model.attachment.Attachment;
import fr.gouv.lf.engine.api.model.response.consult.ConsultAccoResponse;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

@RunWith(MockitoJUnitRunner.class)
public class GetAccoFactoryTest {

  GetAccoFactory getAccoFactory;

  @Before
  public void init() {
    getAccoFactory = new GetAccoFactory();
  }

  @Test
  public void testbuildQueryForAccoText() {
    SearchRequest request = getAccoFactory.buildQuery(new SearchRequest.Builder(), "acco_20200013_0000_0019.pdf").build();
    assertNotNull("La reqûete générée est nulle.", request);
  }

  @Test
  public void testbuildQueryForAccoWithHighlight() {
    SearchRequest request = getAccoFactory.buildQuery(new SearchRequest.Builder(), "acco_20200013_0000_0019.pdf", "highlight").build();
    assertNotNull("La reqûete générée est nulle.", request);
  }

  @Mock
  private SearchResponse<Accord> esResponse;
  @Mock
  private HitsMetadata<Accord> esHits;
  @Mock
  private Hit<Accord> hit;
  @InjectMocks
  private TotalHits totalhits = TotalHits.of(q -> q.value(1).relation(TotalHitsRelation.Eq));

  @Test
  public void testTransformAccoTextResponse() throws ParseException {

    final String TEST_DATE_1  = "2021-04-02T15:26:58";
    final String TEST_DATE_2  = "2021-04-02T15:26:58.155";
    final String TEST_DATE_3  = "2021-04-02T15:26:58.155000000";

    List<Hit<Accord>> hits = List.of(hit);
    PowerMockito.when(esResponse.hits()).thenReturn(esHits);
    PowerMockito.when(esHits.total()).thenReturn(totalhits);
    PowerMockito.when(esHits.hits()).thenReturn(hits);
    PowerMockito.when(esResponse.took()).thenReturn(100L);

    String format = "yyyy-MM-dd'T'HH:mm:ss";
    Date targetDate = new SimpleDateFormat(format).parse(TEST_DATE_1);

    Accord accord = new Accord();
    Attachment attachment = new Attachment();
    attachment.setDate(targetDate);
    accord.setAttachment(attachment);

    PowerMockito.when(hit.source()).thenReturn(accord);
    ConsultAccoResponse response = getAccoFactory.transform(esResponse);

    assertNotNull("La response générée est nulle.", response);
    assertEquals(targetDate, response.getAcco().getAttachment().getDate());

    format = "yyyy-MM-dd'T'HH:mm:ss.S";
    targetDate = new SimpleDateFormat(format).parse(TEST_DATE_2);

    attachment.setDate(targetDate);
    accord.setAttachment(attachment);

    PowerMockito.when(hit.source())
      .thenReturn(accord);
    response = getAccoFactory.transform(esResponse);

    assertNotNull("La response générée est nulle.", response);
    System.out.println(MessageFormat.format("Parsed date is : [{0,date,"+format+"}]", response.getAcco().getAttachment().getDate()));
    assertEquals(targetDate, response.getAcco().getAttachment().getDate());

    // Helas avec un simpleDateFormat on ne peut pas aller au delà de la milisecondes...donc....
    DateTimeFormatter dateFormatter  = new DateTimeFormatterBuilder()
      .appendPattern("yyyy-MM-dd'T'HH:mm:ss.n")
      .toFormatter();
    targetDate = Date.from(dateFormatter.parse(TEST_DATE_3, LocalDateTime::from).atZone(ZoneId.systemDefault()).toInstant());

    attachment.setDate(targetDate);
    accord.setAttachment(attachment);
    PowerMockito.when(hit.source())
      .thenReturn(accord);
    response = getAccoFactory.transform(esResponse);

    assertNotNull("La response générée est nulle.", response);
    System.out.println(MessageFormat.format("Parsed date is : [{0,date,"+format+"}]", response.getAcco().getAttachment().getDate()));
    assertEquals(targetDate, response.getAcco().getAttachment().getDate());

  }
}
