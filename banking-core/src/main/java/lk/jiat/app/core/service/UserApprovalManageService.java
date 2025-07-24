package lk.jiat.app.core.service;

import jakarta.ejb.Remote;
import lk.jiat.app.core.model.entity.PendingUser;

@Remote
public interface UserApprovalManageService {
    void approveUser(PendingUser pendingUser);
    void rejectUser(PendingUser pendingUser);
}
