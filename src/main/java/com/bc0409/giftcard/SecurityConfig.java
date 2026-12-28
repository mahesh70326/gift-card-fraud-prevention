package com.bc0409.giftcard;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
@Configuration public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
 @Bean UserDetailsService admins(@Value("${app.admin.user}") String user,@Value("${app.admin.password}") String password,PasswordEncoder encoder){return new InMemoryUserDetailsManager(User.withUsername(user).password(encoder.encode(password)).roles("ADMIN").build());}
 @Bean SecurityFilterChain chain(HttpSecurity http,RequestThrottle throttle) throws Exception {return http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a.requestMatchers(HttpMethod.POST,"/api/cards/balance","/api/cards/redeem").permitAll().requestMatchers("/api/admin/**","/api/cards/create").hasRole("ADMIN").anyRequest().denyAll()).httpBasic(org.springframework.security.config.Customizer.withDefaults()).addFilterBefore(throttle,org.springframework.security.web.authentication.www.BasicAuthenticationFilter.class).build();}
}
