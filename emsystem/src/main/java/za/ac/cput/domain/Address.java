package za.ac.cput.domain;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/*
 * The street address of the household. Embedded on User rather than stored as its
 * own entity, because an address has no identity of its own — it exists only as
 * part of the account it belongs to.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Address {

    @NotBlank
    private String streetNumber;

    @NotBlank
    private String streetName;

    @NotBlank
    private String suburb;

    @NotBlank
    private String city;

    @NotBlank
    @jakarta.validation.constraints.Pattern(regexp = "\\d{4}", message = "Postal code must be four digits.")
    private String postalCode;

    @Builder
    public Address(String streetNumber, String streetName, String suburb, String city, String postalCode) {
        this.streetNumber = streetNumber;
        this.streetName = streetName;
        this.suburb = suburb;
        this.city = city;
        this.postalCode = postalCode;
    }

    public String getFullAddress() {
        return streetNumber + " " + streetName + ", " + suburb + ", " + city + ", " + postalCode;
    }
}
