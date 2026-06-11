package br.com.smartenvios.notification.application.port;

public interface EmailService { void send(String trackingCode, String subject, String message); }
