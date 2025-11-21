package fr.gouv.lf.www.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ui.Model;
import org.springframework.web.util.UriUtils;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.www.form.SearchForm;

import java.nio.charset.StandardCharsets;

public class PagerUtils {

  private PagerUtils() {
      super();
  }

  public static void calculPage(WebContext thymeleafContext, Long nbResultat, SearchForm form) {

      long nbPages = getNbPages(nbResultat, form);
      long endPage = getEndPage(nbPages, form);
      long beginPage = getBeginPage(nbPages,endPage,form);

      if(endPage-beginPage==nbPages-1 && nbPages>5) {
        endPage = 1;
      }

      thymeleafContext.setVariable("beginPage", beginPage);
      thymeleafContext.setVariable("endPage", endPage);
      thymeleafContext.setVariable("nbTotalPages", nbPages);
  }

  public static void calculPage(Model model, Long nbResultat, SearchForm form) {

      long nbPages = getNbPages(nbResultat, form);
      long endPage = getEndPage(nbPages, form);
      long beginPage = getBeginPage(nbPages, endPage,form);

      if(endPage-beginPage==nbPages-1 && nbPages>5) {
        endPage = 1;
      }

      model.addAttribute("beginPage", beginPage);
      model.addAttribute("endPage", endPage);
      model.addAttribute("nbTotalPages", nbPages);
  }

  private static long getNbPages(long nbResultat, SearchForm form) {
      return (nbResultat + form.getPageSize() - 1) / form.getPageSize();
  }

  private static long getBeginPage(long nbPages,long endPage, SearchForm form) {
      long beginPage;

      if (form.getPage() > 3 && form.getPage() <= nbPages) {
        if(nbPages<=5) {
            beginPage=2L;
        }else {
            beginPage = form.getPage() - 2L;
        }

      }else {
        beginPage=1;
      }

      if(beginPage>nbPages) {
        beginPage=1;
      }

      return beginPage;
  }

  private static long getEndPage(long nbPages, SearchForm form) {
      long endPage;
      if (form.getPage() < nbPages-2) {
        if(nbPages<=5) {
            endPage = nbPages-1L;
        }else {
            endPage = form.getPage()+2L;

        }
      } else {
        endPage = nbPages;
      }

      //Control de cohérence pour s'assurer de ne pas dépasser la limite réelle
      if(endPage>nbPages) {
        endPage=nbPages;
      }

      return endPage;
  }

  /**
   * Encode le path en utilisant l'encodage UTF-8.
   * Wrapper nécessaire pour Thymeleaf.
   *
   * @param path Le chemin à encoder
   * @return Le chemin encodé
   */
  public static String encodePath(String path) {
    return UriUtils.encodePath(path, StandardCharsets.UTF_8);
  }
}
