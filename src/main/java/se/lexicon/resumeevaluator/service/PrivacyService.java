package se.lexicon.resumeevaluator.service;

import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class PrivacyService {

    private static final String REDACTED = "[REDACTED]";

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "(?<!\\w)(?:\\+\\d{1,3}[ .-]?)?(?:\\(?\\d\\)?[ .-]?){7,14}\\d(?!\\w)");

    private static final Pattern PERSONAL_NUMBER_PATTERN = Pattern.compile(
            "\\b(?:\\d{8}|\\d{6})[-+]\\d{4}\\b");

    private static final Pattern ADDRESS_PATTERN = Pattern.compile(
            "(?i)\\b(address|adress|street address)\\h*:[^\\r\\n.;]*");

    private static final Pattern NAME_PATTERN = Pattern.compile(
            "(?i)\\b(name|full name|namn)\\h*:[^\\r\\n.;]*");

    public String redact(String text) {

        if (text == null || text.isBlank()) {
            return text;
        }

        text = EMAIL_PATTERN.matcher(text).replaceAll(REDACTED);

        text = PERSONAL_NUMBER_PATTERN.matcher(text)
                .replaceAll(REDACTED);

        text = PHONE_PATTERN.matcher(text)
                .replaceAll(REDACTED);

        text = ADDRESS_PATTERN.matcher(text)
                .replaceAll("$1: " + REDACTED);

        text = NAME_PATTERN.matcher(text)
                .replaceAll("$1: " + REDACTED);

        return text;
    }
}