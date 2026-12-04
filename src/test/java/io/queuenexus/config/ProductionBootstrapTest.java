package io.queuenexus.config;

import io.queuenexus.application.command.DemoBootstrap;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class ProductionBootstrapTest {
    @Test
    void productionCannotActivateDemoBootstrapEvenWithLocalProfile() {
        new ApplicationContextRunner().withUserConfiguration(DemoBootstrap.class)
                .withPropertyValues("spring.profiles.active=prod,local", "queuenexus.bootstrap.enabled=true")
                .run(context -> assertThat(context).doesNotHaveBean(DemoBootstrap.class));
    }
}
