package lk.jiat.app.core.model.entity;

import jakarta.persistence.*;
import lk.jiat.app.core.model.enums.FundTransferStatus;
import lk.jiat.app.core.model.enums.FundTransferType;

import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name="fund_transfer")
@NamedQueries({
        @NamedQuery(name = "FundTransfer.getLatestFundTransfer",
                query = "select f from FundTransfer f where f.sendAccount=:sendAccount and " +
                        "f.receiveAccount=:receiveAccount and " +
                        "f.transferType=:transferType and " +
                        "f.transferAmount=:transferAmount and " +
                        "f.transferDate=:transferDate and " +
                        "f.transferStatus=:transferStatus"),
        @NamedQuery(name = "FundTransfer.getUserViceFundTransfer", query = "select f from FundTransfer f where " +
                "(f.sendAccount=:userAccount and f.receiveAccount<>:userAccount) or " +
                "(f.receiveAccount=:userAccount and f.sendAccount<>:userAccount) " +
                "order by f.transferDate desc")
})
public class FundTransfer implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Account sendAccount;

    @ManyToOne
    private Account receiveAccount;

    @Enumerated(EnumType.STRING)
    private FundTransferType transferType;
    private Date transferDate;
    private Double transferAmount;

    @Enumerated(EnumType.STRING)
    private FundTransferStatus transferStatus = FundTransferStatus.PENDING;

    public FundTransfer(){

    }

    public FundTransfer(Account sendAccount, Account receiveAccount, FundTransferType transferType, Date transferDate, Double transferAmount) {
        this.sendAccount = sendAccount;
        this.receiveAccount = receiveAccount;
        this.transferType = transferType;
        this.transferDate = transferDate;
        this.transferAmount = transferAmount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Account getSendAccount() {
        return sendAccount;
    }

    public void setSendAccount(Account sendAccount) {
        this.sendAccount = sendAccount;
    }

    public Account getReceiveAccount() {
        return receiveAccount;
    }

    public void setReceiveAccount(Account receiveAccount) {
        this.receiveAccount = receiveAccount;
    }

    public FundTransferType getTransferType() {
        return transferType;
    }

    public void setTransferType(FundTransferType transferType) {
        this.transferType = transferType;
    }

    public Date getTransferDate() {
        return transferDate;
    }

    public void setTransferDate(Date transferDate) {
        this.transferDate = transferDate;
    }

    public Double getTransferAmount() {
        return transferAmount;
    }

    public void setTransferAmount(Double transferAmount) {
        this.transferAmount = transferAmount;
    }

    public FundTransferStatus getTransferStatus() {
        return transferStatus;
    }

    public void setTransferStatus(FundTransferStatus transferStatus) {
        this.transferStatus = transferStatus;
    }
}
