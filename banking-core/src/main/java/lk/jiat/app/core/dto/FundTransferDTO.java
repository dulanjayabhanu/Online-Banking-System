package lk.jiat.app.core.dto;

import java.io.Serializable;

public class FundTransferDTO implements Serializable {
    private String sendAccountNumber;
    private String receiveAccountNumber;
    private String transferAmount;
    private String transferType;
    private String transferStatus;
    private String transferDate;

    public FundTransferDTO(){

    }

    public FundTransferDTO(String sendAccountNumber, String receiveAccountNumber, String transferAmount, String transferType, String transferStatus, String transferDate) {
        this.sendAccountNumber = sendAccountNumber;
        this.receiveAccountNumber = receiveAccountNumber;
        this.transferAmount = transferAmount;
        this.transferType = transferType;
        this.transferStatus = transferStatus;
        this.transferDate = transferDate;
    }

    public String getSendAccountNumber() {
        return sendAccountNumber;
    }

    public void setSendAccountNumber(String sendAccountNumber) {
        this.sendAccountNumber = sendAccountNumber;
    }

    public String getReceiveAccountNumber() {
        return receiveAccountNumber;
    }

    public void setReceiveAccountNumber(String receiveAccountNumber) {
        this.receiveAccountNumber = receiveAccountNumber;
    }

    public String getTransferAmount() {
        return transferAmount;
    }

    public void setTransferAmount(String transferAmount) {
        this.transferAmount = transferAmount;
    }

    public String getTransferType() {
        return transferType;
    }

    public void setTransferType(String transferType) {
        this.transferType = transferType;
    }

    public String getTransferStatus() {
        return transferStatus;
    }

    public void setTransferStatus(String transferStatus) {
        this.transferStatus = transferStatus;
    }

    public String getTransferDate() {
        return transferDate;
    }

    public void setTransferDate(String transferDate) {
        this.transferDate = transferDate;
    }
}
