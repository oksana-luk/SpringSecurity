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
    public void shouldReturnTokenBySigninForAdmin() throws IOException, InterruptedException {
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

    @Test
    public void shouldReturnTokenBySigninForUser() throws IOException, InterruptedException {
        URI url = URI.create("http://localhost:8080/signin");

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("user1");
        loginRequest.setPassword("password1");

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
        expectedRoles.add("ROLE_USER");
        Assertions.assertEquals(loginResponse.getRoles(), expectedRoles);
        Assertions.assertEquals(loginRequest.getUsername(), loginResponse.getUsername());
    }

    @Test
    public void shouldReturnHelloByHelloForAdmin() throws IOException, InterruptedException {
        LoginResponse loginResponse = signin("admin", "password2");
        String token = loginResponse.getJwtToken();
        URI url = URI.create("http://localhost:8080/hello");
        HttpRequest request = HttpRequest.newBuilder()
                .header("Authorization", "Bearer " + token)
                .uri(url)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        Assertions.assertEquals(200, response.statusCode());
        Assertions.assertEquals(response.body(), "hello");
    }

    @Test
    public void shouldReturnHelloByHelloForUser() throws IOException, InterruptedException {
        LoginResponse loginResponse = signin("user1", "password1");
        String token = loginResponse.getJwtToken();
        URI url = URI.create("http://localhost:8080/hello");
        HttpRequest request = HttpRequest.newBuilder()
                .header("Authorization", "Bearer " + token)
                .uri(url)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        Assertions.assertEquals(200, response.statusCode());
        Assertions.assertEquals(response.body(), "hello");
    }

    @Test
    public void shouldReturnHelloByUserEndpointForUser() throws IOException, InterruptedException {
        LoginResponse loginResponse = signin("user1", "password1");
        String token = loginResponse.getJwtToken();
        URI url = URI.create("http://localhost:8080/user");
        HttpRequest request = HttpRequest.newBuilder()
                .header("Authorization", "Bearer " + token)
                .uri(url)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        Assertions.assertEquals(200, response.statusCode());
        Assertions.assertEquals(response.body(), "Hello, User!");
    }

    @Test
    public void shouldReturn401ByUserEndpointForAdmin() throws IOException, InterruptedException {
        LoginResponse loginResponse = signin("admin", "password2");
        String token = loginResponse.getJwtToken();
        URI url = URI.create("http://localhost:8080/user");
        HttpRequest request = HttpRequest.newBuilder()
                .header("Authorization", "Bearer " + token)
                .uri(url)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        Assertions.assertEquals(401, response.statusCode());
    }

    @Test
    public void shouldReturnHelloByAdminEndpointForAdmin() throws IOException, InterruptedException {
        LoginResponse loginResponse = signin("admin", "password2");
        String token = loginResponse.getJwtToken();
        URI url = URI.create("http://localhost:8080/admin");
        HttpRequest request = HttpRequest.newBuilder()
                .header("Authorization", "Bearer " + token)
                .uri(url)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        Assertions.assertEquals(200, response.statusCode());
        Assertions.assertEquals(response.body(), "Hello, Admin!");
    }

    @Test
    public void shouldReturn401ByAdminEndpointForUser() throws IOException, InterruptedException {
        LoginResponse loginResponse = signin("user1", "password1");
        String token = loginResponse.getJwtToken();
        URI url = URI.create("http://localhost:8080/admin");
        HttpRequest request = HttpRequest.newBuilder()
                .header("Authorization", "Bearer " + token)
                .uri(url)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        Assertions.assertEquals(401, response.statusCode());
    }

    private static LoginResponse signin(String username, String password) throws IOException, InterruptedException {
        URI url = URI.create("http://localhost:8080/signin");

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(username);
        loginRequest.setPassword(password);

        String requestBody = gson.toJson(loginRequest);
        HttpRequest request = HttpRequest.newBuilder()
                .header("Content-Type", "application/json")
                .uri(url)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        LoginResponse loginResponse = gson.fromJson(response.body(), LoginResponse.class);
        return loginResponse;
    }


    public static Gson createGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }
}
