package com.evolveum.policyengine.model;

import com.evolveum.policyengine.policies.EmailDomainIsCondition;
import com.evolveum.policyengine.policies.IsMemberOfCondition;
import com.evolveum.policyengine.policies.PolicyCondition;
import com.evolveum.policyengine.policies.YoungerThanCondition;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a policy object that defines a set of conditions for its applicability.
 * A policy is applicable to a user if any of its defined conditions are met.
 * <p>
 * This class is designed to be deserialized from a JSON configuration.
 *
 * @see com.evolveum.policyengine.policies.PolicyCondition
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Represents a policy object with a set of conditions for its applicability.")
public class Policy {
    @Schema(description = "The unique identifier for the policy.")
    private String id;

    @Schema(description = "The human-readable name of the policy.")
    private String name;

    @JsonDeserialize(as = YoungerThanCondition.class)
    @Schema(description = "A condition that checks if the user's age is less than a specified value.")
    private PolicyCondition youngerThan;

    @JsonDeserialize(as = EmailDomainIsCondition.class)
    @Schema(description = "A condition that checks if the user's email domain matches a specified value.")
    private PolicyCondition emailDomainIs;

    @JsonDeserialize(as = IsMemberOfCondition.class)
    @Schema(description = "A condition that checks if the user is a member of a specific organization unit.")
    private PolicyCondition isMemberOf;
}
