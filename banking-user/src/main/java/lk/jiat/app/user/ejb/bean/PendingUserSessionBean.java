package lk.jiat.app.user.ejb.bean;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import lk.jiat.app.core.model.entity.City;
import lk.jiat.app.core.model.entity.PendingUser;
import lk.jiat.app.core.service.PendingUserSession;

import java.util.Date;
import java.util.List;

@Stateless
public class PendingUserSessionBean implements PendingUserSession {
    @PersistenceContext(unitName = "BankingSystemPU")
    private EntityManager entityManager;

    @Override
    public PendingUser validatePendingUser(String firstName, String lastName, String nic, String addressLine1, String addressLine2, String cityId, String contact, String initialDeposit, String email, String password) {
        PendingUser pendingUser = null;

        // check if the PendingUser already available or not
        if(findPendingUserByNic(nic) == null){
            // PendingUser not found and check if the cityId is valid
            if(Integer.parseInt(cityId) > 0){
                // get the city object from city table
                City city = entityManager.find(City.class, Integer.parseInt(cityId));

                if(city != null){
                    // city found and assign PendingUser object
                    pendingUser = new PendingUser(firstName,
                            lastName,
                            nic,
                            addressLine1,
                            addressLine2,
                            city,
                            contact,
                            Double.parseDouble(initialDeposit),
                            email,
                            password,
                            new Date());
                }
            }
        }

        return pendingUser;
    }

    @Override
    public void registerPendingUser(PendingUser pendingUser){
        entityManager.persist(pendingUser);
    }

    @TransactionAttribute(TransactionAttributeType.MANDATORY)
    @Override
    public void updatePendingUser(PendingUser pendingUser){
        entityManager.merge(pendingUser);
    }

    @Override
    public List<PendingUser> getNotApprovedPendingUsers(){
        return entityManager
                .createNamedQuery("PendingUser.getNotApprovedAll", PendingUser.class)
                .getResultList();
    }

    @Override
    public PendingUser findPendingUserByNic(String nic){
        try{
            return entityManager
                    .createNamedQuery("PendingUser.findByNic", PendingUser.class)
                    .setParameter("nic", nic)
                    .getSingleResult();

        }catch(NoResultException e){
            return null;
        }
    }
}
