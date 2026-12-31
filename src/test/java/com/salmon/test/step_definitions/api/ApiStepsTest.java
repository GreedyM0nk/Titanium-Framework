package com.salmon.test.step_definitions.api;

import com.sun.net.httpserver.HttpServer;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class ApiStepsTest {
    private HttpServer server;
    private String previousApiUrl;

    @BeforeMethod
    public void startLocalApi() throws IOException {
        previousApiUrl = System.getProperty("api.url");
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/colors", exchange -> {
            byte[] body = "{\"colors\":[{\"name\":\"red\"}]}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (java.io.OutputStream responseBody = exchange.getResponseBody()) {
                responseBody.write(body);
            }
        });
        server.start();
        System.setProperty("api.url", "http://127.0.0.1:" + server.getAddress().getPort());
    }

    @AfterMethod(alwaysRun = true)
    public void stopLocalApi() {
        if (server != null) {
            server.stop(0);
        }
        if (previousApiUrl == null) {
            System.clearProperty("api.url");
        } else {
            System.setProperty("api.url", previousApiUrl);
        }
    }

    @Test
    public void apiStepsExerciseRestAssuredAgainstLocalTestService() {
        ApiSteps steps = new ApiSteps();
        steps.iPerformGETRequestForEndpoint("/colors");
        steps.iGetAHttpStatusCode(200);
        steps.theColourCollectionsContainsColourName();
    }
}
