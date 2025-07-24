package lk.jiat.app.core.dto;

public class UserDTO {
    private String fullName;
    private String nic;
    private String address;
    private String contact;
    private String email;

    public UserDTO(){

    }

    public UserDTO(String fullName, String nic, String address, String contact, String email) {
        this.fullName = fullName;
        this.nic = nic;
        this.address = address;
        this.contact = contact;
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getNic() {
        return nic;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
