package com.evolveum.policyengine.policies;

import com.evolveum.policyengine.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IsMemberOfConditionTest {

    private IsMemberOfCondition isMemberOfCondition;
    private User user;

    @BeforeEach
    void setUp() {
        isMemberOfCondition = new IsMemberOfCondition();
        user = new User();
    }

    @Test
    void testUserIsMemberOfOrganizationUnit() {
        isMemberOfCondition.setValue("Software Development");
        user.setOrganizationUnit(List.of("Software Development", "Support"));
        assertTrue(isMemberOfCondition.evaluate(user));
    }

    @Test
    void testUserIsNotMemberOfOrganizationUnit() {
        isMemberOfCondition.setValue("Marketing");
        user.setOrganizationUnit(List.of("Software Development", "Support"));
        assertFalse(isMemberOfCondition.evaluate(user));
    }

    @Test
    void testOrganizationUnitIsNull() {
        isMemberOfCondition.setValue("Marketing");
        user.setOrganizationUnit(null);
        assertFalse(isMemberOfCondition.evaluate(user));
    }

    @Test
    void testValueIsNull() {
        isMemberOfCondition.setValue(null);
        user.setOrganizationUnit(List.of("Software Development", "Support"));
        assertFalse(isMemberOfCondition.evaluate(user));
    }
}
