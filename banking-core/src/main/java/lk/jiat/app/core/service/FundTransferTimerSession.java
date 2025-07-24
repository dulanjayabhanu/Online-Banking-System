package lk.jiat.app.core.service;

import jakarta.ejb.Remote;
import lk.jiat.app.core.model.entity.FundTransfer;

@Remote
public interface FundTransferTimerSession {
    void doTask(String userNic, FundTransfer fundTransfer);
    void cancelFundTransferScheduleTimer();
}
