package fr.gouv.lf.www.processor;

import java.util.Set;

import org.thymeleaf.dialect.AbstractProcessorDialect;
import org.thymeleaf.processor.IProcessor;
import org.thymeleaf.templatemode.TemplateMode;

import com.google.common.collect.ImmutableSet;

public class SpacesDialect extends AbstractProcessorDialect {

  private final TemplateMode templateMode;

  public SpacesDialect(String name, String prefix, int precedence, TemplateMode templateMode) {
      super(name, prefix, precedence);
      this.templateMode = templateMode;
  }

  public SpacesDialect() {
      this("spaces", "spaces", 100000, TemplateMode.HTML);
  }

  @Override
  public Set<IProcessor> getProcessors(String dialectPrefix) {
      return ImmutableSet.of(new EmptyTextProcessor(templateMode, getDialectProcessorPrecedence()),
            new AttributesInnerWhitespacesProcessor(templateMode, getDialectProcessorPrecedence()));
  }

}
