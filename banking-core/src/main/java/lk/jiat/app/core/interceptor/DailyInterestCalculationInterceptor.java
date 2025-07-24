package lk.jiat.app.core.interceptor;

import jakarta.annotation.Priority;
import jakarta.interceptor.AroundTimeout;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import lk.jiat.app.core.annotation.DailyInterestCalculationIntercept;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

@DailyInterestCalculationIntercept
@Interceptor
@Priority(1)
public class DailyInterestCalculationInterceptor {
    private final static Logger DAILY_INTEREST_CALCULATION_INTERCEPT_LOGGER;

    static{
        try{
            File interceptBasedLogDirectory = new File("logs");

            // check if the intercept based log directory available or not
            if(!interceptBasedLogDirectory.exists()){
                // directory not available and create new directory
                interceptBasedLogDirectory.mkdirs();
            }

            FileHandler fileHandler = new FileHandler("logs/daily_interest_calculation_intercept_logger.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setEncoding("UTF-8");

            DAILY_INTEREST_CALCULATION_INTERCEPT_LOGGER = Logger.getLogger("DailyInterestCalculationInterceptLogger");
            DAILY_INTEREST_CALCULATION_INTERCEPT_LOGGER.setUseParentHandlers(false);
            DAILY_INTEREST_CALCULATION_INTERCEPT_LOGGER.addHandler(fileHandler);

        }catch(IOException | SecurityException e){
            throw new RuntimeException(e);
        }
    }

    @AroundTimeout
    public Object intercept(InvocationContext invocationContext) throws Exception{

        // construct the target class name
        String targetClassName = invocationContext.getTarget().getClass().getSimpleName();
        // construct the target method name
        String targetMethodName = invocationContext.getMethod().getName();

        // log the credentials before proceed
        DAILY_INTEREST_CALCULATION_INTERCEPT_LOGGER.info("DAILY_INTEREST_CALCULATION_START : " +
                "[method : " + targetMethodName + "] " +
                "[class : " + targetClassName + "] " +
                "[time : " + LocalDateTime.now() + "]\n");

        // store the current time before the calculation process start
        long startingTimeInMilliseconds = new Date().getTime();

        Object proceed = invocationContext.proceed();

        // get the time difference in milliseconds
        long timeGapInMilliseconds = new Date().getTime() - startingTimeInMilliseconds;

        // log the credentials after proceed
        DAILY_INTEREST_CALCULATION_INTERCEPT_LOGGER.info("DAILY_INTEREST_CALCULATION_COMPLETE : " +
                "[method : " + targetMethodName + "] " +
                "[class : " + targetClassName + "]" +
                "[time duration : " + timeGapInMilliseconds + " ms]" +
                "[time : " + LocalDateTime.now() + "]\n");

        return proceed;
    }
}
