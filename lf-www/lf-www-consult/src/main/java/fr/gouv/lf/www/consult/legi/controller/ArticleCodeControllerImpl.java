package fr.gouv.lf.www.consult.legi.controller;

import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.menu.Menu;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;

import java.util.Date;

@Controller
public class ArticleCodeControllerImpl extends ArticleLegiController implements ArticleCodeController {

    @Override
    public ModelAndView displayArticleCode(@PathVariable String articleId, @PathVariable String date, HttpServletRequest request) {
        Date dateConsultation = DataValidationUtil.validateDate(date, null, Action.DATE_ISO, "date de version");
        return displayLegiArticle(articleId, dateConsultation, TextNature.CODE, request);
    }

    @Override
    public ModelAndView displayArticleCode(@PathVariable String articleId, HttpServletRequest request) {
        return displayLegiArticle(articleId, new Date(), TextNature.CODE, request); // par défaut dateConsultation = date du jour
    }

    @Override
    protected String getMyMenu() {
        return Menu.CODES.toString();
    }

}
