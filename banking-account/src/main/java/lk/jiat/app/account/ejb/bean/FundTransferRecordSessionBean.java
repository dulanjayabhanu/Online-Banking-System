package lk.jiat.app.account.ejb.bean;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.*;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.SystemException;
import jakarta.transaction.UserTransaction;
import lk.jiat.app.core.annotation.FundTransferIntercept;
import lk.jiat.app.core.model.entity.Account;
import lk.jiat.app.core.model.entity.FundTransfer;
import lk.jiat.app.core.model.enums.FundTransferStatus;
import lk.jiat.app.core.service.AccountManageSession;
import lk.jiat.app.core.service.FundTransferRecordSession;
import lk.jiat.app.core.util.EnvironmentVariableManager;

@TransactionManagement(TransactionManagementType.BEAN)
@Stateless
public class FundTransferRecordSessionBean implements FundTransferRecordSession {
    @PersistenceContext(unitName = "BankingSystemPU")
    private EntityManager entityManager;

    @Inject
    private UserTransaction userTransaction;

    @EJB
    private AccountManageSession accountManageSession;

    @FundTransferIntercept
    @RolesAllowed({"SUPER_ADMIN", "ADMIN", "USER"})
    @Override
    public void finalizeFundTransferRecord(FundTransfer fundTransfer, boolean isSecurityApplicable){
        try{
            userTransaction.begin();

            if(isSecurityApplicable){
                // transaction process executing due to the immediate transfer mode

                // update the fund transfer status
                fundTransfer.setTransferStatus(FundTransferStatus.SUCCESS);

                // add new FundTransfer object
                addFundTransferRecord(fundTransfer);
                // debit from sending account
                accountManageSession.debitFromAccountProxy(fundTransfer);
                // credit to receiving account
                accountManageSession.creditToAccountProxy(fundTransfer);

            }else{
                // transaction process executing due to the schedule transfer mode

                // add new FundTransfer object
                addFundTransferRecord(fundTransfer);
            }

            userTransaction.commit();

        }catch(Exception e){
            try{
                userTransaction.rollback();

            }catch(SystemException se){
                throw new RuntimeException(se);
            }
        }
    }

    @RolesAllowed({"SUPER_ADMIN", "ADMIN", "USER"})
    @Override
    public void addFundTransferRecord(FundTransfer fundTransfer){
        entityManager.persist(fundTransfer);
    }

    @PermitAll
    @Override
    public void updateFundTransferRecord(FundTransfer fundTransfer){
        entityManager.merge(fundTransfer);
    }

    @PermitAll
    @Override
    public FundTransfer getLatestFundTransfer(FundTransfer fundTransfer){
        try{
            return entityManager
                    .createNamedQuery("FundTransfer.getLatestFundTransfer", FundTransfer.class)
                    .setParameter("sendAccount", fundTransfer.getSendAccount())
                    .setParameter("receiveAccount", fundTransfer.getReceiveAccount())
                    .setParameter("transferType", fundTransfer.getTransferType())
                    .setParameter("transferAmount", fundTransfer.getTransferAmount())
                    .setParameter("transferDate", fundTransfer.getTransferDate())
                    .setParameter("transferStatus", fundTransfer.getTransferStatus())
                    .getSingleResult();

        }catch(NoResultException ne){
            return null;
        }
    }

    @FundTransferIntercept
    @PermitAll
    @Override
    public void validateAndUpdateFundTransferRecord(FundTransfer fundTransfer){
        try{
            userTransaction.begin();

            FundTransfer latestFundTransfer = getLatestFundTransfer(fundTransfer);

            // get the latest send account object from database
            Account latestSendAccount = accountManageSession.findAccountByAccountNumber(String.valueOf(latestFundTransfer.getSendAccount().getAccountNumber()));

            // get the min and max transfer amount and min remaining amount
            double minRemainingAmount = Double.parseDouble(EnvironmentVariableManager.getProperty("account.minRemainingAmount"));
            double targetAmount = latestFundTransfer.getTransferAmount();

            // check if the send users latest balance is enough to make this transaction
            if((latestSendAccount.getBalance() - targetAmount) >= minRemainingAmount){
                // transfer amount is still valid and update the FundTransfer status
                latestFundTransfer.setTransferStatus(FundTransferStatus.SUCCESS);

                // debit from sending account
                accountManageSession.debitFromAccount(latestFundTransfer);
                // credit to receiving account
                accountManageSession.creditToAccount(latestFundTransfer);

            }else{
                // transfer amount is not enough to complete this transaction
                latestFundTransfer.setTransferStatus(FundTransferStatus.FAILED);
            }

            updateFundTransferRecord(latestFundTransfer);
            userTransaction.commit();

        }catch(Exception e){
            try{
                userTransaction.rollback();

            }catch(SystemException se){
                throw new RuntimeException(se);
            }
        }
    }
}
