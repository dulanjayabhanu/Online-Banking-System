package lk.jiat.app.core.service;

import jakarta.ejb.Remote;
import lk.jiat.app.core.model.entity.Account;
import lk.jiat.app.core.model.entity.FundTransfer;
import lk.jiat.app.core.model.entity.User;

import java.util.List;

@Remote
public interface AccountManageSession {
    void addNewAccount(Account account);
    void assignAccountForUser(User user);
    List<Account> getValidSavingAccounts();
    void updateAccount(Account account);
    List<String> getAccountNumbersByUser(String nic);
    Account findAccountByAccountNumberProxy(String accountNumber);
    Account findAccountByAccountNumber(String accountNumber);
    void creditToAccount(FundTransfer fundTransfer);
    void debitFromAccount(FundTransfer fundTransfer);
    void creditToAccountProxy(FundTransfer fundTransfer);
    void debitFromAccountProxy(FundTransfer fundTransfer);
    List<Account> getUserViceAccounts(String nic);
}
