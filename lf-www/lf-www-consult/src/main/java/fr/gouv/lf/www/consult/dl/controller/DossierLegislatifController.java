package fr.gouv.lf.www.consult.dl.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;

public interface DossierLegislatifController {


  @GetMapping("/dossierlegislatif/{id}")
  String displayById(
    String id,
    @RequestParam(name = "detailType", required = false) String paramDetailType,
    @RequestParam(name = "detailId", required = false) String paramDetailId,
    HttpServletRequest request, Model model
  );

}
