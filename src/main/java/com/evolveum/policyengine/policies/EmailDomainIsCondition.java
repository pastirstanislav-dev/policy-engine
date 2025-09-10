package com.evolveum.policyengine.policies;

import com.evolveum.policyengine.model.User;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A policy condition that evaluates whether a user's email address belongs to a specific domain.
 * This condition is typically used to identify internal users or users from a specific partner company.
 * <p>
 * The condition is met if the domain part of the user's email address exactly matches the configured value.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmailDomainIsCondition implements PolicyCondition {

    /**
     * The target email domain to check against the user's email address.
     * For example, "evolveum.com".
     */
    @NotBlank(message = "Email domain cannot be blank.")
    @Pattern(regexp = "^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$", message = "Invalid email domain format.")
    private String value;

    /**
     * Evaluates the condition for a given user.
     *
     * @param user The user object to be evaluated.
     * @return {@code true} if the user's email domain matches the configured value, {@code false} otherwise.
     * Returns {@code false} if the user's email address or the configured value is null.
     */
    @Override
    public boolean evaluate(User user) {
        if (user.getEmailAddress() == null || value == null) {
            return false;
        }
        String domain = user.getEmailAddress().substring(user.getEmailAddress().indexOf("@") + 1);
        return domain.equals(value);
    }
}







