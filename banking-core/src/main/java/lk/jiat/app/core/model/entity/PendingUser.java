package lk.jiat.app.core.model.entity;

import jakarta.persistence.*;
import lk.jiat.app.core.model.enums.PendingUserStatus;

import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "pending_users")
@Cacheable(value = false)
@NamedQueries({
        @NamedQuery(name="PendingUser.findByNic", query="select pu from PendingUser pu where pu.nic=:nic"),
        @NamedQuery(name="PendingUser.getNotApprovedAll", query="select pu from PendingUser pu where pu.pendingUserStatus<>'APPROVED'")
})
public class PendingUser implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;

    @Column(unique = true)
    private String nic;
    private String addressLine1;
    private String addressLine2;

    @ManyToOne
    private City city;
    private String contact;
    private Double initialDeposit;
    private String email;
    private String password;
    private Date requestedDate;

    @Enumerated(EnumType.STRING)
    private PendingUserStatus pendingUserStatus = PendingUserStatus.PENDING;

    public PendingUser(){

    }

    public PendingUser(String firstname, String lastName, String nic, String addressLine1, String addressLine2, City city, String contact, Double initialDeposit, String email, String password, Date requestedDate) {
        this.firstName = firstname;
        this.lastName = lastName;
        this.nic = nic;
        this.addressLine1 = addressLine1;
        this.addressLine2 = addressLine2;
        this.city = city;
        this.contact = contact;
        this.initialDeposit = initialDeposit;
        this.email = email;
        this.password = password;
        this.requestedDate  =requestedDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getNic() {
        return nic;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public Double getInitialDeposit() {
        return initialDeposit;
    }

    public void setInitialDeposit(Double initialDeposit) {
        this.initialDeposit = initialDeposit;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Date getRequestedDate() {
        return requestedDate;
    }

    public void setRequestedDate(Date requestedDate) {
        this.requestedDate = requestedDate;
    }

    public PendingUserStatus getPendingUserStatus() {
        return pendingUserStatus;
    }

    public void setPendingUserStatus(PendingUserStatus pendingUserStatus) {
        this.pendingUserStatus = pendingUserStatus;
    }
}
