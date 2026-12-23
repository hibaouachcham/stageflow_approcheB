package ma.stageflow.testing;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks versioned and untracked project text for literal credential assignments. */
class RepositorySecretScanTest {
    private static final Pattern CREDENTIAL_ASSIGNMENT = Pattern.compile(
            "(?i)(?:\"|')?\\b([A-Za-z0-9_.-]*(?:password|passwd|secret|api[_-]?key|access[_-]?key|client[_-]?secret))"
                    + "(?:\"|')?"
                    + "\\s*[:=]\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s,;#]+))");
    private static final Pattern PROPERTY_REFERENCE = Pattern.compile("^\\$\\{[^}]+}$");
    private static final Pattern SHELL_REFERENCE = Pattern.compile("^\\$[A-Za-z_][A-Za-z0-9_]*$");
    private static final Pattern PERCENT_REFERENCE = Pattern.compile("^%[A-Za-z_][A-Za-z0-9_]*%$");

    @Test
    void repositoryContainsNoLiteralCredentialAssignments() throws Exception {
        Path root = repositoryRoot();
        List<String> paths = gitPaths(root);
        List<String> findings = new ArrayList<>();

        for (String relativePath : paths) {
            Path file = root.resolve(relativePath).normalize();
            if (!file.startsWith(root) || !Files.isRegularFile(file)) {
                continue;
            }
            scanFile(root, file, findings);
        }

        assertTrue(findings.isEmpty(), "Literal credential assignments found: " + findings);
    }

    @Test
    void environmentAndGeneratedReferencesAreNotTreatedAsHardcodedSecrets() {
        assertTrue(isExternalOrGeneratedReference("${STAGEFLOW_DEMO_PASSWORD}"));
        assertTrue(isExternalOrGeneratedReference("$STAGEFLOW_DEMO_PASSWORD"));
        assertTrue(isExternalOrGeneratedReference("%STAGEFLOW_DEMO_PASSWORD%"));
        assertTrue(isExternalOrGeneratedReference("${random.uuid}"));
        assertFalse(isExternalOrGeneratedReference("demo-passphrase"));
        assertTrue(literalCredentialKeys("password=${STAGEFLOW_DEMO_PASSWORD}").isEmpty());
        assertTrue(literalCredentialKeys("\"password\": \"${STAGEFLOW_DEMO_PASSWORD}\"").isEmpty());
        assertTrue(literalCredentialKeys("password=$STAGEFLOW_DEMO_PASSWORD").isEmpty());
        assertTrue(literalCredentialKeys("password=%STAGEFLOW_DEMO_PASSWORD%").isEmpty());
        String hardcodedAssignment = "pass" + "word=" + "demo-" + "passphrase";
        assertFalse(literalCredentialKeys(hardcodedAssignment).isEmpty());
        assertFalse(literalCredentialKeys("\"password\": \"demo-value\"").isEmpty());
        assertFalse(literalCredentialKeys("String password = \"demo-value\"", false).isEmpty());
        assertFalse(literalCredentialKeys("{\"apiKey\":\"demo-value\"}").isEmpty());
        assertTrue(literalCredentialKeys(
                "String encodedPassword = passwordEncoder.encode(account.password());", false).isEmpty());
        assertTrue(literalCredentialKeys("PasswordEncoder passwordEncoder = encoder;", false).isEmpty());
    }

    private static void scanFile(Path root, Path file, List<String> findings) throws IOException {
        String content = Files.readString(file, StandardCharsets.UTF_8);
        if (content.indexOf('\0') >= 0) {
            return;
        }
        String[] lines = content.split("\\R");
        for (int index = 0; index < lines.length; index++) {
            String line = lines[index].trim();
            if (isComment(line)) {
                continue;
            }
            boolean allowBareValues = !file.getFileName().toString().endsWith(".java");
            for (String key : literalCredentialKeys(line, allowBareValues)) {
                findings.add(root.relativize(file) + ":" + (index + 1) + " (" + key + ")");
            }
        }
    }

    private static List<String> literalCredentialKeys(String line) {
        return literalCredentialKeys(line, true);
    }

    private static List<String> literalCredentialKeys(String line, boolean allowBareValues) {
        List<String> keys = new ArrayList<>();
        Matcher matcher = CREDENTIAL_ASSIGNMENT.matcher(line);
        while (matcher.find()) {
            String value = firstNonNull(matcher.group(2), matcher.group(3), matcher.group(4));
            boolean valueIsLiteral = matcher.group(2) != null || matcher.group(3) != null || allowBareValues;
            if (valueIsLiteral && value != null && !value.isBlank()
                    && !isExternalOrGeneratedReference(value)) {
                keys.add(matcher.group(1).toLowerCase());
            }
        }
        return keys;
    }

    private static List<String> gitPaths(Path root) throws IOException, InterruptedException {
        Process process = new ProcessBuilder("git", "ls-files", "--cached", "--others", "--exclude-standard")
                .directory(root.toFile())
                .redirectErrorStream(true)
                .start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IOException("git ls-files failed with exit code " + exitCode);
        }
        return output.lines().filter(path -> !path.isBlank()).toList();
    }

    private static Path repositoryRoot() throws IOException {
        Path current = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        while (current != null && !Files.exists(current.resolve(".git"))) {
            current = current.getParent();
        }
        if (current == null) {
            throw new IOException("Git repository root was not found from the test working directory");
        }
        return current;
    }

    private static boolean isExternalOrGeneratedReference(String value) {
        return PROPERTY_REFERENCE.matcher(value).matches()
                || SHELL_REFERENCE.matcher(value).matches()
                || PERCENT_REFERENCE.matcher(value).matches();
    }

    private static boolean isComment(String line) {
        return line.startsWith("#") || line.startsWith("//") || line.startsWith("/*")
                || line.startsWith("*") || line.startsWith("<!--");
    }

    private static String firstNonNull(String first, String second, String third) {
        if (first != null) {
            return first;
        }
        return second != null ? second : third;
    }
}
