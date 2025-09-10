package com.evolveum.policyengine.service;

import com.evolveum.policyengine.model.Policy;
import com.evolveum.policyengine.model.User;
import com.evolveum.policyengine.policies.EmailDomainIsCondition;
import com.evolveum.policyengine.policies.IsMemberOfCondition;
import com.evolveum.policyengine.policies.YoungerThanCondition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class PolicyEngineServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private PolicyService policyService;

    @InjectMocks
    private PolicyEngineService policyEngineService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRecomputePoliciesForUser() {
        User user = new User();
        user.setName("jdoe");
        user.setEmailAddress("jdoe@evolveum.com");
        user.setOrganizationUnit(List.of("Software Development", "Support"));
        user.setBirthDate(LocalDate.now().minusYears(15));

        Policy underagedPolicy = new Policy();
        underagedPolicy.setId("underaged");
        underagedPolicy.setYoungerThan(new YoungerThanCondition());
        YoungerThanCondition youngerThanCondition = (YoungerThanCondition) underagedPolicy.getYoungerThan();
        youngerThanCondition.setValue(18);

        Policy internalUserPolicy = new Policy();
        internalUserPolicy.setId("internal-user");
        internalUserPolicy.setEmailDomainIs(new EmailDomainIsCondition());
        EmailDomainIsCondition emailDomainIsCondition = (EmailDomainIsCondition) internalUserPolicy.getEmailDomainIs();
        emailDomainIsCondition.setValue("evolveum.com");

        Policy memberOfPolicy = new Policy();
        memberOfPolicy.setId("member-of-policy");
        memberOfPolicy.setIsMemberOf(new IsMemberOfCondition());
        IsMemberOfCondition isMemberOfCondition = (IsMemberOfCondition) memberOfPolicy.getIsMemberOf();
        isMemberOfCondition.setValue("Software Development");

        when(userService.findById("jdoe")).thenReturn(Optional.of(user));
        when(policyService.findAll()).thenReturn(List.of(underagedPolicy, internalUserPolicy, memberOfPolicy));

        policyEngineService.recomputePoliciesForUser("jdoe");

        verify(userService, times(1)).save(user);
        assertTrue(user.getPolicy().contains("underaged"));
        assertTrue(user.getPolicy().contains("internal-user"));
        assertTrue(user.getPolicy().contains("member-of-policy"));
        assertEquals(3, user.getPolicy().size());
    }

    @Test
    void testRecomputeAllUsersPolicies() {
        User user1 = new User();
        user1.setName("jdoe");

        User user2 = new User();
        user2.setName("rsmith");

        when(userService.findAll()).thenReturn(List.of(user1, user2));

        when(userService.findById("jdoe")).thenReturn(Optional.of(user1));
        when(userService.findById("rsmith")).thenReturn(Optional.of(user2));
        when(policyService.findAll()).thenReturn(List.of());

        policyEngineService.recomputeAllUsersPolicies();

        verify(userService, times(1)).save(user1);
        verify(userService, times(1)).save(user2);
    }

    @Test
    void testPolicyIsNotApplicable() {
        User user = new User();
        user.setName("rsmith");
        user.setEmailAddress("rsmith@another-company.com");
        user.setBirthDate(LocalDate.now().minusYears(30));

        Policy underagedPolicy = new Policy();
        underagedPolicy.setId("underaged");
        underagedPolicy.setYoungerThan(new YoungerThanCondition());
        YoungerThanCondition youngerThanCondition = (YoungerThanCondition) underagedPolicy.getYoungerThan();
        youngerThanCondition.setValue(18);

        Policy internalUserPolicy = new Policy();
        internalUserPolicy.setId("internal-user");
        internalUserPolicy.setEmailDomainIs(new EmailDomainIsCondition());
        EmailDomainIsCondition emailDomainIsCondition = (EmailDomainIsCondition) internalUserPolicy.getEmailDomainIs();
        emailDomainIsCondition.setValue("evolveum.com");

        when(userService.findById("rsmith")).thenReturn(Optional.of(user));
        when(policyService.findAll()).thenReturn(List.of(underagedPolicy, internalUserPolicy));

        policyEngineService.recomputePoliciesForUser("rsmith");

        assertTrue(user.getPolicy().isEmpty());

        verify(userService, times(1)).save(user);
    }

    @Test
    void testRecomputePoliciesForUser_UserNotFound() {
        when(userService.findById("nonexistentUser")).thenReturn(Optional.empty());

        policyEngineService.recomputePoliciesForUser("nonexistentUser");

        verify(userService, never()).save(any(User.class));
    }
}
