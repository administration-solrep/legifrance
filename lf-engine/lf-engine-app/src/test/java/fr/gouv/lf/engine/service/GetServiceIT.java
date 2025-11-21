package fr.gouv.lf.engine.service;

import static org.junit.Assert.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.Map;

import fr.gouv.lf.search.enums.JoPublishedEnum;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import com.google.common.base.Stopwatch;

import fr.gouv.lf.engine.Application;
import fr.gouv.lf.engine.api.model.request.consult.LastNElementRequest;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@Ignore("Mise en ignore en attente de données côté ES suite à la montée de version.")
public class GetServiceIT {

  @Autowired
  private GetService getService;

  @Before
  public void init() {
    // Vide le cache
    getService.cachedlatestJO = "";
    getService.cachedlatestJOList = "";
    getService.cachedLastJorfCont = null;
  }

  @Test
  public void should_cache_latest_published_JO() {
    Map<JoPublishedEnum, Boolean> firstResults = getService.newJOsHaveBeenPublished();
    assertTrue(firstResults.get(JoPublishedEnum.HAS_NEW_JO));
    Map<JoPublishedEnum, Boolean> secondResults = getService.newJOsHaveBeenPublished();
    assertFalse(secondResults.get(JoPublishedEnum.HAS_NEW_JO));
  }

  @Test
  public void should_check_latest_JO_quickly() {
    timedExecution(100, Duration.ofMillis(10000), getService::newJOsHaveBeenPublished);
  }


  @Test
  public void should_get_last_jorf_cont_quickly() {
    timedExecution(100, Duration.ofMillis(10000), getService::getLastJorfCont);
  }

  @Test
  public void should_get_last_n_jorf_cont_quickly() {
    timedExecution(100, Duration.ofMillis(10000), () -> {
      getService.getLastNJorfCont(new LastNElementRequest(1));
    });
    timedExecution(100, Duration.ofMillis(10000), () -> {
      getService.getLastNJorfCont(new LastNElementRequest(1));
    });
  }

  private void timedExecution(int executions, Duration maxAllowed, Runnable runnable) {
    Stopwatch watch = Stopwatch.createStarted();
    for (int i = 0; i < executions; ++i) {
      runnable.run();
    }
    int comparison = watch.stop().elapsed().compareTo(maxAllowed);
    assertTrue(comparison < 0, String.format("Max allowed duration for %s executions was: %s, but took %s", executions, maxAllowed, watch.elapsed()));
  }
}
