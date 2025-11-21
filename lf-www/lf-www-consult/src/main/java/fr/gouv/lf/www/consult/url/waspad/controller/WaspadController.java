package fr.gouv.lf.www.consult.url.waspad.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.legi.dto.ArticleDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;

@Controller
@RequestMapping(value = "/waspad")
public interface WaspadController {

  /**
   * méthode qui retourne un JorfTextDTO à partir de son NOR
   * @param nor
   * @return
   */
  @GetMapping(value = "/getJoByNor/{nor}")
  @ResponseBody
  JorfTextDTO getJoByNor(@PathVariable(value = "nor") String nor);

  /**
   * Méthode qui retourne un texte DTO code avec son ancien ID
   * @param ancienId
   * @return
   */

  TextDTO getCodeByAncienId(@PathVariable(value = "ancienId") String ancienId);

  /**
   * méthoode qui retourne un article DTO avec un Id du code parent et son numéro d'article
   * @param id
   * @param num
   * @return
   */
  ArticleDTO getArticleByIdAndNum(@PathVariable(value = "id") String id,@PathVariable(value = "num")  String num);

  fr.gouv.lf.www.consult.juri.dto.TextDTO getJuriByAncienId(@PathVariable(value = "ancienId") String ancienId);

  fr.gouv.lf.www.consult.cnil.dto.TextDTO getCnilByAncienId(@PathVariable(value = "ancienId") String ancienId);

}
