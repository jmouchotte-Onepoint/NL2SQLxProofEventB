package generic.project.app.controller;

import generic.project.app.controller.dto.UserRequestDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class LlmControllerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.4");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri",
                () -> "http://localhost:9080/realms/genericrealm");
        // Deliberately unreachable: proves /generate degrades predictably (OllamaProcess
        // swallows the connection failure and returns the literal string "Error", which
        // then fails SQL validation) rather than requiring a live Ollama instance.
        registry.add("generic.llm.ollama-url", () -> "http://localhost:1");
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getSystemPrompt_buildsPromptFromRagMatchedSchema() {
        UserRequestDto request = new UserRequestDto();
        request.setMessage("Quel est le nom et le prenom du salarie associe a un contrat ?");

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/public/llm/prompt", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .contains("You are an expert SQL assistant")
                .contains("TABLE");
    }

    @Test
    void generateSql_fallsBackTo400WhenOllamaIsUnreachable() {
        UserRequestDto request = new UserRequestDto();
        request.setMessage("Quel est le nom et le prenom du salarie associe a un contrat ?");
        request.setConditions(List.of());

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/public/llm/generate", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
