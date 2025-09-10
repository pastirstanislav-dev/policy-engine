package com.evolveum.policyengine.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a user entity with personal and professional attributes.
 * It holds the user's details and a dynamically updated list of applicable policies.
 * <p>
 * This class is designed to be populated from a data source, such as a JSON configuration.
 */
@Data
@NoArgsConstructor
@Schema(description = "Represents a user in the system with relevant attributes and assigned policies.")
public class User {
    @Schema(description = "The unique name of the user.")
    @NotBlank(message = "Name cannot be blank")
    private String name;

    @Schema(description = "The user's first name.")
    private String firstName;

    @Schema(description = "The user's last name.")
    private String lastName;

    @Schema(description = "The user's email address.")
    @Email(message = "Email must be a valid email address")
    private String emailAddress;

    @Schema(description = "A list of organizational units the user belongs to.")
    private List<String> organizationUnit;

    @Schema(description = "The user's birth date in YYYY-MM-DD format.")
    private LocalDate birthDate;

    @Schema(description = "The date the user was registered in YYYY-MM-DD format.")
    private LocalDate registeredOn;

    @Schema(description = "A set of IDs of policies currently assigned to the user.")
    private Set<String> policy = new HashSet<>();
}
