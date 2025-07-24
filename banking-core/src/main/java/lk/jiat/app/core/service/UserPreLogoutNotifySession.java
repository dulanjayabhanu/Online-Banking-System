package lk.jiat.app.core.service;

import jakarta.ejb.Remote;

@Remote
public interface UserPreLogoutNotifySession {
    void logUserLogoutAttempt();
}
