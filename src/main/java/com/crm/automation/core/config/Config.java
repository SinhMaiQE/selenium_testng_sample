package com.crm.automation.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Layered configuration. A key is resolved from the first source that defines it:
 * <ol>
 *   <li>JVM system property ({@code -Dbrowser=firefox})</li>
 *   <li>Environment variable, key upper-cased with dots as underscores ({@code BROWSER}, {@code USER_ADMIN_PASSWORD})</li>
 *   <li>{@code config/env/<env>.properties} where {@code env} comes from the same lookup (default {@code qa})</li>
 *   <li>{@code config/default.properties}</li>
 * </ol>
 * This lets CI switch browser, environment or inject secrets without editing files.
 */
public final class Config {

    private static final String DEFAULT_FILE = "config/default.properties";
    private static final String ENV_FILE_PATTERN = "config/env/%s.properties";
    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^}]+)}");

    private static final Properties FILE_PROPS = load();

    private Config() {
    }

    // ------------------------------------------------------------------ generic lookup

    public static Optional<String> find(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(toEnvKey(key));
        }
        if (isBlank(value)) {
            value = FILE_PROPS.getProperty(key);
        }
        return isBlank(value) ? Optional.empty() : Optional.of(value.trim());
    }

    public static String get(String key) {
        return find(key).orElseThrow(() -> new IllegalStateException(
                "Missing config key '" + key + "' (set it in config/*.properties, -D" + key
                        + " or env " + toEnvKey(key) + ")"));
    }

    public static String get(String key, String defaultValue) {
        return find(key).orElse(defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        return find(key).map(Integer::parseInt).orElse(defaultValue);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return find(key).map(Boolean::parseBoolean).orElse(defaultValue);
    }

    public static Duration getSeconds(String key, int defaultSeconds) {
        return Duration.ofSeconds(getInt(key, defaultSeconds));
    }

    /** Replaces {@code ${key}} placeholders with config values, e.g. inside test data files. */
    public static String resolve(String template) {
        if (template == null || !template.contains("${")) {
            return template;
        }
        Matcher m = PLACEHOLDER.matcher(template);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(get(m.group(1))));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    // ------------------------------------------------------------------ typed framework settings

    public static String env() {
        return get("env", "qa");
    }

    public static String baseUrl() {
        String url = get("base.url");
        return url.endsWith("/") ? url : url + "/";
    }

    public static String browser() {
        return get("browser", "chrome");
    }

    public static boolean headless() {
        return getBoolean("headless", false);
    }

    public static Optional<String> gridUrl() {
        return find("grid.url");
    }

    public static String windowSize() {
        return get("window.size", "1920x1080");
    }

    public static Duration explicitWait() {
        return getSeconds("explicit.wait", 15);
    }

    /** Timeout for negative / "is it there?" checks, kept short so they don't slow the suite. */
    public static Duration shortWait() {
        return getSeconds("short.wait", 3);
    }

    public static Duration pageLoadTimeout() {
        return getSeconds("page.load.timeout", 30);
    }

    public static int retryCount() {
        return getInt("retry.count", 1);
    }

    public static boolean screenshotOnFail() {
        return getBoolean("screenshot.on.fail", true);
    }

    public static boolean videoOnFail() {
        return getBoolean("video.on.fail", false);
    }

    // ------------------------------------------------------------------ loading

    private static Properties load() {
        Properties props = new Properties();
        loadInto(props, DEFAULT_FILE, true);

        String env = System.getProperty("env");
        if (isBlank(env)) env = System.getenv("ENV");
        if (isBlank(env)) env = props.getProperty("env", "qa");
        props.setProperty("env", env.trim());

        loadInto(props, String.format(ENV_FILE_PATTERN, env.trim()), true);
        return props;
    }

    private static void loadInto(Properties target, String resource, boolean required) {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                if (required) {
                    throw new IllegalStateException("Config file not found on classpath: " + resource);
                }
                return;
            }
            target.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config file: " + resource, e);
        }
    }

    private static String toEnvKey(String key) {
        return key.toUpperCase().replace('.', '_').replace('-', '_');
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
