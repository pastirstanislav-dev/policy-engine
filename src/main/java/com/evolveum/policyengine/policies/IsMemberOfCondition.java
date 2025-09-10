package com.evolveum.policyengine.policies;

import com.evolveum.policyengine.model.User;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A policy condition that checks if a user is a member of a specific organizational unit.
 * <p>
 * This condition is met if the configured value matches any of the entries in the user's
 * list of organizational units.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class IsMemberOfCondition implements PolicyCondition {

    /**
     * The name of the organizational unit to check for.
     * For example, "Software Development" or "Support".
     */
    @NotBlank(message = "Organization unit value cannot be blank.")
    private String value;

    /**
     * Evaluates the condition for a given user.
     *
     * @param user The user object to be evaluated.
     * @return {@code true} if the user is a member of the specified organizational unit, {@code false} otherwise.
     * Returns {@code false} if the user's organizational unit list or the configured value is null.
     */
    @Override
    public boolean evaluate(User user) {
        if (user.getOrganizationUnit() == null || value == null) {
            return false;
        }
        return user.getOrganizationUnit().contains(value);
    }
}