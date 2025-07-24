package lk.jiat.app.core.exception;

public class PendingUserAccessViolationException extends RuntimeException{
    public PendingUserAccessViolationException(String message){
        super(message);
    }
}
