package lk.jiat.app.core.service;

import jakarta.ejb.Remote;
import lk.jiat.app.core.model.entity.City;

import java.util.List;

@Remote
public interface PendingUserUtilityManageSession {
    String getInitialDepositAmount();
    List<City> getAddressCities();
    City getAddressCityById(int id);
}
