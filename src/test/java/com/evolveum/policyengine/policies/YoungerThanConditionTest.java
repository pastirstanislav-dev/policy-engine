package com.evolveum.policyengine.policies;

import com.evolveum.policyengine.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YoungerThanConditionTest {

    private YoungerThanCondition youngerThanCondition;
    private User user;

    @BeforeEach
    void setUp() {
        youngerThanCondition = new YoungerThanCondition();
        user = new User();
    }

    @Test
    void testUserIsYoungerThanValue() {
        youngerThanCondition.setValue(25);
        user.setBirthDate(LocalDate.now().minusYears(20));
        assertTrue(youngerThanCondition.evaluate(user));
    }

    @Test
    void testUserIsOlderThanValue() {
        youngerThanCondition.setValue(25);
        user.setBirthDate(LocalDate.now().minusYears(30));
        assertFalse(youngerThanCondition.evaluate(user));
    }

    @Test
    void testUserIsExactlyTheSameAgeAsValue() {
        youngerThanCondition.setValue(25);
        user.setBirthDate(LocalDate.now().minusYears(25));
        assertFalse(youngerThanCondition.evaluate(user));
    }

    @Test
    void testWithNullBirthDateReturnsFalse() {
        youngerThanCondition.setValue(25);
        user.setBirthDate(null);
        assertFalse(youngerThanCondition.evaluate(user));
    }
}
