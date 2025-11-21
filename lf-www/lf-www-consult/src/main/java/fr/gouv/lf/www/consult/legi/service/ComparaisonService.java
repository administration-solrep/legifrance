package fr.gouv.lf.www.consult.legi.service;

import java.util.List;

import fr.gouv.lf.www.consult.comparaison.DetailVersionArticle;
import fr.gouv.lf.www.consult.comparaison.Paragraphe;

public interface ComparaisonService {
  public List<Paragraphe> compareArticleEtChargeListeVersions(String idArticleGauche,
        String idArticledroite, List<DetailVersionArticle> versions);

  public String getNumeroArticleCompare();

  public String getTitreTexteCompare();
}
