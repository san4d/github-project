package xyz.sanfordtech.branch.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ProfileControllerIntegrationTest {

    @Autowired
    private MockMvc client;

    /**
     * Note: this test may fail if octocat's profile changes. Veryify test failures against data changes:
     * - https://api.github.com/users/octocat
     * - https://api.github.com/users/octocat/repos
     */
    @Test
    void providedScenario() throws Exception {
        client.perform(get("/profiles/octocat"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.user_name").value("octocat"))
            .andExpect(jsonPath("$.display_name").value("The Octocat"))
            .andExpect(jsonPath("$.avatar").value("https://avatars.githubusercontent.com/u/583231?v=4"))
            .andExpect(jsonPath("$.geo_location").value("San Francisco"))
            .andExpect(jsonPath("$.email").doesNotExist())
            .andExpect(jsonPath("$.url").value("https://api.github.com/users/octocat"))
            .andExpect(jsonPath("$.created_at").value("Tue, 25 Jan 2011 18:44:36 GMT"))
            .andExpect(jsonPath("$.repos[0].name").value("boysenberry-repo-1"))
            .andExpect(jsonPath("$.repos[0].url").value("https://api.github.com/repos/octocat/boysenberry-repo-1"))
            .andExpect(jsonPath("$.repos[1].name").value("git-consortium"))
            .andExpect(jsonPath("$.repos[1].url").value("https://api.github.com/repos/octocat/git-consortium"))
            .andExpect(jsonPath("$.repos[2].name").value("hello-worId"))
            .andExpect(jsonPath("$.repos[2].url").value("https://api.github.com/repos/octocat/hello-worId"))
            .andExpect(jsonPath("$.repos[3].name").value("Hello-World"))
            .andExpect(jsonPath("$.repos[3].url").value("https://api.github.com/repos/octocat/Hello-World"))
            .andExpect(jsonPath("$.repos[4].name").value("linguist"))
            .andExpect(jsonPath("$.repos[4].url").value("https://api.github.com/repos/octocat/linguist"))
            .andExpect(jsonPath("$.repos[5].name").value("octocat.github.io"))
            .andExpect(jsonPath("$.repos[5].url").value("https://api.github.com/repos/octocat/octocat.github.io"))
            .andExpect(jsonPath("$.repos[6].name").value("Spoon-Knife"))
            .andExpect(jsonPath("$.repos[6].url").value("https://api.github.com/repos/octocat/Spoon-Knife"))
            .andExpect(jsonPath("$.repos[7].name").value("test-repo1"))
            .andExpect(jsonPath("$.repos[7].url").value("https://api.github.com/repos/octocat/test-repo1"));
    }
}