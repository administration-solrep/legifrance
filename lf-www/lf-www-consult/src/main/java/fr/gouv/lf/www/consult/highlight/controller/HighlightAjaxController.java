package fr.gouv.lf.www.consult.highlight.controller;

import java.text.ParseException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import fr.gouv.lf.www.consult.commons.dto.JSONResult;

@RestController
@RequestMapping(value = "/highlight")
@Scope("session")
public interface HighlightAjaxController {

  @RequestMapping(value = "/ajax/acco/id/{elementId}", method = RequestMethod.GET)
  public JSONResult getAccoById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/ceta/id/{elementId}", method = RequestMethod.GET)
  public JSONResult getCetaById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/circulaire/id/{elementId}", method = RequestMethod.GET)
  public JSONResult getCirculaireById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/cnil/id/{elementId}", method = RequestMethod.GET)
  public JSONResult getCnilById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/codes/section_lc/{textCid}/{sctCid}", method = RequestMethod.GET)
    public JSONResult getCodesById(@PathVariable(value = "textCid") String textCid, @PathVariable(value = "sctCid") String sctCid, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/codes/section_lc/{textCid}/{sctCid}/{date}", method = RequestMethod.GET)
    public JSONResult getCodesById(@PathVariable(value = "textCid") String textCid, @PathVariable(value = "sctCid") String sctCid, @PathVariable(value = "date") String date, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/cons/id/{elementId}", method = RequestMethod.GET)
    public JSONResult getConsById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/jorf/id/{elementId}", method = RequestMethod.GET)
  public JSONResult getJorfById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/jufi/id/{elementId}", method = RequestMethod.GET)
  public JSONResult getJufiById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/juri/id/{elementId}", method = RequestMethod.GET)
  public JSONResult getJuriById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/conv_coll/id/{elementId}", method = RequestMethod.GET)
    public JSONResult getKaliById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/loda/id/{elementId}", method = RequestMethod.GET)
    public JSONResult getLodaById(@PathVariable(value = "elementId") String elementId, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/loda/id/{elementId}/{date}", method = RequestMethod.GET)
    public JSONResult getLodaById(@PathVariable(value = "elementId") String elementId, @PathVariable(value = "date") String date, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/loda/texte_lc/{textId}", method = RequestMethod.GET)
    public JSONResult getLodaByText(@PathVariable(value = "textId") String textId, HttpServletRequest request, HttpServletResponse response) throws ParseException;

  @RequestMapping(value = "/ajax/loda/texte_lc/{textId}/{date}", method = RequestMethod.GET)
    public JSONResult getLodaByText(@PathVariable(value = "textId") String textId, @PathVariable(value = "date") String date, HttpServletRequest request, HttpServletResponse response) throws ParseException;


}
