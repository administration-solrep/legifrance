package fr.gouv.lf.engine.endpoint;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import com.google.common.base.Stopwatch;

import fr.gouv.lf.engine.Application;
import fr.gouv.lf.engine.service.MiscService;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class MiscServiceIT {

  @Autowired
  private MiscService miscService;

  @Test
  public void should_get_dates_without_jo_fast() {
    timedExecution(100, Duration.ofMillis(10000), miscService::getDatesWithoutJo);
  }

  @Test
  public void should_get_years_without_tables_fast() {
    timedExecution(100, Duration.ofMillis(20000), miscService::getYearsWithoutTable);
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
