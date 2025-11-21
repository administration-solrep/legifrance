package fr.gouv.lf.pipeline.nifi.injectore.core.cache;

import java.util.Calendar;
import java.util.Date;

public class CachedObject implements Cacheable {

  private Date dateofExpiration = null;

  private Object identifier = null;

  private Object object = null;

  private int minutesToLive = 0;

  public CachedObject(Object obj, Object id, int minutesToLive) {
      this.object = obj;
      this.identifier = id;
      this.minutesToLive = minutesToLive;

      refreshDateofExpiration();
  }

  public boolean isExpired() {
      if (dateofExpiration != null) {
        if (dateofExpiration.before(new Date())) {
            return true;
        } else {
            return false;
        }
      } else {
        return false;
      }
  }

  @Override
  public void refreshDateofExpiration() {
      if (minutesToLive != 0) {
        dateofExpiration = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(dateofExpiration);
        cal.add(Calendar.MINUTE, minutesToLive);
        dateofExpiration = cal.getTime();
      }
  }

  public Object getIdentifier() {
      return identifier;
  }

  public Object getObject() {
      return object;
  }

}
