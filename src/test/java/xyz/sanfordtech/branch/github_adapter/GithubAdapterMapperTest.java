package xyz.sanfordtech.branch.github_adapter;

import net.datafaker.Faker;
import org.junit.jupiter.api.Test;

import xyz.sanfordtech.branch.github_adapter.responses.GhUserRepoResponse;
import xyz.sanfordtech.branch.github_adapter.responses.GhUserResponse;
import xyz.sanfordtech.branch.profile_api.dtos.ProfileDto;
import xyz.sanfordtech.branch.profile_api.dtos.ProfileDto.ProfileRepoDto;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

public class GithubAdapterMapperTest {

    private final Faker faker = new Faker();

    @Test
    void mapToProfileDtoWithAllFields() {
        // Arrange
        String userName = faker.regexify("[a-zA-Z0-9]{20}");
        String displayName = faker.name().fullName();
        String avatar = faker.internet().image();
        String location = faker.address().city();
        String email = faker.internet().emailAddress();
        String url = faker.internet().url();
        Instant createdAt = faker.date().past(365, java.util.concurrent.TimeUnit.DAYS).toInstant();

        var user = new GhUserResponse(
            userName,
            displayName,
            avatar,
            location,
            email,
            url,
            createdAt
        );

        String repo1Name = faker.lorem().word() + "-" + faker.lorem().word();
        String repo1Url = faker.internet().url() + "/" + userName + "/" + repo1Name;
        String repo2Name = faker.lorem().word() + "-" + faker.lorem().word();
        String repo2Url = faker.internet().url() + "/" + userName + "/" + repo2Name;

        var repos = new GhUserRepoResponse[] {
            new GhUserRepoResponse(repo1Name, repo1Url),
            new GhUserRepoResponse(repo2Name, repo2Url)
        };

        // Act
        ProfileDto result = GithubAdapter.mapToProfileDto(user, repos);

        // Assert
        assertEquals(userName, result.userName());
        assertEquals(displayName, result.displayName());
        assertEquals(avatar, result.avatar());
        assertEquals(location, result.geoLocation());
        assertEquals(email, result.email());
        assertEquals(url, result.url());
        assertEquals(createdAt, result.createdAt());
        assertEquals(2, result.repos().size());
        assertEquals(repo1Name, result.repos().get(0).name());
        assertEquals(repo1Url, result.repos().get(0).url());
        assertEquals(repo2Name, result.repos().get(1).name());
        assertEquals(repo2Url, result.repos().get(1).url());
    }

    @Test
    void mapToProfileDtoWithNullableFields() {
        // Arrange
        String userName = faker.regexify("[a-zA-Z0-9]{20}");
        String avatar = faker.internet().image();
        String url = faker.internet().url();
        Instant createdAt = faker.date().past(365, java.util.concurrent.TimeUnit.DAYS).toInstant();

        var user = new GhUserResponse(
            userName,
            null,
            avatar,
            null,
            null,
            url,
            createdAt
        );

        String repoName = faker.lorem().word() + "-" + faker.lorem().word();
        String repoUrl = faker.internet().url() + "/" + userName + "/" + repoName;

        var repos = new GhUserRepoResponse[] {
            new GhUserRepoResponse(repoName, repoUrl)
        };

        // Act
        ProfileDto result = GithubAdapter.mapToProfileDto(user, repos);

        // Assert
        assertEquals(userName, result.userName());
        assertNull(result.displayName());
        assertEquals(avatar, result.avatar());
        assertNull(result.geoLocation());
        assertNull(result.email());
        assertEquals(url, result.url());
        assertEquals(createdAt, result.createdAt());
        assertEquals(1, result.repos().size());
        assertEquals(repoName, result.repos().get(0).name());
        assertEquals(repoUrl, result.repos().get(0).url());
    }

    @Test
    void mapToProfileDtoWithEmptyRepoArray() {
        // Arrange
        String userName = faker.regexify("[a-zA-Z0-9]{20}");
        String displayName = faker.name().fullName();
        String avatar = faker.internet().image();
        String location = faker.address().city();
        String email = faker.internet().emailAddress();
        String url = faker.internet().url();
        Instant createdAt = faker.date().past(365, java.util.concurrent.TimeUnit.DAYS).toInstant();

        var user = new GhUserResponse(
            userName,
            displayName,
            avatar,
            location,
            email,
            url,
            createdAt
        );

        var repos = new GhUserRepoResponse[] {};

        // Act
        ProfileDto result = GithubAdapter.mapToProfileDto(user, repos);

        // Assert
        assertEquals(userName, result.userName());
        assertEquals(displayName, result.displayName());
        assertEquals(avatar, result.avatar());
        assertEquals(location, result.geoLocation());
        assertEquals(email, result.email());
        assertEquals(url, result.url());
        assertEquals(createdAt, result.createdAt());
        assertNotNull(result.repos());
        assertTrue(result.repos().isEmpty());
    }

    @Test
    void mapToProfileDtoWithMultipleRepos() {
        // Arrange
        String userName = faker.regexify("[a-zA-Z0-9]{20}");
        String displayName = faker.name().fullName();
        String avatar = faker.internet().image();
        String location = faker.address().city();
        String email = faker.internet().emailAddress();
        String url = faker.internet().url();
        Instant createdAt = faker.date().past(365, java.util.concurrent.TimeUnit.DAYS).toInstant();

        var user = new GhUserResponse(
            userName,
            displayName,
            avatar,
            location,
            email,
            url,
            createdAt
        );

        String repo1Name = faker.lorem().word() + "-" + faker.lorem().word();
        String repo1Url = faker.internet().url() + "/" + userName + "/" + repo1Name;
        String repo2Name = faker.lorem().word() + "-" + faker.lorem().word();
        String repo2Url = faker.internet().url() + "/" + userName + "/" + repo2Name;
        String repo3Name = faker.lorem().word() + "-" + faker.lorem().word();
        String repo3Url = faker.internet().url() + "/" + userName + "/" + repo3Name;
        String repo4Name = faker.lorem().word() + "-" + faker.lorem().word();
        String repo4Url = faker.internet().url() + "/" + userName + "/" + repo4Name;

        var repos = new GhUserRepoResponse[] {
            new GhUserRepoResponse(repo1Name, repo1Url),
            new GhUserRepoResponse(repo2Name, repo2Url),
            new GhUserRepoResponse(repo3Name, repo3Url),
            new GhUserRepoResponse(repo4Name, repo4Url)
        };

        // Act
        ProfileDto result = GithubAdapter.mapToProfileDto(user, repos);

        // Assert
        assertEquals(4, result.repos().size());
        assertEquals(repo1Name, result.repos().get(0).name());
        assertEquals(repo2Name, result.repos().get(1).name());
        assertEquals(repo3Name, result.repos().get(2).name());
        assertEquals(repo4Name, result.repos().get(3).name());
    }

    @Test
    void mapToProfileDtoReposMappedCorrectly() {
        // Arrange
        String userName = faker.regexify("[a-zA-Z0-9]{20}");
        String displayName = faker.name().fullName();
        String avatar = faker.internet().image();
        String url = faker.internet().url();
        Instant createdAt = faker.date().past(365, java.util.concurrent.TimeUnit.DAYS).toInstant();

        var user = new GhUserResponse(
            userName,
            displayName,
            avatar,
            null,
            null,
            url,
            createdAt
        );

        String repoName = faker.lorem().word() + "-" + faker.lorem().word();
        String repoUrl = faker.internet().url() + "/" + userName + "/" + repoName;

        var repos = new GhUserRepoResponse[] {
            new GhUserRepoResponse(repoName, repoUrl)
        };

        // Act
        ProfileDto result = GithubAdapter.mapToProfileDto(user, repos);

        // Assert
        ProfileRepoDto repoDto = result.repos().get(0);
        assertNotNull(repoDto);
        assertEquals(repoName, repoDto.name());
        assertEquals(repoUrl, repoDto.url());
    }
}
