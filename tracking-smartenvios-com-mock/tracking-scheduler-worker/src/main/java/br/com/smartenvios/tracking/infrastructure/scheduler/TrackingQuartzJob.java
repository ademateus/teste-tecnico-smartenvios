package br.com.smartenvios.tracking.infrastructure.scheduler;

import br.com.smartenvios.tracking.application.usecase.ProcessTrackingUseCase;
import br.com.smartenvios.tracking.config.TrackingJobProperties;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.stereotype.Component;

@Component
public class TrackingQuartzJob implements Job {
    private final ProcessTrackingUseCase useCase;
    private final TrackingJobProperties properties;

    public TrackingQuartzJob(ProcessTrackingUseCase useCase, TrackingJobProperties properties) {
        this.useCase = useCase;
        this.properties = properties;
    }

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        for (String trackingCode : properties.getTrackingCodes()) {
            try {
                useCase.execute(trackingCode);
            } catch (Exception ex) {
                throw new JobExecutionException("Erro ao processar trackingCode " + trackingCode, ex, false);
            }
        }
    }
}
