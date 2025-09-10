package com.evolveum.policyengine.policies;

import com.evolveum.policyengine.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmailDomainIsConditionTest {

    private EmailDomainIsCondition emailDomainIsCondition;
    private User user;

    @BeforeEach
    void setUp() {
        emailDomainIsCondition = new EmailDomainIsCondition();
        user = new User();
    }

    @Test
    void testEmailDomainMatches() {
        emailDomainIsCondition.setValue("evolveum.com");
        user.setEmailAddress("jdoe@evolveum.com");
        assertTrue(emailDomainIsCondition.evaluate(user));
    }

    @Test
    void testEmailDomainDoesNotMatch() {
        emailDomainIsCondition.setValue("evolveum.com");
        user.setEmailAddress("test@gmail.com");
        assertFalse(emailDomainIsCondition.evaluate(user));
    }

    @Test
    void testEmailAddressIsNull() {
        emailDomainIsCondition.setValue("evolveum.com");
        user.setEmailAddress(null);
        assertFalse(emailDomainIsCondition.evaluate(user));
    }

    @Test
    void testValueIsNull() {
        emailDomainIsCondition.setValue(null);
        user.setEmailAddress("jdoe@evolveum.com");
        assertFalse(emailDomainIsCondition.evaluate(user));
    }
}
