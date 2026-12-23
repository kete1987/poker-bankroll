package io.github.kete1987.pokerbankroll;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

/**
 * The stack, its backups, the development database and the tests use the same PostgreSQL major:
 * the tests must run on the version that is shipped, pg_dump cannot dump a newer server, and a new
 * major does not start on the data volume of the previous one.
 */
class PostgresVersionTests {

    private static final Path DEPLOY = Path.of("..", "deploy");
    private static final Pattern MAJOR = Pattern.compile(":(\\d+)(?=[.-]|$)");

    @Test
    void everyPostgresImageHasTheSameMajor() throws IOException {
        Map<String, String> majors = new LinkedHashMap<>();
        majors.put("Testcontainers", major(TestcontainersConfiguration.POSTGRES_IMAGE));
        majors.put("db", major(image("docker-compose.yml", "db")));
        majors.put("backup", major(image("docker-compose.yml", "backup")));
        majors.put("development db", major(image("docker-compose.dev.yml", "db")));

        assertThat(majors.values().stream().distinct())
                .as("PostgreSQL major of each image: %s", majors)
                .hasSize(1);
    }

    private static String image(String file, String service) throws IOException {
        Map<String, Map<String, Map<String, Object>>> compose =
                new Yaml().load(Files.readString(DEPLOY.resolve(file)));
        return (String) compose.get("services").get(service).get("image");
    }

    private static String major(String image) {
        Matcher matcher = MAJOR.matcher(image);
        assertThat(matcher.find()).as("%s names a PostgreSQL major", image).isTrue();
        return matcher.group(1);
    }
}
