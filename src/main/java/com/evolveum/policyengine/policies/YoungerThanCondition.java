package com.evolveum.policyengine.policies;

import com.evolveum.policyengine.model.User;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.Period;

/**
 * A policy condition that evaluates whether a user's age is less than a specified value.
 * <p>
 * This condition is met if the user's age, calculated from their birth date, is
 * strictly less than the configured value.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class YoungerThanCondition implements PolicyCondition {

    /**
     * The age threshold in years. The user's age must be less than this value for the condition to be true.
     */
    @NotNull(message = "Age value cannot be null.")
    @Positive(message = "Age must be a positive number.")
    private Integer value;

    /**
     * Evaluates the condition for a given user.
     *
     * @param user The user object to be evaluated.
     * @return {@code true} if the user's age is less than the configured value, {@code false} otherwise.
     * Returns {@code false} if the user's birthdate is not available.
     */
    @Override
    public boolean evaluate(User user) {
        if (user.getBirthDate() == null) {
            return false;
        }
        int age = Period.between(user.getBirthDate(), LocalDate.now()).getYears();
        return age < value;
    }

}