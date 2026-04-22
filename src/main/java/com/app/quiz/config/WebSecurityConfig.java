package com.app.quiz.config;

import com.app.quiz.service.QuizUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class WebSecurityConfig {

	private final QuizUserDetailsService userDetailsService;

	public WebSecurityConfig(QuizUserDetailsService userDetailsService) {
		this.userDetailsService = userDetailsService;
	}

	// ✅ Password encoder
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// ✅ Modern AuthenticationManager (FIXED)
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	// ✅ Security configuration
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http
				.csrf(csrf -> csrf.disable()) // Optional (helps during testing)

				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/login", "/register").permitAll()
						.requestMatchers("/addQuiz", "/editQuiz/**", "/deleteQuiz/**").hasRole("ADMIN")
						.anyRequest().authenticated()
				)

				.userDetailsService(userDetailsService) // ✅ IMPORTANT

				.formLogin(form -> form
						.loginPage("/login")
						.loginProcessingUrl("/login")
						.defaultSuccessUrl("/home", true)
						.permitAll()
				)

				.logout(logout -> logout
						.logoutSuccessUrl("/login")
						.permitAll()
				);

		return http.build();
	}
}