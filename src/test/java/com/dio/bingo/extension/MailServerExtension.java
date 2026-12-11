package com.dio.bingo.extension;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import org.junit.jupiter.api.extension.*;

public class MailServerExtension implements BeforeAllCallback, AfterAllCallback, ParameterResolver {

    private static final GreenMailExtension GREEN_MAIL = new GreenMailExtension(ServerSetupTest.SMTP)
            .withConfiguration(config -> config.withPort(2525))
            .withPerMethodLifecycle(false);

    @Override
    public void beforeAll(ExtensionContext context) {
        GREEN_MAIL.beforeAll(context);
    }

    @Override
    public void afterAll(ExtensionContext context) {
        GREEN_MAIL.afterAll(context);
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType() == com.icegreen.greenmail.store.MailFolder.class
                || parameterContext.getParameter().getType() == jakarta.mail.Session.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return GREEN_MAIL.resolveParameter(parameterContext, extensionContext);
    }
}