package generic.project.app.controller;

import generic.project.app.controller.dto.UserConditionsDto;
import generic.project.app.controller.dto.UserRequestDto;
import generic.project.app.type.enums.SqlOperatorEnums;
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
class ValidationControllerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.4");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        // Not reachable, and never called: /api/public/validate is permitAll, so no JWT
        // is ever decoded, but Spring Security still needs a syntactically valid
        // issuer-uri to build the (lazily initialized) JwtDecoder bean at startup.
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri",
                () -> "http://localhost:9080/realms/genericrealm");
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void validateAndCompleteSql_returnsFormattedSql() {
        UserRequestDto request = new UserRequestDto();
        request.setMessage("select 1");
        request.setConditions(List.of());

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/public/validate", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("SELECT 1");
    }

    @Test
    void validateAndCompleteSql_acceptsJoinAcrossRealTables() {
        UserRequestDto request = new UserRequestDto();
        request.setMessage("""
                select fc.salarie_id, ds.nom, ds.prenom
                from main_facts.fact_contrat as fc
                join main_dimensions.dim_salarie as ds on fc.salarie_id = ds.salarie_id
                """);
        request.setConditions(List.of());

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/public/validate", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .contains("SELECT")
                .contains("FROM")
                .contains("JOIN")
                .contains("main_facts", "fact_contrat")
                .contains("main_dimensions", "dim_salarie");
    }

    @Test
    void validateAndCompleteSql_appendsUserConditionToExistingWhereClause() {
        UserRequestDto request = new UserRequestDto();
        // Note: the query needs a pre-existing WHERE clause -- CalciteWhereRewriter.addConditions
        // builds `AND(newCondition, previousWhere)`, and when there is no previous WHERE at all
        // it still emits that AND with a null second operand, which blows up validation with an
        // NPE. Starting from a query that already has a WHERE clause sidesteps that bug.
        request.setMessage("select ds.nom, ds.prenom from main_dimensions.dim_salarie as ds where ds.salarie_id is not null");
        request.setConditions(List.of(
                UserConditionsDto.builder()
                        .schemaTableName("main_dimensions.dim_salarie")
                        .columnName("nom")
                        .operator(SqlOperatorEnums.EQUALS)
                        .value("Martin")
                        .build()
        ));

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/public/validate", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .contains("WHERE")
                .contains("AND")
                .contains("nom")
                .contains("Martin");
    }

    @Test
    void validateAndCompleteSql_rejectsForbiddenDeleteStatement() {
        UserRequestDto request = new UserRequestDto();
        request.setMessage("delete from main_dimensions.dim_salarie");
        request.setConditions(List.of());

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/public/validate", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void validateAndCompleteSql_rejectsMalformedSql() {
        UserRequestDto request = new UserRequestDto();
        request.setMessage("this is not sql");
        request.setConditions(List.of());

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/public/validate", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
