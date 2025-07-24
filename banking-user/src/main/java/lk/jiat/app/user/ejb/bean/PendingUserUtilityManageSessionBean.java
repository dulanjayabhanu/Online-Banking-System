package lk.jiat.app.user.ejb.bean;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lk.jiat.app.core.model.entity.City;
import lk.jiat.app.core.service.PendingUserUtilityManageSession;
import lk.jiat.app.core.util.EnvironmentVariableManager;

import java.util.List;

@Stateless
public class PendingUserUtilityManageSessionBean implements PendingUserUtilityManageSession {
    @PersistenceContext(unitName = "BankingSystemPU")
    private EntityManager entityManager;

    @Override
    public String getInitialDepositAmount(){
        return EnvironmentVariableManager.getProperty("account.initialDeposit");
    }

    @Override
    public List<City> getAddressCities(){
        return entityManager.createNamedQuery("City.findAllCities", City.class)
                .getResultList();
    }

    @Override
    public City getAddressCityById(int id){
        return entityManager.find(City.class, id);
    }
}
