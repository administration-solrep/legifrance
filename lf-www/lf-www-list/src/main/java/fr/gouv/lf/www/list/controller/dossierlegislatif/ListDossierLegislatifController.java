package fr.gouv.lf.www.list.controller.dossierlegislatif;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;

public interface ListDossierLegislatifController {

  @GetMapping("/liste/dossierslegislatifs/{legislatureId}")
  String getListResults(
    String legislatureId,
    @RequestParam("type") String paramType,
    HttpServletRequest request, Model model
  );

}
