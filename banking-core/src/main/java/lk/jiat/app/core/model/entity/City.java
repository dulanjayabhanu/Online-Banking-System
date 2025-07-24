package lk.jiat.app.core.model.entity;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "city")
@Cacheable(value = true)
@NamedQueries({
        @NamedQuery(name = "City.findAllCities", query = "select c from City c"),
        @NamedQuery(name = "City.findCityByName", query = "select c from City c where c.name=:name")
})
public class City implements Serializable{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;

    public City(){

    }

    public City(String name){
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
