package spec.extension;

import org.concordion.api.Element;
import org.concordion.api.ResultSummary;
import org.concordion.api.extension.ConcordionExtender;
import org.concordion.api.extension.ConcordionExtension;
import org.concordion.api.listener.ExampleEvent;
import org.concordion.api.listener.ExampleListener;
import org.concordion.api.listener.SpecificationProcessingEvent;
import org.concordion.api.listener.SpecificationProcessingListener;
import spec.search.SearchFixture;

public class MarkdownStatExtension implements ConcordionExtension, SpecificationProcessingListener, ExampleListener {

  private long sucesses = 0;
  private long others = 0;
  private String name;
  private String testName;
  private Element containerResultPanel;
  private boolean currentTestHasErrors = false;
  private String currentTestTotals = "";
  @Override
  public void addTo(ConcordionExtender concordionExtender) {

      concordionExtender.withSpecificationProcessingListener(this);
      concordionExtender.withExampleListener(this);
  }

  @Override
  public void beforeExample(ExampleEvent exampleEvent) {
      currentTestHasErrors = false;
      name = exampleEvent.getResultSummary().getSpecificationDescription().split("#")[0];
      testName = exampleEvent.getResultSummary().getSpecificationDescription().split("#")[1];
  }

  @Override
  public void afterExample(ExampleEvent event) {
      final ResultSummary resultSummary = event.getResultSummary();
      long failed = resultSummary.getExceptionCount() + resultSummary.getFailureCount() + resultSummary.getIgnoredCount();
      sucesses += failed == 0 ? 1 : 0;
      others += failed > 0 ? 1 : 0;
      currentTestHasErrors = failed > 0;
      currentTestTotals = String.format("%s/%s", resultSummary.getSuccessCount(), resultSummary.getSuccessCount() + resultSummary.getExceptionCount() + resultSummary.getFailureCount() + resultSummary.getIgnoredCount());
  }

  @Override
  public void beforeProcessingSpecification(SpecificationProcessingEvent event) {
      Element element = event.getRootElement();
      containerResultPanel = new Element("div");
      containerResultPanel.addAttribute("id", "container-result-panel");
      element.appendChild(containerResultPanel);
  }

  @Override
  public void afterProcessingSpecification(SpecificationProcessingEvent event) {
      long total = sucesses + others;
      if (total > 0) {
        Element statSpan = new Element("div").addStyleClass("markdownStatSuccessesPercent");
        String text = String.format("(%.2f %% de tests réussis %s/%s)", sucesses / (float) total * 100, sucesses, total);
        statSpan.prependText(text);
        SearchFixture.totaux.put(name, text);
        containerResultPanel.prependChild(statSpan);
      }
  }

}
