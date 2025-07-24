package lk.jiat.app.account.ejb.bean;

import jakarta.annotation.Resource;
import jakarta.ejb.*;
import lk.jiat.app.account.timer.FundTransferTimer;
import lk.jiat.app.core.model.entity.FundTransfer;
import lk.jiat.app.core.service.FundTransferRecordSession;
import lk.jiat.app.core.service.FundTransferTimerSession;
import lk.jiat.app.core.util.RandomUtilityGenerator;

@Singleton
public class FundTransferTimerSessionBean implements FundTransferTimerSession {
    @Resource
    private TimerService timerService;

    @EJB
    private FundTransferRecordSession fundTransferRecordSession;

    private FundTransfer fundTransfer;

    @Override
    public void doTask(String userNic, FundTransfer fundTransfer){
        // assign the FundTransfer object
        this.fundTransfer = fundTransfer;

        TimerConfig timerConfig = new TimerConfig();

        // create FundTransferTimer object
        String taskId = RandomUtilityGenerator.generateRandomNumber(5);
        FundTransferTimer fundtransferTimer = new FundTransferTimer(taskId, "FundTransferTimerTask", userNic);

        timerConfig.setInfo(fundtransferTimer);
        timerConfig.setPersistent(false);

        timerService.createSingleActionTimer(fundTransfer.getTransferDate(), timerConfig);
    }

    @Timeout
    public void timeoutTask(Timer timer){
        if(fundTransfer != null){
            fundTransferRecordSession.validateAndUpdateFundTransferRecord(fundTransfer);
            System.out.println("Fund Transaction processing task completed");

            cancelFundTransferScheduleTimer();
        }
    }

    @Override
    public void cancelFundTransferScheduleTimer(){
        if(fundTransfer != null){
            // get all the timer assign for this session bean
            for (Timer timer : timerService.getAllTimers()){
                //identify the fun transfer schedule timer
                if(timer.getInfo() instanceof FundTransferTimer && ((FundTransferTimer) timer.getInfo()).getBaseUserNic().equals(fundTransfer.getSendAccount().getUser().getNic())){
                    // fund transfer schedule timer found
                    timer.cancel();
                    fundTransfer = null;
                    System.out.println("Timer for the fund transaction processing is cancelled");
                    break;
                }
            }
        }
    }
}
