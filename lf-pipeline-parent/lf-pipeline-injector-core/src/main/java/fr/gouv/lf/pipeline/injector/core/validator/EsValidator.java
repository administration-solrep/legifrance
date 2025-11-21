package fr.gouv.lf.pipeline.injector.core.validator;

import fr.gouv.lf.commons.es.intf.IIdentifiable;

public interface EsValidator<E extends IIdentifiable> {

  public void validate(E es);

}
