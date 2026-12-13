package com.byteone.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableMethodSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@ComponentScan(basePackages = { "com.afx.*", "com.afx.repository.*", "com.afx.config.*" })
public class WebSecurityConfig {

	@Autowired
	private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

	@Bean
	public JwtAuthenticationFilter jwtAuthenticationFilter() {
		return new JwtAuthenticationFilter();
	}

//	  @Bean
//	  
//	  @Override public UserDetailsService userDetailsService() { return
//	  super.userDetailsService(); }

//	  @Autowired public void configureGlobal(AuthenticationManagerBuilder auth)
//	  throws Exception { // configure AuthenticationManager so that it knows from where to load // user for matching credentials // Use BCryptPasswordEncoder
//	  auth.userDetailsService(jwtUserDetailsService).passwordEncoder(
//	  passwordEncoder()); }

//	@Bean
//	  public DaoAuthenticationProvider authenticationProvider() {
//	      DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
//	       
//	      authProvider.setUserDetailsService(jwtUserDetailsService);
//	      authProvider.setPasswordEncoder(passwordEncoder());
//	   
//	      return authProvider;
//	  }

	@Bean
	public RestTemplate restTemplate(RestTemplateBuilder builder) {
		// Do any additional configuration here
		return builder.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

//	@Bean
//	public AuthenticationManager authenticationManagerBean() throws Exception {
//		return super.authenticationManagerBean();
//	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
			throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}

//	@Override
//	protected void configure(HttpSecurity httpSecurity) throws Exception {

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
		// We don't need CSRF for this example

		httpSecurity.cors();
		httpSecurity.httpBasic().disable();

		httpSecurity.csrf().disable().authorizeRequests().requestMatchers("/Api/**").permitAll()
				.requestMatchers("/auth/**").permitAll()
//				.requestMatchers("/demographapi/**").permitAll()
//				.requestMatchers("/ckycapi/**").permitAll()
//				.requestMatchers("/bureauapi/**").permitAll()
//				.requestMatchers("/ruleengineapi/**").permitAll()
//				.requestMatchers("/finanalysisapi/**").permitAll()
//				.requestMatchers("/matchingapi/**").permitAll()
//				.requestMatchers("/externalutilityapi/**").permitAll()
//				.requestMatchers("/reportapi/**").permitAll()
//				.requestMatchers("/orchestratorapi/**").permitAll()
//				.requestMatchers("/enachapi/**").permitAll()
//				.requestMatchers("/signagreementapi/**").permitAll()
				// .antMatchers("/register/delete-photo/{id}").permitAll()
				// all other requests need to be authenticated
				.anyRequest().authenticated().and().
				// make sure we use stateless session; session won't be used to
				// store user's state.
				exceptionHandling().authenticationEntryPoint(jwtAuthenticationEntryPoint).and().sessionManagement()
				.sessionCreationPolicy(SessionCreationPolicy.STATELESS);

		// Add a filter to validate the tokens with every request
		// httpSecurity.addFilterBefore(jwtRequestFilter,
		// UsernamePasswordAuthenticationFilter.class);
		httpSecurity.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

		return httpSecurity.build();
	}

}
