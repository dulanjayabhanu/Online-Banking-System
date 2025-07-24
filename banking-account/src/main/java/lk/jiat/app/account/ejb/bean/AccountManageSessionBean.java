package lk.jiat.app.account.ejb.bean;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import lk.jiat.app.core.model.entity.Account;
import lk.jiat.app.core.model.entity.FundTransfer;
import lk.jiat.app.core.model.entity.User;
import lk.jiat.app.core.service.AccountManageSession;
import lk.jiat.app.core.service.UserSession;
import lk.jiat.app.core.util.EnvironmentVariableManager;
import lk.jiat.app.core.util.RandomUtilityGenerator;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

@Stateless
public class AccountManageSessionBean implements AccountManageSession {
    @PersistenceContext(unitName = "BankingSystemPU")
    private EntityManager entityManager;

    @EJB
    private UserSession userSession;

    @RolesAllowed({"SUPER_ADMIN", "ADMIN"})
    @Override
    public void addNewAccount(Account account){
        entityManager.persist(account);
    }

    @RolesAllowed({"SUPER_ADMIN", "ADMIN"})
    @Override
    public void assignAccountForUser(User user){
        // generate new account number
        Long accountNumber = RandomUtilityGenerator.generateAccountNumber();
        // get the interest rate
        Double interestRate = Double.parseDouble(EnvironmentVariableManager.getProperty("account.interestRate"));

        // construct the Account object
        Account account = new Account(
                user,
                accountNumber,
                user.getInitialDeposit(),
                interestRate);

        addNewAccount(account);
    }

    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    @Override
    public List<Account> getValidSavingAccounts(){
        // get all the active saving accounts
        try{
            return entityManager
                    .createNamedQuery("Account.getValidSavingAccounts", Account.class)
                    .getResultList();

        }catch(NoResultException e){
            return null;
        }
    }

    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    @Override
    public void updateAccount(Account account){
        entityManager.merge(account);
    }

    @RolesAllowed({"SUPER_ADMIN", "ADMIN", "USER"})
    @Override
    public List<String> getAccountNumbersByUser(String nic){

        List<String> userAccounts = new ArrayList<>();

        if(userSession.validateUser(nic)){
            // get the user object
            User user = userSession.getUserByNic(nic);

            for(Account account : user.getAccounts()){
                userAccounts.add(String.valueOf(account.getAccountNumber()));
            }
        }

        return userAccounts;
    }

    @RolesAllowed({"SUPER_ADMIN", "ADMIN", "USER"})
    @Override
    public List<Account> getUserViceAccounts(String nic){
        List<Account> accounts = new ArrayList<>();

        // get all the account numbers belongs to the user
        List<String> accountNumbers = getAccountNumbersByUser(nic);

        // check if the account number found or not
        if(!accountNumbers.isEmpty()){
            // account numbers found
            for(String accountNumber : accountNumbers){
                Account account = findAccountByAccountNumber(accountNumber);

                // check if the account available or not
                if(account != null){
                    // account available
                    accounts.add(account);
                }
            }
        }

        return accounts;
    }

    @RolesAllowed({"SUPER_ADMIN", "ADMIN", "USER"})
    @Override
    public Account findAccountByAccountNumberProxy(String accountNumber){
        return findAccountByAccountNumber(accountNumber);
    }

    @Override
    public Account findAccountByAccountNumber(String accountNumber){
        try{
            return entityManager
                    .createNamedQuery("Account.getAccountByAccountNumber", Account.class)
                    .setParameter("accountNumber", Long.parseLong(accountNumber))
                    .getSingleResult();
        }catch(NoResultException ne){
            return null;
        }
    }

    @RolesAllowed({"SUPER_ADMIN", "ADMIN", "USER"})
    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    @Override
    public void creditToAccountProxy(FundTransfer fundTransfer){
        creditToAccount(fundTransfer);
    }

    @PermitAll
    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    @Override
    public void creditToAccount(FundTransfer fundTransfer) {
        // get the receiving account
        Account receiveAccount = fundTransfer.getReceiveAccount();
        double newAccountBalance = Double.parseDouble(new DecimalFormat("#.##").format(receiveAccount.getBalance() + fundTransfer.getTransferAmount()));

        // update the new account balance
        receiveAccount.setBalance(newAccountBalance);
        updateAccount(receiveAccount);
    }

    @RolesAllowed({"SUPER_ADMIN", "ADMIN", "USER"})
    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    @Override
    public void debitFromAccountProxy(FundTransfer fundTransfer){
        debitFromAccount(fundTransfer);
    }

    @PermitAll
    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    @Override
    public void debitFromAccount(FundTransfer fundTransfer){
        // get the sending account
        Account sendAccount = fundTransfer.getSendAccount();
        double newAccountBalance = Double.parseDouble(new DecimalFormat("#.##").format(sendAccount.getBalance() - fundTransfer.getTransferAmount()));

        // update the new account balance
        sendAccount.setBalance(newAccountBalance);
        updateAccount(sendAccount);
    }
}
