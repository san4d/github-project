package xyz.sanfordtech.branch.github_adapter;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import net.datafaker.Faker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class GithubAdapterCacheTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
        .options(wireMockConfig().dynamicPort())
        .build();

    @Autowired
    private GithubAdapter adapter;

    @Autowired
    private CacheManager cacheManager;

    private final Faker faker = new Faker();

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("gh.adapter.base-url", wireMock::baseUrl);
    }

    @BeforeEach
    void setUp() {
        wireMock.resetAll();
        Cache cache = cacheManager.getCache("gh-profiles");
        if (cache != null) {
            cache.clear();
        }
    }

    @Test
    void lookupProfileShouldCacheResults() {
        // Arrange
        var username = faker.regexify("[a-zA-Z0-9]{20}");
        setupWireMockStubs(username);

        // Act
        var firstResult = adapter.lookupProfile(username);
        var secondResult = adapter.lookupProfile(username);

        // Assert
        wireMock.verify(1, getRequestedFor(urlEqualTo("/users/" + username)));
        wireMock.verify(1, getRequestedFor(urlEqualTo("/users/" + username + "/repos")));
        assertNotNull(firstResult);
        assertEquals(username, firstResult.userName());
        assertEquals(firstResult, secondResult);
    }

    @Test
    void lookupProfileSeparateUsernames() {
        // Arrange
        var username1 = faker.regexify("[a-zA-Z0-9]{20}");
        var username2 = faker.regexify("[a-zA-Z0-9]{30}");
        setupWireMockStubs(username1);
        setupWireMockStubs(username2);

        // Act
        adapter.lookupProfile(username1);
        adapter.lookupProfile(username1);
        adapter.lookupProfile(username2);
        adapter.lookupProfile(username2);

        // Assert
        wireMock.verify(1, getRequestedFor(urlEqualTo("/users/" + username1)));
        wireMock.verify(1, getRequestedFor(urlEqualTo("/users/" + username2)));
    }

    @Test
    void lookupProfileNotCacheWhenExceptionThrown() {
        // Arrange
        var username = faker.regexify("[a-zA-Z0-9]{20}");
        wireMock.stubFor(get(urlEqualTo("/users/" + username))
            .willReturn(aResponse().withStatus(404)));

        // Assert
        assertThrows(Exception.class, () -> adapter.lookupProfile(username));
        assertThrows(Exception.class, () -> adapter.lookupProfile(username));
        wireMock.verify(2, getRequestedFor(urlEqualTo("/users/" + username)));
    }

    private void setupWireMockStubs(String username) {
        var userJson = String.format("""
            {
                "login": "%s",
                "name": "Test User",
                "avatar_url": "https://avatars.githubusercontent.com/u/123",
                "location": "Test Location",
                "email": "test@example.com",
                "url": "https://api.github.com/users/%s",
                "created_at": "2011-01-25T18:44:36Z"
            }
            """, username, username);

        var reposJson = String.format("""
            [
                {
                    "name": "test-repo",
                    "url": "https://api.github.com/%s/test-repo"
                }
            ]
            """, username);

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
    }
}
