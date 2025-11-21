package fr.gouv.lf.engine.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * Base interface for Engine API Controller
 *
 * @author lreignat
 *
 */
public interface EngineController {

  /**
   * Permet de pinguer le controller doit répondre pong
   *
   * @return
   */
  @RequestMapping(value = "/ping", method = RequestMethod.GET ,
        produces = MediaType.TEXT_PLAIN_VALUE)
  @Operation(description = "Teste le controller", summary = "Retourne pong")
  public default String ping() {
      return "pong";
  }

}
