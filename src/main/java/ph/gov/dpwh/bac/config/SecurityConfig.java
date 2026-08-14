package ph.gov.dpwh.bac.config;

import com.vaadin.flow.spring.security.VaadinWebSecurity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/**
 * Security configuration extending VaadinWebSecurity so that Vaadin's
 * CSRF, session fixation, and OIDC integration work correctly.
 *
 * Replace InMemoryUserDetailsManager with a database-backed implementation
 * (e.g., Spring Data JPA + BCrypt) for production. Integrate with SSO / LDAP
 * per your agency's IT policy.
 */
@EnableWebSecurity
@Configuration
public class SecurityConfig extends VaadinWebSecurity {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        super.configure(http);
        // Vaadin handles login redirect automatically; customize the login route here:
        setLoginView(http, "/login");
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // Sample users — replace with database-backed authentication in production
        UserDetails bacChair = User.builder()
            .username("m.santos")
            .password("{noop}password")   // Use BCryptPasswordEncoder in production
            .roles("BAC_CHAIR")
            .build();

        UserDetails bacMember1 = User.builder()
            .username("a.lim")
            .password("{noop}password")
            .roles("BAC_MEMBER")
            .build();

        UserDetails bacMember2 = User.builder()
            .username("p.cruz")
            .password("{noop}password")
            .roles("BAC_MEMBER")
            .build();

        UserDetails secretariat = User.builder()
            .username("j.reyes")
            .password("{noop}password")
            .roles("BAC_SECRETARIAT")
            .build();

        UserDetails hope = User.builder()
            .username("r.aquino")
            .password("{noop}password")
            .roles("HOPE")
            .build();

        UserDetails observer = User.builder()
            .username("coa.observer")
            .password("{noop}password")
            .roles("OBSERVER")
            .build();

        return new InMemoryUserDetailsManager(bacChair, bacMember1, bacMember2, secretariat, hope, observer);
    }
}
