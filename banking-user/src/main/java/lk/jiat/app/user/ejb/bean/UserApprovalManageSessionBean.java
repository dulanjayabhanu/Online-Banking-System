package lk.jiat.app.user.ejb.bean;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionManagement;
import jakarta.ejb.TransactionManagementType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.SystemException;
import jakarta.transaction.UserTransaction;
import lk.jiat.app.core.model.entity.Account;
import lk.jiat.app.core.model.entity.PendingUser;
import lk.jiat.app.core.model.entity.User;
import lk.jiat.app.core.model.enums.PendingUserStatus;
import lk.jiat.app.core.service.PendingUserSession;
import lk.jiat.app.core.service.UserApprovalManageService;
import lk.jiat.app.core.util.EnvironmentVariableManager;
import lk.jiat.app.core.util.RandomUtilityGenerator;

import java.util.Date;

@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class UserApprovalManageSessionBean implements UserApprovalManageService {
    @PersistenceContext
    private EntityManager entityManager;

    @Inject
    private UserTransaction userTransaction;

    @EJB
    private PendingUserSession pendingUserSession;

    @RolesAllowed({"SUPER_ADMIN", "ADMIN"})
    @Override
    public void approveUser(PendingUser pendingUser){
        try{
            userTransaction.begin();

            // construct the User object
            User user = new User(
                    pendingUser.getFirstName(),
                    pendingUser.getLastName(),
                    pendingUser.getNic(),
                    pendingUser.getAddressLine1(),
                    pendingUser.getAddressLine2(),
                    pendingUser.getCity(),
                    pendingUser.getContact(),
                    pendingUser.getInitialDeposit(),
                    pendingUser.getEmail(),
                    pendingUser.getPassword(),
                    new Date());
            entityManager.persist(user);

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
            entityManager.persist(account);

            // assign the new account to user object
            user.getAccounts().add(account);
            entityManager.merge(user);

            // update the PendingUser status
            pendingUser.setPendingUserStatus(PendingUserStatus.APPROVED);
            entityManager.merge(pendingUser);

            userTransaction.commit();

        }catch(Exception e){
            try{
                userTransaction.rollback();
            }catch(SystemException ex){
                throw new RuntimeException(ex);
            }
        }
    }

    @RolesAllowed({"SUPER_ADMIN", "ADMIN"})
    @Override
    public void rejectUser(PendingUser pendingUser){
        // update the PendingUser status to "REJECTED"
        pendingUser.setPendingUserStatus(PendingUserStatus.REJECTED);

        try{
            userTransaction.begin();
            pendingUserSession.updatePendingUser(pendingUser);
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
