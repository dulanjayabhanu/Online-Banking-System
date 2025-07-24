package lk.jiat.app.core.interceptor;

import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import lk.jiat.app.core.annotation.UserLoginIntercept;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Base64;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

@UserLoginIntercept
@Interceptor
@Priority(1)
public class UserLoginInterceptor {
    private final static Logger USER_LOGIN_INTERCEPT_LOGGER;

    static{
        try{
            File interceptBasedLogDirectory = new File("logs");

            // check if the intercept based log directory available or not
            if(!interceptBasedLogDirectory.exists()){
                // directory not available and create new directory
                interceptBasedLogDirectory.mkdirs();
            }

            FileHandler fileHandler = new FileHandler("logs/user_login_intercept_logger.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setEncoding("UTF-8");

            USER_LOGIN_INTERCEPT_LOGGER = Logger.getLogger("UserLoginInterceptLogger");
            USER_LOGIN_INTERCEPT_LOGGER.setUseParentHandlers(false);
            USER_LOGIN_INTERCEPT_LOGGER.addHandler(fileHandler);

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
        // encode the parameters
        String encodedParameters = new String(Base64.getEncoder().encode(parameters.getBytes()));

        // log the credentials before proceed
        USER_LOGIN_INTERCEPT_LOGGER.info("LOGGING_ATTEMPT : " +
                "[method : " + targetMethodName + "] " +
                "[class : " + targetClassName + "] " +
                "[parameters : " + encodedParameters + "] " +
                "[time : " + LocalDateTime.now() + "]\n");

        Object proceed = invocationContext.proceed();

        // log the credentials after proceed
        USER_LOGIN_INTERCEPT_LOGGER.info("LOGGING_RESULT : " +
                "[method : " + targetMethodName + "] " +
                "[class : " + targetClassName + "]" +
                "[result : " + (proceed != null ? proceed.toString() : "null") + "]" +
                "[time : " + LocalDateTime.now() + "]\n");

        return proceed;
    }
}
