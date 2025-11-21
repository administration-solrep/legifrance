package fr.gouv.lf.www.search.controller;

import fr.gouv.lf.www.form.SearchForm;
import fr.gouv.lf.www.utils.PagerUtils;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.ui.Model;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import static org.junit.Assert.assertEquals;

@RunWith(MockitoJUnitRunner.class)
public class AbstractSearchControllerTest {

  AbstractSearchControllerMock controller;
  SearchForm form;
  WebContext context;

  @Mock
  private Model model;

  @Mock
  private HttpServletRequest request;
  @Mock
  private HttpServletResponse response;
  @Mock
  private ServletContext servletContext;

  @Before
  public void init() {
    controller = new AbstractSearchControllerMock();
    form = new SearchForm();
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    context = new WebContext(webExchange);
  }

  @Test
  public void calculPageModel1() {
    form.setPage(2);
    form.setPageSize(5);
    Long nbResult = 13L;
    PagerUtils.calculPage(model, nbResult, form);
    Mockito.verify(model, Mockito.times(1)).addAttribute("beginPage", 1L);
    Mockito.verify(model, Mockito.times(1)).addAttribute("endPage", 3L);
    Mockito.verify(model, Mockito.times(1)).addAttribute("nbTotalPages", 3L);

  }

  @Test
  public void calculPageModel2() {
    form.setPage(8);
    form.setPageSize(5);
    Long nbResult = 500L;
    PagerUtils.calculPage(model, nbResult, form);
    Mockito.verify(model, Mockito.times(1)).addAttribute("beginPage", 6L);
    Mockito.verify(model, Mockito.times(1)).addAttribute("endPage", 10L);
    Mockito.verify(model, Mockito.times(1)).addAttribute("nbTotalPages", 100L);
  }

  @Test
  public void calculPageModel3() {
    form.setPage(99);
    form.setPageSize(5);
    Long nbResult = 500L;
    PagerUtils.calculPage(model, nbResult, form);
    Mockito.verify(model, Mockito.times(1)).addAttribute("beginPage", 97L);
    Mockito.verify(model, Mockito.times(1)).addAttribute("endPage", 100L);
    Mockito.verify(model, Mockito.times(1)).addAttribute("nbTotalPages", 100L);
  }

  @Test
  public void calculPageContext1() {
    form.setPage(2);
    form.setPageSize(5);
    Long nbResult = 13L;
    PagerUtils.calculPage(context, nbResult, form);

    assertEquals(1L, context.getVariable("beginPage"));
    assertEquals(3L, context.getVariable("endPage"));
    assertEquals(3L, context.getVariable("nbTotalPages"));

  }

  @Test
  public void calculPageContext2() {
    form.setPage(8);
    form.setPageSize(5);
    Long nbResult = 500L;
    PagerUtils.calculPage(context, nbResult, form);

    assertEquals(6L, context.getVariable("beginPage"));
    assertEquals(10L, context.getVariable("endPage"));
    assertEquals(100L, context.getVariable("nbTotalPages"));

  }

  @Test
  public void calculPageContext3() {
    form.setPage(99);
    form.setPageSize(5);
    Long nbResult = 500L;
    PagerUtils.calculPage(context, nbResult, form);

    assertEquals(97L, context.getVariable("beginPage"));
    assertEquals(100L, context.getVariable("endPage"));
    assertEquals(100L, context.getVariable("nbTotalPages"));
  }
}
