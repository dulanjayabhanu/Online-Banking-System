package lk.jiat.app.user.ejb.bean;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import lk.jiat.app.core.annotation.UserLoginIntercept;
import lk.jiat.app.core.model.entity.User;
import lk.jiat.app.core.model.enums.UserStatus;
import lk.jiat.app.core.model.enums.UserType;
import lk.jiat.app.core.service.UserSession;

@Stateless
public class UserSessionBean implements UserSession {
    @PersistenceContext(unitName = "BankingSystemPU")
    EntityManager entityManager;

    @Override
    public User getUserById(Long id){
        return entityManager.find(User.class, id);
    }

    @Override
    public User getUserByNic(String nic){
        try{
            return entityManager
                    .createNamedQuery("User.findByNic", User.class)
                    .setParameter("nic", nic)
                    .getSingleResult();

        }catch(NoResultException e){
            return null;
        }
    }

    @RolesAllowed({"SUPER_ADMIN", "ADMIN"})
    @Override
    public void addUser(User user){
        entityManager.persist(user);
    }

    @RolesAllowed({"SUPER_ADMIN", "ADMIN"})
    @Override
    public void updateUser(User user){
        entityManager.merge(user);
    }

    @RolesAllowed({"SUPER_ADMIN", "ADMIN"})
    @Override
    public void deleteUser(User user){
        entityManager.remove(user);
    }

    @Override
    public UserType getUserTypeByNic(String nic){
        UserType userType = null;

        // get the User object
        User user = getUserByNic(nic);

        // check if the available or not
        if(user != null){
            // user object found
            userType = user.getUserType();
        }

        return userType;
    }

    @UserLoginIntercept
    @Override
    public boolean validateUser(String nic){
        boolean isValid = false;
        User user = getUserByNic(nic);

        // check if the user found for not
        if(user != null){
            // user found and check the user status and user type
            if(user.getUserType().equals(UserType.USER) && user.getStatus().equals(UserStatus.ACTIVE)){
                // user type and status matched
                isValid = true;
            }
        }
        return isValid;
    }
}
