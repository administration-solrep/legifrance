package fr.gouv.lf.www.consult.legi.controller;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.www.consult.legi.dto.LiensServicePublicArticleDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.text.ParseException;
import java.util.Date;
import java.util.Locale;

@RestController
public class ArticleLiensServicePublicControllerImpl implements ArticleLiensServicePublicController {
    private static Logger logger = LoggerFactory.getLogger(ArticleLiensServicePublicControllerImpl.class);

    private final static String ID_BUTTON_SERVICE_PUBLIC = "idButtonSP";

    @Autowired
    protected SpringTemplateEngine templateEngine;

    @Autowired
    ConsultService consultService;

    @RequestMapping(value = "", method = RequestMethod.GET)
    @Override
    public String getArticleLiensServicePublic(HttpServletRequest request, HttpServletResponse response) throws ParseException {
        response.setHeader("Content-Disposition", "attachment; filename=link.html");
      IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
      WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);

        try {
            // XXX : Data validation
            String articleId = DataValidationUtil.validateId(request.getParameter("articleId"));
            String articleCid = DataValidationUtil.validateId(request.getParameter("articleCid"));
            String texteCid = DataValidationUtil.validateId(request.getParameter("texteCid"));
            Date dateConsult = DataValidationUtil.validateDate(request.getParameter("dateConsult"),
                    null, DataValidationUtil.Action.DATE_ISO, "date de consultation");
            String fond = DataValidationUtil.validateId(request.getParameter("fond"));
            String context = DataValidationUtil.validateId(request.getParameter("context"));
            if(articleCid.isEmpty() && !articleId.isEmpty()) articleCid = articleId;

            // récupération des liens SP sur l'index des liens service public
            LiensServicePublicArticleDTO dto = new LiensServicePublicArticleDTO();
            if(!fond.equals("codes")) {
                dto = consultService.getServicePublicLinksArticle(context.equals("text")?texteCid:articleCid, fond);
            }else{
                dto = consultService.getServicePublicLinksArticle(articleCid, "code");
            }


            thymeleafContext.setVariable("liensServicePublicObject", dto);
            thymeleafContext.setVariable(ID_BUTTON_SERVICE_PUBLIC,
                    DataValidationUtil.validateText(request.getParameter(ID_BUTTON_SERVICE_PUBLIC),
                            DataValidationUtil.Action.TEXT, ID_BUTTON_SERVICE_PUBLIC));
            thymeleafContext.setVariable("dateConsult", dateConsult);

            return templateEngine.process("fragments/articleLiensServicePublic", thymeleafContext);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return templateEngine.process("fragments/erreurChargement", thymeleafContext);
        }

    }
}
