package lk.jiat.app.core.service;

import jakarta.ejb.Remote;
import lk.jiat.app.core.model.entity.PendingUser;

import java.util.List;

@Remote
public interface PendingUserSession {
    PendingUser validatePendingUser(String firstName, String lastName, String nic, String addressLine1, String addressLine2, String cityId, String contact, String initialDeposit, String email, String password);
    void registerPendingUser(PendingUser pendingUser);
    List<PendingUser> getNotApprovedPendingUsers();
    PendingUser findPendingUserByNic(String nic);
    void updatePendingUser(PendingUser pendingUser);
}
