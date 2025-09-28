package dev.kai.ecomgeek.util;

import lombok.extern.slf4j.Slf4j;

import java.text.MessageFormat;
import java.util.Objects;


@Slf4j
public final class MessageFormatUtil {

    // Private constructor to prevent instantiation
    private MessageFormatUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Format message with indexed placeholders {0}, {1}, {2}...
     *
     * @param template Message template with placeholders like "User {0} not found in {1}"
     * @param args Arguments to replace placeholders
     * @return Formatted message
     *
     * Example:
     * formatMessage("User {0} not found in {1}", 123, "IT")
     * Returns: "User 123 not found in IT"
     */
    public static String formatMessage(String template, Object... args) {
        if (template == null) {
            return null;
        }

        if (args == null || args.length == 0) {
            return template;
        }

        String result = template;
        for (int i = 0; i < args.length; i++) {
            String placeholder = "{" + i + "}";
            String value = Objects.toString(args[i], "null");
            result = result.replace(placeholder, value);
        }

        return result;
    }

    /**
     * Format message using Java's MessageFormat (more advanced patterns)
     *
     * @param pattern MessageFormat pattern
     * @param args Arguments for the pattern
     * @return Formatted message
     *
     * Example:
     * formatMessageAdvanced("User {0} has {1,number,#} items at {2,date,short}", "John", 5, new Date())
     * Returns: "User John has 5 items at 1/15/25"
     */
    public static String formatMessageAdvanced(String pattern, Object... args) {
        if (pattern == null) {
            return null;
        }

        if (args == null || args.length == 0) {
            return pattern;
        }

        try {
            return MessageFormat.format(pattern, args);
        } catch (Exception e) {
            log.warn("Failed to format message pattern: {}, args: {}", pattern, args, e);
            return pattern; // Fallback to original pattern
        }
    }

    /**
     * Format message with named placeholders using simple replacement
     *
     * @param template Template with named placeholders like "Hello ${name}, you have ${count} messages"
     * @param placeholders Key-value pairs for replacement
     * @return Formatted message
     *
     * Example:
     * formatNamedMessage("Hello ${name}, you have ${count} messages",
     *                   Map.of("name", "John", "count", 5))
     * Returns: "Hello John, you have 5 messages"
     */
    public static String formatNamedMessage(String template, java.util.Map<String, Object> placeholders) {
        if (template == null) {
            return null;
        }

        if (placeholders == null || placeholders.isEmpty()) {
            return template;
        }

        String result = template;
        for (java.util.Map.Entry<String, Object> entry : placeholders.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            String value = Objects.toString(entry.getValue(), "null");
            result = result.replace(placeholder, value);
        }

        return result;
    }

    /**
     * Check if template contains placeholders
     *
     * @param template Template to check
     * @return true if contains indexed placeholders {0}, {1}, etc.
     */
    public static boolean hasPlaceholders(String template) {
        if (template == null || template.isEmpty()) {
            return false;
        }

        return template.matches(".*\\{\\d+\\}.*");
    }

    /**
     * Check if template contains named placeholders
     *
     * @param template Template to check
     * @return true if contains named placeholders ${name}, etc.
     */
    public static boolean hasNamedPlaceholders(String template) {
        if (template == null || template.isEmpty()) {
            return false;
        }

        return template.matches(".*\\$\\{\\w+\\}.*");
    }

    /**
     * Safe format that never throws exception
     * Falls back to original template if formatting fails
     *
     * @param template Message template
     * @param args Arguments
     * @return Formatted message or original template if formatting fails
     */
    public static String safeFormat(String template, Object... args) {
        try {
            return formatMessage(template, args);
        } catch (Exception e) {
            log.warn("Failed to format message: {}, args: {}", template, args, e);
            return template != null ? template : "";
        }
    }
}
