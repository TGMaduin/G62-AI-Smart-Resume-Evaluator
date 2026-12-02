package se.lexicon.resumeevaluator.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrivacyServiceTest {

    private final PrivacyService privacyService =
            new PrivacyService();

    @Test
    void shouldRedactEmailAddress() {
        String input = "Email: alex@example.com";

        assertEquals(
                "Email: [REDACTED]",
                privacyService.redact(input));
    }

    @Test
    void shouldRedactPhoneNumber() {
        String input = "Phone: +46 70 123 45 67";

        assertEquals(
                "Phone: [REDACTED]",
                privacyService.redact(input));
    }

    @Test
    void shouldRedactPersonalNumber() {
        String input = "Personal number: 19900101-1234";

        assertEquals(
                "Personal number: [REDACTED]",
                privacyService.redact(input));
    }

    @Test
    void shouldRedactAddress() {
        String input = "Address: Example Street 12, 123 45 Stockholm";

        assertEquals(
                "Address: [REDACTED]",
                privacyService.redact(input));
    }

    @Test
    void shouldRedactNameWithLabel() {
        String input = "Name: Alex Example";

        assertEquals(
                "Name: [REDACTED]",
                privacyService.redact(input));
    }

    @Test
    void shouldPreserveTechnicalSkills() {
        String input = "Java, Spring Boot, REST APIs, MySQL and Git";

        assertEquals(input, privacyService.redact(input));
    }

    @Test
    void shouldRedactMultiplePersonalDetails() {
        String input = """
                Name: Alex Example
                Email: alex@example.com
                Phone: +46 70 123 45 67
                Address: Example Street 12
                Skills: Java and Spring Boot
                """;

        String expected = """
                Name: [REDACTED]
                Email: [REDACTED]
                Phone: [REDACTED]
                Address: [REDACTED]
                Skills: Java and Spring Boot
                """;

        assertEquals(expected, privacyService.redact(input));
    }

    @Test
    void shouldHandleEmptyInput() {
        assertEquals("", privacyService.redact(""));
    }

    @Test
    void shouldHandleNullInput() {
        assertNull(privacyService.redact(null));
    }

    @Test
    void shouldPreserveSkillsOnSameLineAsPersonalDetails() {

        String input = "Name: Alex Example. Email: alex@example.com. "
                + "Java developer with experience in Spring Boot and MySQL.";

        String expected = "Name: [REDACTED]. Email: [REDACTED]. "
                + "Java developer with experience in Spring Boot and MySQL.";

        assertEquals(expected, privacyService.redact(input));
    }
}