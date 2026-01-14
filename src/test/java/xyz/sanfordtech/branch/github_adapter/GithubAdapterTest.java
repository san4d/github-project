package xyz.sanfordtech.branch.github_adapter;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import net.datafaker.Faker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import xyz.sanfordtech.branch.profile_api.errors.ProfileNotFoundException;
import xyz.sanfordtech.branch.profile_api.errors.ProfileRateLimitReachedException;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.*;

public class GithubAdapterTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
        .options(wireMockConfig().dynamicPort())
        .build();

    private GithubAdapter adapter;

    private final Faker faker = new Faker();

    @BeforeEach
    void setUp() {
        wireMock.resetAll();

        var mapper = JsonMapper.builder()
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

        var converter = new JacksonJsonHttpMessageConverter(mapper);

        RestClient restClient = RestClient.builder()
            .baseUrl(wireMock.baseUrl())
            .configureMessageConverters(converters -> {
                converters.addCustomConverter(converter);
            })
            .build();
        adapter = new GithubAdapter(restClient);
    }

    @Test
    void lookupProfileUserNotFound() {
        // Arrange
        var username = faker.regexify("[a-zA-Z0-9]{20}");
        wireMock.stubFor(get(urlEqualTo("/users/" + username))
            .willReturn(aResponse().withStatus(404)));

        // Assert
        assertThrows(
            ProfileNotFoundException.class,
            () -> adapter.lookupProfile(username)
        );
        wireMock.verify(1, getRequestedFor(urlEqualTo("/users/" + username)));
        wireMock.verify(0, getRequestedFor(urlMatching("/users/.*/repos")));
    }

    @ParameterizedTest
    @ValueSource(ints = { 403, 429 })
    void lookupProfileUsernameRateLimitReached(int ghResponseCode) {
        // Arrange
        var username = faker.regexify("[a-zA-Z0-9]{20}");
        wireMock.stubFor(get(urlEqualTo("/users/" + username))
            .willReturn(aResponse().withStatus(403)));

        // Assert
        assertThrows(
            ProfileRateLimitReachedException.class, 
            () -> adapter.lookupProfile(username)
        );

        wireMock.verify(getRequestedFor(urlEqualTo("/users/" + username)));
        wireMock.verify(0, getRequestedFor(urlEqualTo("/users/" + username + "/repos")));
    }

    @Test
    void lookupProfileSuccessfulResponse() {
        // Arrange
        var username = "octocat";
        var userJson = """
            {
                "login": "octocat",
                "name": "The Octocat",
                "avatar_url": "https://avatars.githubusercontent.com/u/583231",
                "location": "San Francisco",
                "email": "octocat@github.com",
                "url": "https://api.github.com/users/octocat",
                "created_at": "2011-01-25T18:44:36Z"
            }
            """;

        var reposJson = """
            [
                {
                    "name": "Hello-World",
                    "url": "https://api.github.com/repos/octocat/Hello-World"
                }
            ]
            """;

        wireMock.stubFor(get(urlEqualTo("/users/" + username))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(userJson)));

        wireMock.stubFor(get(urlEqualTo("/users/" + username + "/repos"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(reposJson)));

        // Act
        var result = adapter.lookupProfile(username);

        // Assert
        assertNotNull(result);
        assertEquals("octocat", result.userName());
        assertEquals("The Octocat", result.displayName());
        assertEquals("San Francisco", result.geoLocation());
        assertEquals("octocat@github.com", result.email());
        assertEquals(1, result.repos().size());
        assertEquals("Hello-World", result.repos().get(0).name());
        assertEquals("https://api.github.com/repos/octocat/Hello-World", result.repos().get(0).url());

        // Verify both endpoints were called exactly once
        wireMock.verify(1, getRequestedFor(urlEqualTo("/users/" + username)));
        wireMock.verify(1, getRequestedFor(urlEqualTo("/users/" + username + "/repos")));
    }

    @ParameterizedTest
    @ValueSource(ints = { 403, 429 })
    void fetchReposRateLimitReached(int ghStatus) {
        // Arrange
        var username = faker.regexify("[a-zA-Z0-9]{20}");
        var userJson = """
            {
                "login": "testuser403",
                "name": "Test User",
                "avatar_url": "https://avatars.githubusercontent.com/u/456",
                "location": "Test City",
                "email": "test@example.com",
                "url": "https://api.github.com/users/testuser403",
                "created_at": "2011-01-25T18:44:36Z"
            }
            """;

        wireMock.stubFor(get(urlEqualTo("/users/" + username))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(userJson)));

        wireMock.stubFor(get(urlEqualTo("/users/" + username + "/repos"))
            .willReturn(aResponse().withStatus(ghStatus)));

        // Act & Assert
        assertThrows(ProfileRateLimitReachedException.class, () -> adapter.lookupProfile(username));

        // Verify both endpoints were called
        wireMock.verify(getRequestedFor(urlEqualTo("/users/" + username)));
        wireMock.verify(getRequestedFor(urlEqualTo("/users/" + username + "/repos")));
    }
}
