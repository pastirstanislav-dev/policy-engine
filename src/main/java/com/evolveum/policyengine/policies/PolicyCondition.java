package com.evolveum.policyengine.policies;

import com.evolveum.policyengine.model.User;

/**
 * A functional interface that defines the contract for a policy condition.
 * Any class that implements this interface represents a specific rule
 * that can be evaluated against a user object.
 */
public interface PolicyCondition {

    /**
     * Evaluates the policy condition against a given user.
     * Implementing classes must provide the specific logic for this evaluation.
     *
     * @param user The user object to be evaluated.
     * @return {@code true} if the user meets the condition, {@code false} otherwise.
     */
    boolean evaluate(User user);

}