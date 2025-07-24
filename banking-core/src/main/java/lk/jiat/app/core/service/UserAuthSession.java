package lk.jiat.app.core.service;

import jakarta.ejb.Remote;

@Remote
public interface UserAuthSession {
    boolean validateUser(String nic, String password);
}
