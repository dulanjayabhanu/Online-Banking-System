package lk.jiat.app.core.service;

import jakarta.ejb.Remote;
import lk.jiat.app.core.dto.FundTransferDTO;
import lk.jiat.app.core.model.entity.FundTransfer;

import java.util.List;

@Remote
public interface FundTransferManageSession {
    FundTransfer validateAndGetFundTransfer(String userNic, String sendAccountNumber, String receiveAccountNumber, String transactionType, String scheduleDateTime, String transferAmount);
    List<FundTransferDTO> getUserViceFundTransfers(String nic);
}
