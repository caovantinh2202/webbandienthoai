package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class IntegrationConfig {

    private static final Logger LOGGER = Logger.getLogger(IntegrationConfig.class.getName());
    private static final Properties PROPERTIES = loadProperties();

    private IntegrationConfig() {
    }

    public static String get(String key) {
        return PROPERTIES.getProperty(key, "").trim();
    }

    public static boolean has(String key) {
        return !get(key).isEmpty();
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream inputStream = openConfigStream()) {
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (IOException ex) {
            LOGGER.log(Level.WARNING, "Cannot load integration configuration", ex);
        }
        return properties;
    }

    private static InputStream openConfigStream() throws IOException {
        String[] classpathCandidates = {
            "../integrations.local.properties",
            "../integrations.example.properties",
            "integrations.local.properties",
            "integrations.example.properties",
            "WEB-INF/integrations.local.properties",
            "WEB-INF/integrations.example.properties"
        };

        ClassLoader classLoader = IntegrationConfig.class.getClassLoader();
        for (String candidate : classpathCandidates) {
            InputStream inputStream = classLoader.getResourceAsStream(candidate);
            if (inputStream != null) {
                return inputStream;
            }
        }

        try {
            Path classPath = Paths.get(IntegrationConfig.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path webInf = classPath.getParent();
            Path localConfig = webInf.resolve("integrations.local.properties");
            if (Files.exists(localConfig)) {
                return new FileInputStream(localConfig.toFile());
            }
            Path exampleConfig = webInf.resolve("integrations.example.properties");
            if (Files.exists(exampleConfig)) {
                return new FileInputStream(exampleConfig.toFile());
            }
        } catch (URISyntaxException ex) {
            LOGGER.log(Level.WARNING, "Cannot resolve integration configuration path", ex);
        }

        Path localConfig = Paths.get("web", "WEB-INF", "integrations.local.properties");
        if (Files.exists(localConfig)) {
            return new FileInputStream(localConfig.toFile());
        }
        Path exampleConfig = Paths.get("web", "WEB-INF", "integrations.example.properties");
        if (Files.exists(exampleConfig)) {
            return new FileInputStream(exampleConfig.toFile());
        }
        return null;
    }
}
