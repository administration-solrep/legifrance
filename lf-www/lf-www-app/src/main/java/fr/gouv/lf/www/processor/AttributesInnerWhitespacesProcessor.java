package fr.gouv.lf.www.processor;

import org.thymeleaf.context.ITemplateContext;
import org.thymeleaf.model.IAttribute;
import org.thymeleaf.model.IProcessableElementTag;
import org.thymeleaf.processor.AbstractProcessor;
import org.thymeleaf.processor.element.IElementTagProcessor;
import org.thymeleaf.processor.element.IElementTagStructureHandler;
import org.thymeleaf.processor.element.MatchingAttributeName;
import org.thymeleaf.processor.element.MatchingElementName;
import org.thymeleaf.templatemode.TemplateMode;

public class AttributesInnerWhitespacesProcessor extends AbstractProcessor
      implements IElementTagProcessor {

  AttributesInnerWhitespacesProcessor(TemplateMode templateMode, int precedence) {
      super(templateMode, precedence);
  }

  @Override
  public void process(ITemplateContext context, IProcessableElementTag tag,
        IElementTagStructureHandler structureHandler) {
      IAttribute[] attributes = tag.getAllAttributes();
      for (int i = attributes.length - 1; i >= 0; --i) {
        structureHandler
              .removeAttribute(attributes[i].getAttributeDefinition().getAttributeName());
      }
      for (IAttribute attribute : attributes) {
        structureHandler.replaceAttribute(attribute.getAttributeDefinition().getAttributeName(),
              attribute.getAttributeCompleteName(), attribute.getValue(),
              attribute.getValueQuotes());
      }
  }

  @Override
  public MatchingElementName getMatchingElementName() {
      return MatchingElementName.forAllElements(getTemplateMode());
  }

  @Override
  public MatchingAttributeName getMatchingAttributeName() {
      return MatchingAttributeName.forAllAttributes(getTemplateMode());
  }

}
