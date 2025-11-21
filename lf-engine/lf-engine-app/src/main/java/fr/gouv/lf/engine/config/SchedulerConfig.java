package fr.gouv.lf.engine.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;

/**
 * Classe de configuration des taches schedulees.
 *
 * @author Sopra Steria.
 *
 * Le pool de threads dedie et leur prefixe est variabilise dans
 * le fichier de configuration application-*.properties.
 */
@Configuration
public class SchedulerConfig implements SchedulingConfigurer {
    @Value("${scheduled.tasks.pool.size:5}")
    private String poolSize;
    @Value("${scheduled.tasks.pool.label:scheduled-thread-}")
    private String scheduledThreadLabel;

    @Override
    public void configureTasks(ScheduledTaskRegistrar scheduledTaskRegistrar) {
        ThreadPoolTaskScheduler threadPoolTaskScheduler = new ThreadPoolTaskScheduler();
        threadPoolTaskScheduler.setPoolSize(Integer.valueOf(this.poolSize));
        threadPoolTaskScheduler.setThreadNamePrefix(this.scheduledThreadLabel);
        threadPoolTaskScheduler.initialize();
        scheduledTaskRegistrar.setTaskScheduler(threadPoolTaskScheduler);
    }
}
