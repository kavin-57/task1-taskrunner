package com.example.taskrunner.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** Runs a command through the platform shell, with a time limit and an output cap. */
public final class CommandRunner {

    private static final int MAX_OUTPUT_BYTES = 64 * 1024;

    private CommandRunner() {
    }

    /** Returns "ExitCode: n" followed by the command's combined stdout and stderr. */
    public static String run(String command, Duration timeout) {
        boolean isWindows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");
        ProcessBuilder builder = isWindows
                ? new ProcessBuilder("cmd.exe", "/c", command)
                : new ProcessBuilder("sh", "-c", command);

        Path log = null;
        try {
            // Output goes to a file so that waiting can't block on an unread pipe.
            log = Files.createTempFile("taskrunner-", ".log");
            builder.redirectErrorStream(true).redirectOutput(log.toFile());

            Process process = builder.start();
            process.getOutputStream().close(); // no input, so prompts (cmd's "date") can't hang

            if (!process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly().waitFor();
                return result(-1, readCapped(log) + "Timed out after " + timeout.toSeconds() + " seconds.");
            }
            return result(process.exitValue(), readCapped(log));
        } catch (IOException e) {
            return result(-1, "Failed to run command: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return result(-1, "Command execution was interrupted.");
        } finally {
            if (log != null) {
                log.toFile().delete();
            }
        }
    }

    private static String readCapped(Path log) throws IOException {
        try (InputStream in = Files.newInputStream(log)) {
            return new String(in.readNBytes(MAX_OUTPUT_BYTES), StandardCharsets.UTF_8);
        }
    }

    private static String result(int exitCode, String output) {
        return "ExitCode: " + exitCode + System.lineSeparator() + output;
    }
}
