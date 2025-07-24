package lk.jiat.app.core.model.entity;

import jakarta.persistence.*;
import lk.jiat.app.core.model.enums.AccountStatus;
import lk.jiat.app.core.model.enums.AccountType;

import java.io.Serializable;

@Entity
@Table(name="account")
@Cacheable(value = false)
@NamedQueries({
        @NamedQuery(name = "Account.getValidSavingAccounts", query = "select a from Account a where a.accountStatus='ACTIVE' and a.accountType='SAVING'"),
        @NamedQuery(name = "Account.getAccountByAccountNumber", query="select a from Account a where a.accountNumber=:accountNumber")
})
public class Account implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(unique = true)
    private Long accountNumber;
    private Double balance;
    private Double interestRate;

    @Enumerated(EnumType.STRING)
    private AccountStatus accountStatus = AccountStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    private AccountType accountType = AccountType.SAVING;

    public Account(){

    }

    public Account(User user, Long accountNumber, Double balance, Double interestRate) {
        this.user = user;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.interestRate = interestRate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(Long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public Double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(Double interestRate) {
        this.interestRate = interestRate;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(AccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }
}
