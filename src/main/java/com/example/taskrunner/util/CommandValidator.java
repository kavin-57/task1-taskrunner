package com.example.taskrunner.util;

import java.util.Set;

/**
 * A lightweight safety check on task commands.
 *
 * <p>This is NOT a sandbox or a security boundary -- an accepted command still
 * runs with whatever privileges this process has. It simply refuses to
 * store/run commands that are obviously destructive, or that try to hide a
 * second command inside the first one via command substitution.
 */
public final class CommandValidator {

    private static final Set<String> DANGEROUS_FIRST_WORDS = Set.of(
            "rm", "sudo", "shutdown", "reboot", "halt", "poweroff",
            "mkfs", "dd", "format", "del", "rmdir", "kill", "pkill",
            "taskkill", "chmod", "chown", "init", "systemctl", "passwd"
    );

    private CommandValidator() {
    }

    public static boolean isValid(String command) {
        return getViolation(command) == null;
    }

    /**
     * Returns a human-readable reason the command is rejected, or null if it's allowed.
     */
    public static String getViolation(String command) {
        if (command == null || command.isBlank()) {
            return "Command must not be empty.";
        }

        String trimmed = command.trim();
        String firstWord = trimmed.split("\\s+", 2)[0].toLowerCase();
        if (DANGEROUS_FIRST_WORDS.contains(firstWord)) {
            return "Command starts with a disallowed operation: \"" + firstWord + "\".";
        }

        String lower = trimmed.toLowerCase();
        if (lower.contains(":(){") ) {
            return "Command matches a known fork-bomb pattern.";
        }
        if (trimmed.contains("`") || trimmed.contains("$(")) {
            return "Command uses command substitution (` or $(...)), which is not allowed.";
        }

        return null;
    }
}
