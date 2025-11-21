package spec.extension;

import org.concordion.api.Element;
import org.concordion.api.Resource;
import org.concordion.api.extension.ConcordionExtender;
import org.concordion.api.extension.ConcordionExtension;
import org.concordion.api.listener.AbstractRunEvent;
import org.concordion.api.listener.RunFailureEvent;
import org.concordion.api.listener.RunIgnoreEvent;
import org.concordion.api.listener.RunListener;
import org.concordion.api.listener.RunStartedEvent;
import org.concordion.api.listener.RunSuccessEvent;
import org.concordion.api.listener.ThrowableCaughtEvent;
import spec.search.SearchFixture;

public class MainStatExtension implements ConcordionExtension, RunListener {
  private String name;


  public MainStatExtension() {
  }

  public void addTo(ConcordionExtender concordionExtender) {
      concordionExtender.withRunListener(this);
      concordionExtender.withLinkedCSS("/spec/extension/css/metroui.css", new Resource("/metroui.css"));
      concordionExtender.withLinkedCSS("/spec/extension/css/markdownStat.css", new Resource("/markdownStat.css"));
      concordionExtender.withLinkedJavaScript( "/spec/extension/js/jquery.js", new Resource("/jquery.js"));
      concordionExtender.withLinkedJavaScript( "/spec/extension/js/metroui.js", new Resource("/metroui.js"));
      concordionExtender.withLinkedJavaScript( "/spec/extension/js/amcore.js", new Resource("/amcore.js"));
      concordionExtender.withLinkedJavaScript( "/spec/extension/js/amcharts.js", new Resource("/amcharts.js"));
      concordionExtender.withLinkedJavaScript( "/spec/extension/js/amanimated.js", new Resource("/amanimated.js"));
      concordionExtender.withLinkedJavaScript( "/spec/extension/js/script.js", new Resource("/script.js"));
  }

  public void throwableCaught(ThrowableCaughtEvent event) {
      this.writeText(event.getElement(), "threw exception");
  }

  public void runStarted(RunStartedEvent runStartedEvent) {
  }

  public void successReported(RunSuccessEvent event) {
      this.writeText(event);
  }

  public void failureReported(RunFailureEvent event) {
      this.writeText(event);
  }

  public void ignoredReported(RunIgnoreEvent event) {
      this.writeText(event);
  }

  private void writeText(AbstractRunEvent event) {
      String total  = SearchFixture.totaux.get(event.getResultSummary().getSpecificationDescription());
      if (total == null){
        total = "pas de tests";
      }
      this.writeText(event.getElement(), total);
  }

  private void writeText(Element element, String text) {
      Element sister = new Element("counts");
      sister.appendText(text);
      element.appendSister(sister);
  }
}
