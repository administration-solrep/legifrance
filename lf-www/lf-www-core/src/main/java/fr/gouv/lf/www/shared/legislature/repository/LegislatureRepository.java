package fr.gouv.lf.www.shared.legislature.repository;

import fr.gouv.lf.engine.api.model.response.list.LegislaturesListResponse;

public interface LegislatureRepository {

  LegislaturesListResponse listLegislatures();

}
