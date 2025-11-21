package fr.gouv.lf.engine.service;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class HighlightProcessServiceTest {
    private final String MARK_END = "</mark>";

    @Test
    public void correctHighlightTest_string_containing_num_article_highlight_corrected(){
        //Given
        List<String> listText = new ArrayList<>();
        String text = "\"<p></p>   Par dérogation aux dispositions des articles <mark>L. 211</mark>-1 à <mark>L. 211</mark>-3, la commune de Saint-Barthélemy peut fixer <mark>L. 211-</mark>1 et <mark>L. 211-</mark>3 percevoir une taxe sur les débarquements de passagers par voie maritime, dont le montant est fixé par délibération du conseil municipal dans la limite de 4,57 euros par passager, pour financer l'amélioration des installations portuaires.<p></p><p></p>";
        String expectedResult = "\"<p></p>   Par dérogation aux dispositions des articles <mark>L. 211-1</mark> à <mark>L. 211-3</mark>, la commune de Saint-Barthélemy peut fixer <mark>L. 211-1</mark> et <mark>L. 211-3</mark> percevoir une taxe sur les débarquements de passagers par voie maritime, dont le montant est fixé par délibération du conseil municipal dans la limite de 4,57 euros par passager, pour financer l'amélioration des installations portuaires.<p></p><p></p>";
        listText.add(text);

        //When
        List<String> highlights = HighlightProcessService.correctHighlight(listText);

        //Then
        Assert.assertNotNull(highlights);
      Assert.assertEquals("Expected result", expectedResult, highlights.getFirst());
    }
}
