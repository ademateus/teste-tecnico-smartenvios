package br.com.smartenvios.notification.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "notification")
public class NotificationProperties {
    private String defaultPhone = "+5516999999999";
    private String defaultEmail = "cliente@exemplo.com";
    private String dashboardUrl = "http://localhost:8082/api/v1/dashboard/tracking/update";

    public String getDefaultPhone() { return defaultPhone; }
    public void setDefaultPhone(String defaultPhone) { this.defaultPhone = defaultPhone; }
    public String getDefaultEmail() { return defaultEmail; }
    public void setDefaultEmail(String defaultEmail) { this.defaultEmail = defaultEmail; }
    public String getDashboardUrl() { return dashboardUrl; }
    public void setDashboardUrl(String dashboardUrl) { this.dashboardUrl = dashboardUrl; }
}
