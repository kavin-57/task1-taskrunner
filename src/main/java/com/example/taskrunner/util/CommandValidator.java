package com.example.taskrunner.util;

import java.util.Locale;
import java.util.Set;

/**
 * Decides which task commands may be stored and run.
 *
 * <p>Commands run through a shell on the host, so this is an allowlist: the
 * first word must be a known read-only command, and characters that could
 * chain, redirect, substitute or expand into something else are rejected.
 * It is still not a sandbox -- the command runs with this process's privileges.
 */
public final class CommandValidator {

    private static final Set<String> ALLOWED_COMMANDS = Set.of(
            "echo", "date", "whoami", "hostname", "pwd", "ls", "dir", "ver", "uname", "sleep"
    );

    // Covers both sh and cmd.exe: & | ; chain, < > redirect, ` $ ( ) { } substitute,
    // % expands variables on Windows, ^ is cmd's escape character.
    private static final String FORBIDDEN_CHARACTERS = "&|;<>`$(){}%^";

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

        for (char c : command.toCharArray()) {
            if (Character.isISOControl(c) && c != '\t') {
                return "Command must be a single line without control characters.";
            }
            if (FORBIDDEN_CHARACTERS.indexOf(c) >= 0) {
                return "Command contains a disallowed character: \"" + c + "\".";
            }
        }

        String firstWord = command.trim().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
        if (!ALLOWED_COMMANDS.contains(firstWord)) {
            return "Command must start with one of: "
                    + String.join(", ", ALLOWED_COMMANDS.stream().sorted().toList()) + ".";
        }

        return null;
    }
}
