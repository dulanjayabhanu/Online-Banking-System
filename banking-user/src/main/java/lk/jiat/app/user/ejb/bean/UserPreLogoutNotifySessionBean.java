package lk.jiat.app.user.ejb.bean;

import jakarta.ejb.Stateless;
import jakarta.interceptor.Interceptors;
import lk.jiat.app.core.interceptor.UserLogoutInterceptor;
import lk.jiat.app.core.service.UserPreLogoutNotifySession;

@Interceptors({UserLogoutInterceptor.class})
@Stateless
public class UserPreLogoutNotifySessionBean implements UserPreLogoutNotifySession {
    @Override
    public void logUserLogoutAttempt(){
        System.out.println("User logout process completed");
    }
}
