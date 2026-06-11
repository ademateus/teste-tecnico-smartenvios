package br.com.smartenvios.notification.application.port;

public interface SmsService { void send(String trackingCode, String message); }
