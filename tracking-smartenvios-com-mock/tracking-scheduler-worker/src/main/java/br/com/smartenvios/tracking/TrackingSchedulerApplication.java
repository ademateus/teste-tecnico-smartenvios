package br.com.smartenvios.tracking;

import br.com.smartenvios.tracking.config.CarriersApiProperties;
import br.com.smartenvios.tracking.config.TrackingJobProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({CarriersApiProperties.class, TrackingJobProperties.class})
public class TrackingSchedulerApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrackingSchedulerApplication.class, args);
    }
}
