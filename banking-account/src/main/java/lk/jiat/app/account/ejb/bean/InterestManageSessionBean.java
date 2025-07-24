package lk.jiat.app.account.ejb.bean;

import jakarta.annotation.Resource;
import jakarta.ejb.*;
import jakarta.transaction.SystemException;
import jakarta.transaction.UserTransaction;
import lk.jiat.app.core.annotation.DailyInterestCalculationIntercept;
import lk.jiat.app.core.model.entity.Account;
import lk.jiat.app.core.service.AccountManageSession;
import lk.jiat.app.core.service.InterestManageSession;
import lk.jiat.app.core.util.EnvironmentVariableManager;

import java.text.DecimalFormat;
import java.util.List;

@TransactionManagement(TransactionManagementType.BEAN)
@Stateless
public class InterestManageSessionBean implements InterestManageSession {
    @EJB
    private AccountManageSession accountManageSession;

    @Resource
    private UserTransaction userTransaction;

    @DailyInterestCalculationIntercept
    @Schedule(hour = "0", minute = "0", second = "0", persistent = false)
    public void calculateDailyInterest(){
        try{
            userTransaction.begin();

            // get valid saving accounts
            List<Account> validSavingAccounts = accountManageSession.getValidSavingAccounts();

            // get the interest rate
            double interestRate = Double.parseDouble(EnvironmentVariableManager.getProperty("account.interestRate"));

            // check if the valid saving accounts available or not
            if(validSavingAccounts != null){
                // valid saving accounts available
                for(Account account : validSavingAccounts){
                    // get the current account balance
                    double currentBalance = account.getBalance();
                    // calculate the next increment
                    double newBalance = Double.parseDouble(new DecimalFormat("#.##").format(currentBalance + (currentBalance * (interestRate / 365 * 100))));

                    // update the account
                    account.setBalance(newBalance);
                    accountManageSession.updateAccount(account);
                }
            }

            userTransaction.commit();
            System.out.println("Daily interest calculation scheduled task completed");

        }catch(Exception e){
            try{
                userTransaction.rollback();
            }catch(SystemException se){
                throw new RuntimeException(se);
            }
        }
    }
}
