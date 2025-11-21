package fr.gouv.lf.www.consult.url.anciensite;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.www.consult.kali.service.KaliConsultService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.text.ParseException;
import java.util.List;

@Controller
@RequestMapping(value = "/affichIDCCArticle.do")
public class AffichIDCCArticleProxyControllerImpl implements AffichIDCCArticleProxyController {

  @Autowired
  KaliConsultService kaliConsultService;

  @Override
  public ModelAndView processUrl(HttpServletRequest request, HttpServletResponse response)
        throws ParseException {
      StringBuilder urlRedirect = new StringBuilder("/");
      // XXX : Data validation
      String categorieLien = DataValidationUtil.validateText(request.getParameter("categorieLien"),
            Action.TEXT, "catégorie du lien");
      String dateTexte = DataValidationUtil.validateText(request.getParameter("dateTexte"),
            Action.TEXT, "date du texte");
      String idArticle = DataValidationUtil.validateId(request.getParameter("idArticle"));
      urlRedirect.append("conv_coll/article/");

      if (StringUtils.isNotBlank(categorieLien) && !"cid".equalsIgnoreCase(categorieLien)) {

        // Si catégorie lien = id
        searchById(urlRedirect, idArticle, dateTexte);
      } else {
        // Si catégorie lien cid
        searchByCid(urlRedirect, idArticle, dateTexte);
      }

      RedirectView rv = new RedirectView(urlRedirect.toString());
      rv.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
      return new ModelAndView(rv);
  }

  private void searchByCid(StringBuilder urlRedirect, String idArticle, String dateTexte) {
      // On recherche les articles avec ce CID
      List<Article> listArticle = kaliConsultService.getArticleByCid(idArticle);
      if (listArticle != null && !listArticle.isEmpty()) {

        Article myArticle = searchArticleFromCid(listArticle, dateTexte);

        // On construit le lien en fonction de l'article sélectionné
        urlRedirect.append(myArticle.getId() + "/");
        if (myArticle.getConteneurs().size() > 0) {
      // Si l'article est trouvé on identifie la date de consultation à sa date de début
          urlRedirect.append("?idConteneur=" + myArticle.getConteneurs().get(0).getCid());
    }
      } else {
        // si la liste est vide on essaie de recherche par id
        searchById(urlRedirect, idArticle, dateTexte);
      }
  }

  private void searchById(StringBuilder urlRedirect, String idArticle, String dateTexte) {
    urlRedirect.append(idArticle + "/");

    // Sinon on cherche si on trouve l'article en base
    Article article = kaliConsultService.getArticleDetail(idArticle);

    if (article != null && article.getConteneurs().size() > 0) {
      // Si l'article est trouvé on identifie la date de consultation à sa date de début
      urlRedirect.append("?idConteneur=" + article.getConteneurs().get(0).getCid());
    }
  }

  private Article searchArticleFromCid(List<Article> listArticle, String dateTexte) {
      Article myArticle = null;
      if (listArticle.size() == 1) {
        // Si on ne trouve qu'un seul article
        myArticle = listArticle.get(0);

      } else if (StringUtils.isNotBlank(dateTexte) && !LegifranceDateUtils
            .formatDate(LegifranceDateUtils.getNullValue(), "yyyyMMdd").equals(dateTexte)) {
        // Si il existe une date on cherche le premier article qui commence avant notre date
        // La liste est ordonnée en date début DESC
        for (Article article : listArticle) {
            if (article.getDateDebut().before(LegifranceDateUtils.asDate(dateTexte, "yyyyMMdd"))) {
              myArticle = article;
              break;
            }
        }

        if (myArticle == null) {
            // si on a pas trouvé d'article on prend le plus récent
            myArticle = listArticle.get(0);
        }

      } else {
        // Sinon on prend l'article le plus récent
        myArticle = listArticle.get(0);
      }

      return myArticle;
  }

}
