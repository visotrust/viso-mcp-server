/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.relationship;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class RelationshipCreateInputTest {

    private static final String INVALID_HOMEPAGE_MESSAGE = "Invalid url provided for homepage";
    private static final String HOMEPAGE_TOO_LONG_MESSAGE =
            "Homepage must be 255 characters or fewer";

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(
            strings = {
                "https://acme.example",
                "acme.example",
                "hp.com",
                "a.io",
                "HTTPS://ACME.COM",
                "www.acme.com/about?ref=1",
                "acme.com:8080"
            })
    void acceptsAMissingOrValidHomepage(String homepage) {
        assertThat(homepageViolations(homepage)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"not a url", "acme", "acme..com", "acme.co1", "ftp://acme.com"})
    void rejectsAHomepageThatIsNotAUrl(String homepage) {
        assertThat(homepageViolations(homepage)).containsExactly(INVALID_HOMEPAGE_MESSAGE);
    }

    @Test
    void acceptsAHomepageAtTheColumnLimit() {
        String homepage = "https://example.com/" + "a".repeat(235);
        assertThat(homepage).hasSize(255);
        assertThat(homepageViolations(homepage)).isEmpty();
    }

    @Test
    void rejectsAHomepageBeyondTheColumnLimit() {
        String homepage = "https://example.com/" + "a".repeat(236);
        assertThat(homepageViolations(homepage)).containsExactly(HOMEPAGE_TOO_LONG_MESSAGE);
    }

    private Set<String> homepageViolations(String homepage) {
        RelationshipCreateInput input =
                new RelationshipCreateInput(
                        "Acme",
                        homepage,
                        null,
                        null,
                        null,
                        null,
                        null,
                        "owner@example.test",
                        null,
                        null);
        Set<ConstraintViolation<RelationshipCreateInput>> violations = validator.validate(input);
        return violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.toSet());
    }
}
