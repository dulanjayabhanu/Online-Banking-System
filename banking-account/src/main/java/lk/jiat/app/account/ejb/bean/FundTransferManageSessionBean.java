package lk.jiat.app.account.ejb.bean;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import lk.jiat.app.core.dto.FundTransferDTO;
import lk.jiat.app.core.model.entity.Account;
import lk.jiat.app.core.model.entity.FundTransfer;
import lk.jiat.app.core.model.entity.User;
import lk.jiat.app.core.model.enums.FundTransferType;
import lk.jiat.app.core.model.enums.UserStatus;
import lk.jiat.app.core.model.enums.UserType;
import lk.jiat.app.core.service.AccountManageSession;
import lk.jiat.app.core.service.FundTransferManageSession;
import lk.jiat.app.core.service.UserSession;
import lk.jiat.app.core.util.EnvironmentVariableManager;
import lk.jiat.app.core.util.RandomUtilityGenerator;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RolesAllowed({"SUPER_ADMIN", "ADMIN", "USER"})
@Stateless
public class FundTransferManageSessionBean implements FundTransferManageSession {
    @PersistenceContext(unitName = "BankingSystemPU")
    private EntityManager entityManager;

    @EJB
    private AccountManageSession accountManageSession;

    @EJB
    private UserSession userSession;

    @Override
    public FundTransfer validateAndGetFundTransfer(String userNic, String sendAccountNumber, String receiveAccountNumber, String transactionType, String scheduleDateTime, String transferAmount){
        FundTransfer fundTransfer = null;

        if(!userNic.isBlank() &&
                !sendAccountNumber.isBlank() &&
                !receiveAccountNumber.isBlank() &&
                !transactionType.isBlank() &&
                !transferAmount.isBlank()
        ){
            Date scheduleDate = null;
            FundTransferType transferType = null;

            if(transactionType.equals(FundTransferType.SCHEDULE.name())){
                // transaction type is Schedule transaction and check if the schedule date time available
                if(!scheduleDateTime.isBlank()){
                    // scheduleDatetime available and validate the schedule date and time
                    transferType = FundTransferType.SCHEDULE;

                    try{
                        // get the max schedule day count
                        int maxScheduleDays = Integer.parseInt(EnvironmentVariableManager.getProperty("account.transaction.maxScheduleDays"));

                        // calculate the time difference in milliseconds
                        long timeDifferenceInMillis = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm").parse(scheduleDateTime).getTime() - new Date().getTime();

                        // calculate the date gap between the schedule date time and current time
                        DateTimeFormatter scheduleDateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
                        LocalDate scheduleLocalDate = LocalDate.parse(scheduleDateTime, scheduleDateTimeFormatter);
                        long dayCount = ChronoUnit.DAYS.between(LocalDate.now(), scheduleLocalDate);

                        // check if the schedule date is after the current time and schedule delay is below the maxSchedule day count
                        if(timeDifferenceInMillis > 0 && dayCount <= maxScheduleDays){
                            // schedule date is valid
                            scheduleDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm").parse(scheduleDateTime);
                        }

                    }catch(DateTimeParseException | ParseException e){
                        throw new RuntimeException(e);
                    }
                }

            }else if(transactionType.equals(FundTransferType.IMMEDIATE.name())){
                // transaction type is immediate transaction
                transferType = FundTransferType.IMMEDIATE;
                scheduleDate = new Date();
            }

            // check if the schedule date and transfer type is valid or not
            if(scheduleDate != null && transferType != null){
                // schedule date is valid and get user account
                if(userSession.getUserByNic(userNic) != null){
                    // User account found
                    User user = userSession.getUserByNic(userNic);

                    // check if the users current status is valid or not
                    if(user.getUserType().equals(UserType.USER) && user.getStatus().equals(UserStatus.ACTIVE)){
                        // valid user and check if the provided account number belongs  to this user
                        Account sendAccount = null;
                        for(Account account : user.getAccounts()){
                            if(String.valueOf(account.getAccountNumber()).equals(sendAccountNumber)){
                                sendAccount = account;
                                break;
                            }
                        }

                        if(sendAccount != null){
                            // send account belongs to the user and get the ReceiveAccount
                            Account receiveAccount = accountManageSession.findAccountByAccountNumberProxy(receiveAccountNumber);

                            // get the min and max transfer amount and min remaining amount
                            double minTransferAmount = Double.parseDouble(EnvironmentVariableManager.getProperty("account.transaction.minTransferAmount"));
                            double maxTransferAmount = Double.parseDouble(EnvironmentVariableManager.getProperty("account.transaction.maxTransferAmount"));
                            double minRemainingAmount = Double.parseDouble(EnvironmentVariableManager.getProperty("account.minRemainingAmount"));
                            double targetAmount = Double.parseDouble(transferAmount);

                            // check if transfer amount is valid amount and the users current balance enough to make this transaction
                            if(targetAmount >= minTransferAmount &&
                                    targetAmount <= maxTransferAmount &&
                                    (sendAccount.getBalance() - targetAmount) >= minRemainingAmount){
                                // transfer amount is valid and construct the FundTransfer object
                                fundTransfer = new FundTransfer(
                                        sendAccount,
                                        receiveAccount,
                                        transferType,
                                        scheduleDate,
                                        targetAmount
                                );
                            }
                        }
                    }
                }
            }
        }

        return fundTransfer;
    }

    @Override
    public List<FundTransferDTO> getUserViceFundTransfers(String nic){
        List<FundTransferDTO> fundTransferDTOs = new ArrayList<>();

        User user = userSession.getUserByNic(nic);

        // check if the user available or not
        if(user != null){
            // user available and get all the account numbers for user
            List<Account> accounts = accountManageSession.getUserViceAccounts(nic);

            // check if the accounts are available or not
            if (!accounts.isEmpty()){
                // accounts are available
                List<FundTransfer> allFundTransfers = new ArrayList<>();

                for(Account account : accounts){
                    try{
                        // get all the FundTransfer object the user send or received
                        List<FundTransfer> iterateFundTransfers = entityManager
                                .createNamedQuery("FundTransfer.getUserViceFundTransfer", FundTransfer.class)
                                .setParameter("userAccount", account)
                                .getResultList();

                        // add this FundTransfer bulk to all FundTransfers
                        allFundTransfers.addAll(iterateFundTransfers);

                    }catch(NoResultException ne){
                        continue;
                    }
                }

                // check if the FundTransfers available or not
                if(!allFundTransfers.isEmpty()){
                    // FundTransfers are available
                    for(FundTransfer fundTransfer : allFundTransfers){
                        // construct the masked send account number
                        String maskedSendAccountNumber = RandomUtilityGenerator.maskAccountNumber(String.valueOf(fundTransfer.getSendAccount().getAccountNumber()), 4, 'x');
                        // construct the masked received account number
                        String maskedReceiveAccountNumber = RandomUtilityGenerator.maskAccountNumber(String.valueOf(fundTransfer.getReceiveAccount().getAccountNumber()), 4, 'x');
                        // construct the transfer amount
                        String formattedTransferAmount = new DecimalFormat("###,###.##").format(fundTransfer.getTransferAmount());
                        // construct the transfer date
                        String transferDate = new SimpleDateFormat("yyyy-MM-dd hh:mm a").format(fundTransfer.getTransferDate());

                        // construct the FundTransferDTO object
                        FundTransferDTO fundTransferDTO = new FundTransferDTO(
                                maskedSendAccountNumber,
                                maskedReceiveAccountNumber,
                                formattedTransferAmount,
                                fundTransfer.getTransferType().name(),
                                fundTransfer.getTransferStatus().name(),
                                transferDate);

                        fundTransferDTOs.add(fundTransferDTO);
                    }
                }
            }
        }

        return fundTransferDTOs;
    }
}
