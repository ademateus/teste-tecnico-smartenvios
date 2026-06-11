package br.com.smartenvios.notification.application.port;

import br.com.smartenvios.notification.domain.NotificationLog;

public interface NotificationLogRepository { void save(NotificationLog log); }
