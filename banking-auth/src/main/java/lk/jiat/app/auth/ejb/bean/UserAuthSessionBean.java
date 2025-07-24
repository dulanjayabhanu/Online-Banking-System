package lk.jiat.app.auth.ejb.bean;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import lk.jiat.app.core.model.entity.User;
import lk.jiat.app.core.service.UserAuthSession;
import lk.jiat.app.core.service.UserSession;

@Stateless
public class UserAuthSessionBean implements UserAuthSession {
    @EJB
    private UserSession userSession;

    @Override
    public boolean validateUser(String nic, String password){
        User user = userSession.getUserByNic(nic);

        return user != null && user.getPassword().equals(password);
    }
}
