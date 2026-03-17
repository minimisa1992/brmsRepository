package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.demo.service.CustomUserDetailsService;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	private final CustomUserDetailsService customUserDetailsService;
	private final PasswordEncoder passwordEncoder;

	public SecurityConfig(CustomUserDetailsService customUserDetailsService,
			PasswordEncoder passwordEncoder) {
		this.customUserDetailsService = customUserDetailsService;
		this.passwordEncoder = passwordEncoder;
	}

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http
				.authorizeHttpRequests(auth -> auth

						/* 静的ファイルは全員アクセス可 */
						.requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()

						/* ログイン・サインアップ・トップページは全員アクセス可 */
						.requestMatchers("/", "/login", "/signup").permitAll()

						/* 書籍一覧は全員閲覧可 */
						.requestMatchers("/booklist").permitAll()

						/* 書籍追加・編集・削除はログイン必須 */
						.requestMatchers("/booklist/add/**").authenticated()
						.requestMatchers("/booklist/edit/**").authenticated()
						.requestMatchers("/booklist/delete/**").authenticated()

						/* レビュー追加・編集・削除は USER or ADMIN */
						.requestMatchers("/booklist/reviewlist/add/**").hasAnyRole("USER", "ADMIN")
						.requestMatchers("/booklist/reviewlist/edit/**").hasAnyRole("USER", "ADMIN")
						.requestMatchers("/booklist/reviewlist/delete/**").hasAnyRole("USER", "ADMIN")

						/* お気に入り追加・削除 */
						.requestMatchers("/favorite/**").hasAnyRole("USER", "ADMIN")

						/* 管理者ダッシュボード */
						.requestMatchers("/admin/**").hasRole("ADMIN")

						/* その他はログイン必須 */
						.anyRequest().authenticated())

				.formLogin(login -> login
						.loginPage("/login") // ログイン画面
						.loginProcessingUrl("/login") // ★ フォームの action と一致
						.usernameParameter("loginId")
						.passwordParameter("password")
						.defaultSuccessUrl("/home", true)
						.failureUrl("/login?error") // ★ 失敗時に ?error を付ける
						.permitAll()

				)

				.logout(logout -> logout
						.logoutUrl("/logout")
						.logoutSuccessUrl("/login?logout")
						.invalidateHttpSession(true)
						.deleteCookies("JSESSIONID"))

				/* Ajax / fetch の POST を許可するため CSRF 無効化 */
				.csrf(csrf -> csrf.disable());

		return http.build();
	}
}