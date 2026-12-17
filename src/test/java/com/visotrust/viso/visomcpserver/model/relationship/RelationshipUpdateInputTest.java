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

class RelationshipUpdateInputTest {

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
    @ValueSource(strings = {" ", "hp.com", "https://acme.example"})
    void acceptsALeftOutOrValidHomepage(String homepage) {
        assertThat(homepageViolations(homepage)).isEmpty();
    }

    @Test
    void rejectsAHomepageThatIsNotAUrl() {
        assertThat(homepageViolations("not a url"))
                .containsExactly("Invalid url provided for homepage");
    }

    @Test
    void leavesABlankHomepageOutOfTheUpdate() {
        assertThat(updateWithHomepage(" ").homepage()).isNull();
    }

    private Set<String> homepageViolations(String homepage) {
        Set<ConstraintViolation<RelationshipUpdateInput>> violations =
                validator.validate(updateWithHomepage(homepage));
        return violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.toSet());
    }

    private static RelationshipUpdateInput updateWithHomepage(String homepage) {
        return new RelationshipUpdateInput(
                1L, null, homepage, null, null, null, null, null, null, null);
    }
}
