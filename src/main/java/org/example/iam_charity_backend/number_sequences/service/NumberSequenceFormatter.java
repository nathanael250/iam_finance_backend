package org.example.iam_charity_backend.number_sequences.service;

import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class NumberSequenceFormatter {

    private static final Pattern UNIQUE_VALUE_PATTERN = Pattern.compile("\\{U(\\d+)}");
    private static final int TOKEN_MIN = 10_000_000;
    private static final int TOKEN_BOUND = 90_000_000;

    private final SecureRandom secureRandom = new SecureRandom();

    public String format(String pattern, Long value, NumberSequenceContext context) {
        if (!hasText(pattern)) {
            return String.format("%07d", value);
        }

        String formatted = replaceUniqueValue(pattern, value);
        LocalDate today = LocalDate.now();

        formatted = formatted
                .replace("{Token}", randomToken())
                .replace("{BowUniqueNumber}", valueOrEmpty(context == null ? null : context.borrowerUniqueNumber()))
                .replace("{StaffId}", valueOrEmpty(context == null ? null : context.staffId()))
                .replace("{yyyy}", today.format(DateTimeFormatter.ofPattern("yyyy")))
                .replace("{yy}", today.format(DateTimeFormatter.ofPattern("yy")))
                .replace("{mm}", today.format(DateTimeFormatter.ofPattern("MM")))
                .replace("{dd}", today.format(DateTimeFormatter.ofPattern("dd")))
                .replace("{dd/mm/yyyy}", today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .replace("{dd/mm/yy}", today.format(DateTimeFormatter.ofPattern("dd/MM/yy")))
                .replace("{ddmmyyyy}", today.format(DateTimeFormatter.ofPattern("ddMMyyyy")))
                .replace("{ddmmyy}", today.format(DateTimeFormatter.ofPattern("ddMMyy")))
                .replace("{mm/dd/yyyy}", today.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")))
                .replace("{mm/dd/yy}", today.format(DateTimeFormatter.ofPattern("MM/dd/yy")))
                .replace("{mmddyyyy}", today.format(DateTimeFormatter.ofPattern("MMddyyyy")))
                .replace("{mmddyy}", today.format(DateTimeFormatter.ofPattern("MMddyy")))
                .replace("{yyyy/mm/dd}", today.format(DateTimeFormatter.ofPattern("yyyy/MM/dd")))
                .replace("{yy/mm/dd}", today.format(DateTimeFormatter.ofPattern("yy/MM/dd")))
                .replace("{yyyymmdd}", today.format(DateTimeFormatter.ofPattern("yyyyMMdd")))
                .replace("{yymmdd}", today.format(DateTimeFormatter.ofPattern("yyMMdd")));

        validateNoUnknownPlaceholders(formatted);
        return formatted;
    }

    public Long extractFirstUniqueValue(String pattern) {
        if (!hasText(pattern)) {
            return 1_000_000L;
        }
        Matcher matcher = UNIQUE_VALUE_PATTERN.matcher(pattern);
        if (!matcher.find()) {
            return 1_000_000L;
        }
        return Long.parseLong(matcher.group(1));
    }

    private String replaceUniqueValue(String pattern, Long value) {
        Matcher matcher = UNIQUE_VALUE_PATTERN.matcher(pattern);
        if (!matcher.find()) {
            return pattern;
        }
        return matcher.replaceFirst(Matcher.quoteReplacement(String.valueOf(value)));
    }

    private String randomToken() {
        return String.valueOf(TOKEN_MIN + secureRandom.nextInt(TOKEN_BOUND));
    }

    private void validateNoUnknownPlaceholders(String formatted) {
        if (formatted.contains("{") || formatted.contains("}")) {
            throw new BadRequestException("Number sequence pattern contains an unsupported placeholder");
        }
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
