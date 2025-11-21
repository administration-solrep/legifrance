package fr.gouv.lf.www.consult.url.jopdf.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 *
 * @author legifrance
 *
 */
public interface JoPdfRedirectService {

  /**
   *
   * @param request
   * @param response
   * @return
   */
  boolean redirect(HttpServletRequest request, HttpServletResponse response) throws IOException;
}
