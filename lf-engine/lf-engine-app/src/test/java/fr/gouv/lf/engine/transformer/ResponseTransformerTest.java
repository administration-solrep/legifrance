package fr.gouv.lf.engine.transformer;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ResponseTransformerTest {

  @Test
  public void should_move_start_tag() {
    String original = "XXX Y<em>YY</em> ZZZ";
    String expected = "XXX <em>YYY</em> ZZZ";
    String tag = "em";
    doProcess(original, expected, tag);
  }

  @Test
  public void should_move_end_tag() {
    String original = "XXX <em>YY</em>Y ZZZ";
    String expected = "XXX <em>YYY</em> ZZZ";
    String tag = "em";
    doProcess(original, expected, tag);
  }

  @Test
  public void should_move_all_tags() {
    String original = "XXX Y<em>Y</em>Y ZZZ";
    String expected = "XXX <em>YYY</em> ZZZ";
    String tag = "em";
    doProcess(original, expected, tag);
  }

  @Test
  public void should_reduce_following_tags() {
    String original = "XXXX <em>YYY</em>Y<em> ZZZ</em>Z";
    String expected = "XXXX <em>YYYY ZZZZ</em>";
    String tag = "em";
    doProcess(original, expected, tag);
  }

  @Test
  public void should_compute_highlight() {
    String original = "<mark>Loi</mark> n° 85-1403 du 30 décembre 1985 de <mark>finances</mark> <mark>pou</mark>r<mark> 198</mark>6 (1)";
    String expected = "<mark>Loi</mark> n° 85-1403 du 30 décembre 1985 de <mark>finances</mark> <mark>pour 1986</mark> (1)";
    String tag = "mark";
    doProcess(original, expected, tag);
  }

  @Test
  public void should_fragments_are_reordered() {
    String phrase = "l'ordonnance de Villers-Cotterets du 25 août 1539 est méconnue dès lors que cet acte n'a pas été traduit ; En ce qui concerne le moyen tiré de la méconnaissance de l'ordonnance de Villers-Cotterêt du 25 août 1539 :";
    String fragment1 = "l'<mark>ordonnance</mark> de <mark>Villers-Cotterets</mark>";
    String fragment2 = "l'<mark>ordonnance</mark> de Villers-Cotterêt";
    List<String> textsList = new ArrayList<>();
    textsList.add(fragment2);
    textsList.add(fragment1);
    ResponseTransformer.sortFragmentsAccordingToTextOrder(textsList, phrase);
    assertEquals(fragment1, textsList.getFirst(), "Le fragment 1 doit être en premier");
    assertEquals(fragment2, textsList.getLast(), "Le fragment 2 doit être en second");
  }

  @Test
  public void should_fragments_are_not_reordered() {
    String phrase = "l'ordonnance de Villers-Cotterets du 25 août 1539 est méconnue dès lors que cet acte n'a pas été traduit ; En ce qui concerne le moyen tiré de la méconnaissance de l'ordonnance de Villers-Cotterêt du 25 août 1539 :";
    String fragment1 = "l'<mark>ordonnance</mark> de <mark>Villers-Cotterets</mark>";
    String fragment2 = "l'<mark>ordonnance</mark> de Villers-Cotterêt";
    List<String> textsList = new ArrayList<>();
    textsList.add(fragment1);
    textsList.add(fragment2);
    ResponseTransformer.sortFragmentsAccordingToTextOrder(textsList, phrase);
    assertEquals(fragment1, textsList.getFirst(), "Le fragment 1 doit être en premier");
    assertEquals(fragment2, textsList.getLast(), "Le fragment 2 doit être en second");
  }

  private void doProcess(String original, String expected, String tag) {
    String computed = ResponseTransformer.computeHighlight(original, tag);
    assertEquals(expected, computed);
  }

}
