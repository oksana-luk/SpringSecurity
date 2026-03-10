package com.example.demo.user;


import com.example.demo.jwt.LoginRequest;
import com.example.demo.jwt.LoginResponse;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

public class HelloControllerTest {
    private static HttpClient httpClient;
    private static Gson gson;

    @BeforeAll
    public static void beforeAll() {
        gson = createGson();
        httpClient = HttpClient.newHttpClient();
    }

    @Test
    public void shouldReturnToken() throws IOException, InterruptedException {
        URI url = URI.create("http://localhost:8080/signin");

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("password2");

        String requestBody = gson.toJson(loginRequest);
        HttpRequest request = HttpRequest.newBuilder()
                .header("Content-Type", "application/json")
                .uri(url)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        LoginResponse loginResponse = gson.fromJson(response.body(), LoginResponse.class);

        Assertions.assertEquals(200, response.statusCode());
        Assertions.assertNotNull(loginResponse.getJwtToken());
        ArrayList<String> expectedRoles = new ArrayList<>();
        expectedRoles.add("ROLE_ADMIN");
        Assertions.assertEquals(loginResponse.getRoles(), expectedRoles);
        Assertions.assertEquals(loginRequest.getUsername(), loginResponse.getUsername());
    }

    public static Gson createGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }
}
