package fr.gouv.lf.pipeline.nifi.injectore.core.cache;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class CacheManager {

  private HashMap<Object, Object> cacheHashMap = new HashMap<>();

  private Object lock = new Object();

  private ScheduledExecutorService scheduledBatch = Executors.newScheduledThreadPool(1);

  private CacheManager() {
      init();
  }

  private void init() {
      Runnable command = new Runnable() {
        public void run() {
            Set<Object> keySet = cacheHashMap.keySet();
            Iterator<Object> keys = keySet.iterator();

            while (keys.hasNext()) {
              Object key = keys.next();
              Cacheable value = (Cacheable) cacheHashMap.get(key);
              if (value.isExpired()) {
                  cacheHashMap.remove(key);
              }
            }
        }
      };

      // Lancement du thead sans delai initial (0), lancé toutes les 1 minutes
      scheduledBatch.scheduleAtFixedRate(command, 0, 1, TimeUnit.MINUTES);
  }

  private static class CacheManagerHolder {
      private final static CacheManager instance = new CacheManager();
  }

  public static CacheManager getInstance() {
      return CacheManagerHolder.instance;
  }

  public void putCache(Cacheable object) {
      cacheHashMap.put(object.getIdentifier(), object);
  }

  public Cacheable getCache(Object identifier) {
      Cacheable object = null;
      synchronized (lock) {
        object = (Cacheable) cacheHashMap.get(identifier);
      }

      if (object == null)
        return null;
      if (object.isExpired()) {
        cacheHashMap.remove(identifier);
        return null;
      } else {
        object.refreshDateofExpiration();
        return object;
      }
  }

}
