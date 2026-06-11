package br.com.smartenvios.tracking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "tracking.job")
public class TrackingJobProperties {
    private String cron = "0 */1 * * * ?";
    private List<String> trackingCodes = new ArrayList<>();

    public String getCron() { return cron; }
    public void setCron(String cron) { this.cron = cron; }
    public List<String> getTrackingCodes() { return trackingCodes; }
    public void setTrackingCodes(List<String> trackingCodes) { this.trackingCodes = trackingCodes; }
}
