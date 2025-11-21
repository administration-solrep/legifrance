package fr.gouv.lf.pipeline.nifi.injectore.core.cache;

public interface Cacheable {

  public boolean isExpired();

  public Object getIdentifier();

  public void refreshDateofExpiration();

}
