package fatec.les.livraria.dto;

import fatec.les.livraria.model.client.Client;
import fatec.les.livraria.model.client.Address;

public class RegistrationDTO {
    public Client client;
    public Address address;
    public String passwordConfirmation;

    public Address getAddress() {
        return address;
    }

    public String getPasswordConfirmation() {
        return passwordConfirmation;
    }

    public void setPasswordConfirmation(String passwordConfirmation) {
        this.passwordConfirmation = passwordConfirmation;
    }

    public void setAddress(Address address) {
        this.address = address;
    }


    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

}