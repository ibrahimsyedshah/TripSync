package au.edu.sydney.elec5619.tripsync;

import static org.assertj.core.api.Assertions.assertThat;

import au.edu.sydney.elec5619.tripsync.config.CorsConfig;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

class ConfigTest {

    private final CorsConfig corsConfig = new CorsConfig();

    @Test
    void corsConfigurerBean_createsWebMvcConfigurer() {
        WebMvcConfigurer configurer = corsConfig.corsConfigurer();
        assertThat(configurer).isNotNull();

        CorsRegistry registry = new CorsRegistry();
        configurer.addCorsMappings(registry);
        assertThat(registry).isNotNull();
    }

    @Test
    void passwordEncoderBean_createsBCryptPasswordEncoder() {
        BCryptPasswordEncoder encoder = corsConfig.passwordEncoder();
        assertThat(encoder).isNotNull();

        String raw = "password123";
        String encoded = encoder.encode(raw);
        assertThat(encoder.matches(raw, encoded)).isTrue();
    }
}
