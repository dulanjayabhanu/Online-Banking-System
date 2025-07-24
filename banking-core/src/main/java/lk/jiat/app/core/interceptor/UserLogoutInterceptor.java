package lk.jiat.app.core.interceptor;

import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.InvocationContext;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class UserLogoutInterceptor {
    private final static Logger USER_LOGOUT_INTERCEPT_LOGGER;

    static{
        try{
            File interceptBasedLogDirectory = new File("logs");

            // check if the intercept based log directory available or not
            if(!interceptBasedLogDirectory.exists()){
                // directory not available and create new directory
                interceptBasedLogDirectory.mkdirs();
            }

            FileHandler fileHandler = new FileHandler("logs/user_logout_intercept_logger.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setEncoding("UTF-8");

            USER_LOGOUT_INTERCEPT_LOGGER = Logger.getLogger("UserLogoutInterceptLogger");
            USER_LOGOUT_INTERCEPT_LOGGER.setUseParentHandlers(false);
            USER_LOGOUT_INTERCEPT_LOGGER.addHandler(fileHandler);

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

        // log the credentials before proceed
        USER_LOGOUT_INTERCEPT_LOGGER.info("LOGOUT_ATTEMPT : " +
                "[method : " + targetMethodName + "] " +
                "[class : " + targetClassName + "] " +
                "[time : " + LocalDateTime.now() + "]\n");

        Object proceed = invocationContext.proceed();

        // log the credentials after proceed
        USER_LOGOUT_INTERCEPT_LOGGER.info("LOGOUT_RESULT : " +
                "[method : " + targetMethodName + "] " +
                "[class : " + targetClassName + "]" +
                "[result : " + (proceed != null ? proceed.toString() : "null") + "]" +
                "[time : " + LocalDateTime.now() + "]\n");

        return proceed;
    }
}
