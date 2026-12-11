package com.dio.bingo.extension;

import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.extension.*;

import java.io.IOException;

public class WebServerExtension implements BeforeAllCallback, AfterAllCallback, BeforeEachCallback, ParameterResolver {

    private static MockWebServer mockWebServer;

    @Override
    public void beforeAll(ExtensionContext context) {
        mockWebServer = new MockWebServer();
        try {
            mockWebServer.start();
        } catch (IOException e) {
            throw new RuntimeException("Failed to start MockWebServer", e);
        }
    }

    @Override
    public void afterAll(ExtensionContext context) {
        if (mockWebServer != null) {
            try {
                mockWebServer.shutdown();
            } catch (IOException e) {
                throw new RuntimeException("Failed to shutdown MockWebServer", e);
            }
        }
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        if (mockWebServer != null) {
            mockWebServer.takeRequest(); // Clear any pending requests
        }
    }

    public static String getBaseUrl() {
        if (mockWebServer == null) {
            throw new IllegalStateException("MockWebServer not started");
        }
        return mockWebServer.url("/").toString();
    }

    public static MockWebServer getMockWebServer() {
        return mockWebServer;
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType() == MockWebServer.class
                || parameterContext.getParameter().getType() == String.class
                        && parameterContext.getParameter().isAnnotationPresent(MockWebServerUrl.class);
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        if (parameterContext.getParameter().getType() == MockWebServer.class) {
            return mockWebServer;
        }
        if (parameterContext.getParameter().getType() == String.class) {
            return getBaseUrl();
        }
        return null;
    }
}