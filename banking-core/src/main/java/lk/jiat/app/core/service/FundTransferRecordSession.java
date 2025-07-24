package lk.jiat.app.core.service;

import jakarta.ejb.Remote;
import lk.jiat.app.core.model.entity.FundTransfer;

@Remote
public interface FundTransferRecordSession {
    void finalizeFundTransferRecord(FundTransfer fundTransfer, boolean isSecurityApplicable);
    void addFundTransferRecord(FundTransfer fundTransfer);
    void updateFundTransferRecord(FundTransfer fundTransfer);
    FundTransfer getLatestFundTransfer(FundTransfer fundTransfer);
    void validateAndUpdateFundTransferRecord(FundTransfer fundTransfer);
}
