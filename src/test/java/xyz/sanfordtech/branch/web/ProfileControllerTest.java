package xyz.sanfordtech.branch.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import xyz.sanfordtech.branch.profile_api.dtos.ProfileDto;
import xyz.sanfordtech.branch.profile_api.dtos.ProfileDto.ProfileRepoDto;
import xyz.sanfordtech.branch.profile_api.errors.ProfileNotFoundException;
import xyz.sanfordtech.branch.profile_api.errors.ProfileRateLimitReachedException;
import xyz.sanfordtech.branch.profile_service.ProfileService;
import xyz.sanfordtech.branch.web.profile.ProfileController;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import net.datafaker.Faker;


@WebMvcTest(ProfileController.class)
@Import(ExceptionHandlingAdvice.class)
public class ProfileControllerTest {
 
    @Autowired
    private MockMvc client;

    @MockitoBean
    ProfileService profileService;

    private final Faker faker = new Faker();

    @Test
    void providedScenario() throws Exception {
        // Arrange
        var username = "octocat";
        var createdAt = Instant.parse("2011-01-25T18:44:36Z");
        var displayName = "The Octocat";
        var avatar = "https://avatars.githubusercontent.com/u/583231?v=4";
        var geoLocation = "San Francisco";
        var email = (String) null;
        var url = "https://api.github.com/users/octocat";
        var repos = List.of(
            new ProfileRepoDto(
                "boysenberry-repo-1",
                "https://github.com/octocat/boysenberry-repo-1"
            ),
            new ProfileRepoDto(
                "git-consortium",
                "https://github.com/octocat/git-consortium"
            )
        );

        when(profileService.lookupProfile(username)).thenReturn(new ProfileDto(
            username,
            displayName,
            avatar,
            geoLocation,
            email,
            url,
            createdAt,
            repos
        ));

        // Assert
        client.perform(get("/profiles/octocat"))
            .andExpect(status().isOk())
            .andExpectAll(
                jsonPath("$.user_name").value(username),
                jsonPath("$.display_name").value(displayName),
                jsonPath("$.avatar").value(avatar),
                jsonPath("$.geo_location").value(geoLocation),
                jsonPath("$.email").value(email),
                jsonPath("$.url").value(url),
                jsonPath("$.created_at").value("Tue, 25 Jan 2011 18:44:36 GMT"),
                jsonPath("$.repos[0].name").value("boysenberry-repo-1"),
                jsonPath("$.repos[0].url").value("https://github.com/octocat/boysenberry-repo-1"),
                jsonPath("$.repos[1].name").value("git-consortium"),
                jsonPath("$.repos[1].url").value("https://github.com/octocat/git-consortium")
            );
        verify(profileService, times(1)).lookupProfile(username);
    }

    @Test
    void usernameTooLong() throws Exception {
        // Arrange
        var username = faker.regexify("[a-zA-Z0-9]{40}");

        // Assert
        client.perform(get(String.format("/profiles/%s", username)))
            .andExpect(status().isBadRequest());
        verify(profileService, never()).lookupProfile(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "octo_cat",
        "octo@cat",
        "octo.cat",
        "octo%20cat",
        "octo%23cat"
    })
    void usernameInvalidCharacters(String username) throws Exception {
        client.perform(get(String.format("/profiles/%s", username)))
            .andExpect(status().isBadRequest());
        verify(profileService, never()).lookupProfile(any());
    }

    @Test
    void usernameNotFound() throws Exception {
        // Arrange
        var username = faker.regexify("[a-zA-Z0-9]{30}");
        when(profileService.lookupProfile(username)).thenThrow(new ProfileNotFoundException(username));

        // Assert
        client.perform(get(String.format("/profiles/%s", username)))
            .andExpect(status().isNotFound());
        verify(profileService, times(1)).lookupProfile(username);
    }

    @Test
    void profileRateLimitReached() throws Exception {
        // Arrange
        var username = faker.regexify("[a-zA-Z0-9]{30}");
        when(profileService.lookupProfile(username)).thenThrow(new ProfileRateLimitReachedException());

        // Assert
        client.perform(get(String.format("/profiles/%s", username)))
            .andExpect(status().isTooManyRequests());
        verify(profileService, times(1)).lookupProfile(username);
    }
}
