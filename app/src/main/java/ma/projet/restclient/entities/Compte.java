package ma.projet.restclient.entities;

import com.google.gson.annotations.SerializedName;
import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;

import java.util.Date;

@Root(name = "item", strict = false)
public class Compte {
    @SerializedName("id")
    @Element(name = "id")
    private Long id;

    @SerializedName("solde")
    @Element(name = "solde")
    private double solde;

    @SerializedName("dateCreation")
    @Element(name = "dateCreation")
    private Date dateCreation;

    @SerializedName("type")
    @Element(name = "type")
    private String type;

    // Constructors, getters, setters
    public Compte() {}

    public Compte(Long id, double solde, Date dateCreation, String type) {
        this.id = id;
        this.solde = solde;
        this.dateCreation = dateCreation;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public double getSolde() {
        return solde;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }

    public Date getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Date dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
