package br.com.smartenvios.tracking.config;

import br.com.smartenvios.tracking.infrastructure.scheduler.TrackingQuartzJob;
import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzConfig {
    @Bean
    public JobDetail trackingJobDetail() {
        return JobBuilder.newJob(TrackingQuartzJob.class)
                .withIdentity("trackingQuartzJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger trackingJobTrigger(JobDetail trackingJobDetail, TrackingJobProperties properties) {
        return TriggerBuilder.newTrigger()
                .forJob(trackingJobDetail)
                .withIdentity("trackingQuartzTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule(properties.getCron()))
                .build();
    }
}
