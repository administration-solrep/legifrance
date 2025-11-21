package fr.gouv.lf.www.processor;

import org.springframework.util.StringUtils;
import org.thymeleaf.context.ITemplateContext;
import org.thymeleaf.model.IText;
import org.thymeleaf.processor.text.AbstractTextProcessor;
import org.thymeleaf.processor.text.ITextStructureHandler;
import org.thymeleaf.templatemode.TemplateMode;

public class EmptyTextProcessor extends AbstractTextProcessor {

  EmptyTextProcessor(TemplateMode templateMode, int precedence) {
      super(templateMode, precedence);
  }

  @Override
  public void doProcess(ITemplateContext context, IText text,
        ITextStructureHandler structureHandler) {
      String content = text.getText();
      if (!StringUtils.hasText(content)) {
        structureHandler.removeText();
      }
  }

}
