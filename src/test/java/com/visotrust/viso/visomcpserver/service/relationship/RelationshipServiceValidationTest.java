/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.service.relationship;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.visotrust.viso.visomcpserver.model.relationship.RelationshipCreateInput;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RelationshipServiceValidationTest {

    @Autowired private RelationshipService service;

    @Test
    void rejectsAHomepageThatIsNotAUrl() {
        RelationshipCreateInput input =
                new RelationshipCreateInput(
                        "Acme",
                        "not a url",
                        null,
                        null,
                        null,
                        null,
                        null,
                        "owner@example.test",
                        null,
                        null);

        assertThatThrownBy(() -> service.createRelationship(input))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("Invalid url provided for homepage");
    }

    @Test
    void rejectsAMissingBusinessOwnerEmail() {
        RelationshipCreateInput input =
                new RelationshipCreateInput(
                        "Acme",
                        "https://acme.example",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null);

        assertThatThrownBy(() -> service.createRelationship(input))
                .isInstanceOf(ConstraintViolationException.class)
                .hasMessageContaining("businessOwnerEmail");
    }
}
