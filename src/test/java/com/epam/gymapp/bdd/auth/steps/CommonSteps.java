package com.epam.gymapp.bdd.auth.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@AutoConfigureMockMvc(addFilters = false)
public class CommonSteps {
    @Autowired
    private MockMvc mockMvc;
    private MvcResult result;

    @When("I send a POST request to {string} with the body:")
    public void sendPostRequest(String endpoint, String requestBody) throws Exception {
        result = mockMvc.perform(post(endpoint)
                        .content(requestBody)
                        .contentType("application/json"))
                .andReturn();
    }

    @Then("I receive an HTTP response with status code {int}")
    public void receiveHttpResponseWithStatusCode(int statusCode) throws Exception {
        assertTrue(result.getResponse().getStatus() == statusCode);
    }

    @Then("the response body contains {string}")
    public void responseBodyContains(String expectedContent) throws Exception {
        assertTrue(result.getResponse().getContentAsString().contains(expectedContent));
    }
}
