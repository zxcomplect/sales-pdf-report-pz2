package com.example.sales.port;

import java.util.List;

public interface ReportSender {
    void sendPdfReport(String subject, String text, byte[] pdfBytes, String filename, List<String> recipients);
}
