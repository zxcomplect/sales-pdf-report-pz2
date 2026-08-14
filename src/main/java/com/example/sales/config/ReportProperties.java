package com.example.sales.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "app.report")
public class ReportProperties {
    private List<String> recipients = new ArrayList<>();
    private String monthlyCron = "0 0 8 1 * *";
    private String fontPath = "";
    private boolean preloadDemoData = true;

    public List<String> getRecipients() {
        return recipients;
    }

    public void setRecipients(List<String> recipients) {
        this.recipients = recipients;
    }

    public String getMonthlyCron() {
        return monthlyCron;
    }

    public void setMonthlyCron(String monthlyCron) {
        this.monthlyCron = monthlyCron;
    }

    public String getFontPath() {
        return fontPath;
    }

    public void setFontPath(String fontPath) {
        this.fontPath = fontPath;
    }

    public boolean isPreloadDemoData() {
        return preloadDemoData;
    }

    public void setPreloadDemoData(boolean preloadDemoData) {
        this.preloadDemoData = preloadDemoData;
    }
}
