package lk.jiat.app.core.interceptor;

import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import lk.jiat.app.core.annotation.FundTransferIntercept;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

@FundTransferIntercept
@Interceptor
@Priority(1)
public class FundTransferInterceptor {
    private final static Logger FUND_TRANSFER_INTERCEPT_LOGGER;

    static{
        try{
            File interceptBasedLogDirectory = new File("logs");

            // check if the intercept based log directory available or not
            if(!interceptBasedLogDirectory.exists()){
                // directory not available and create new directory
                interceptBasedLogDirectory.mkdirs();
            }

            FileHandler fileHandler = new FileHandler("logs/fund_transfer_intercept_logger.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setEncoding("UTF-8");

            FUND_TRANSFER_INTERCEPT_LOGGER = Logger.getLogger("FundTransferInterceptLogger");
            FUND_TRANSFER_INTERCEPT_LOGGER.setUseParentHandlers(false);
            FUND_TRANSFER_INTERCEPT_LOGGER.addHandler(fileHandler);

        }catch(IOException | SecurityException e){
            throw new RuntimeException(e);
        }
    }

    @AroundInvoke
    public Object intercept(InvocationContext invocationContext) throws Exception{

        // construct the target class name
        String targetClassName = invocationContext.getTarget().getClass().getSimpleName();
        // construct the target method name
        String targetMethodName = invocationContext.getMethod().getName();
        // construct the target parameters names
        String parameters = Arrays.toString(invocationContext.getParameters());

        // log the credentials before proceed
        FUND_TRANSFER_INTERCEPT_LOGGER.info("FUND_TRANSFER_RELATED_DEBIT_AND_CREDIT_UPDATE_PROCESS_START : " +
                "[method : " + targetMethodName + "] " +
                "[class : " + targetClassName + "] " +
                "[parameters : " + parameters + "] " +
                "[time : " + LocalDateTime.now() + "]\n");

        // store the current time before the process start
        long startingTimeInMilliseconds = new Date().getTime();

        Object proceed = invocationContext.proceed();

        // get the time difference in milliseconds
        long timeGapInMilliseconds = new Date().getTime() - startingTimeInMilliseconds;

        // log the credentials after proceed
        FUND_TRANSFER_INTERCEPT_LOGGER.info("FUND_TRANSFER_RELATED_DEBIT_AND_CREDIT_UPDATE_PROCESS_COMPLETE : " +
                "[method : " + targetMethodName + "] " +
                "[time duration : " + timeGapInMilliseconds + " ms]" +
                "[time : " + LocalDateTime.now() + "]\n");

        return proceed;
    }
}
