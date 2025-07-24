package lk.jiat.app.core.service;

import jakarta.ejb.Remote;
import lk.jiat.app.core.model.entity.User;
import lk.jiat.app.core.model.enums.UserType;

@Remote
public interface UserSession {
    User getUserById(Long id);
    User getUserByNic(String nic);
    void addUser(User user);
    void updateUser(User user);
    void deleteUser(User user);
    UserType getUserTypeByNic(String nic);
    boolean validateUser(String nic);
}
