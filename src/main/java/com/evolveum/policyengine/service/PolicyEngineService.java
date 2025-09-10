package com.evolveum.policyengine.service;

import com.evolveum.policyengine.model.Policy;
import com.evolveum.policyengine.model.User;
import com.evolveum.policyengine.policies.PolicyCondition;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


/**
 * The core service responsible for managing and applying policies to users.
 * This service orchestrates the evaluation of policy conditions and updates user profiles
 * to reflect the currently applicable policies.
 */
@Service
public class PolicyEngineService {

    private final UserService userService;
    private final PolicyService policyService;

    public PolicyEngineService(UserService userService, PolicyService policyService) {
        this.userService = userService;
        this.policyService = policyService;
    }

    /**
     * Recomputes the applicable policies for every user in the system.
     * This method is typically invoked when a new policy is added or an existing one is modified,
     * to ensure data consistency across all user profiles.
     */
    public void recomputeAllUsersPolicies() {
        Collection<User> users = userService.findAll();
        for (User user : users) {
            recomputePoliciesForUser(user.getName());
        }
    }

    /**
     * Recomputes and updates the policies for a specific user.
     * The method clears the user's current policy list and then evaluates all available policies
     * to determine which ones are applicable. The user object is then saved.
     *
     * @param userName The unique name (ID) of the user whose policies need to be recomputed.
     */
    public void recomputePoliciesForUser(String userName) {
        userService.findById(userName).ifPresent(user -> {
            user.getPolicy().clear();
            Collection<Policy> policies = policyService.findAll();

            for (Policy policy : policies) {
                if (isPolicyApplicable(user, policy)) {
                    user.getPolicy().add(policy.getId());
                }
            }
            userService.save(user);
        });
    }

    /**
     * Determines if a given policy is applicable to a specific user.
     * A policy is considered applicable if at least one of its conditions evaluates to true for the user.
     *
     * @param user The user object to evaluate.
     * @param policy The policy to check for applicability.
     * @return {@code true} if the policy is applicable to the user, {@code false} otherwise.
     */
    private boolean isPolicyApplicable(User user, Policy policy) {
        List<PolicyCondition> conditions = new ArrayList<>();
        if (policy.getYoungerThan() != null) {
            conditions.add(policy.getYoungerThan());
        }
        if (policy.getEmailDomainIs() != null) {
            conditions.add(policy.getEmailDomainIs());
        }
        if (policy.getIsMemberOf() != null) {
            conditions.add(policy.getIsMemberOf());
        }

        for (PolicyCondition condition : conditions) {
            if (condition.evaluate(user)) {
                return true;
            }
        }
        return false;
    }

}






