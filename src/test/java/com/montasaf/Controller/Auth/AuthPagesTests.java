package com.montasaf.Controller.Auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.montasaf.Config.SecurityConfig;
import com.montasaf.Dto.Auth.RegisterForm;
import com.montasaf.Entity.User;
import com.montasaf.Enums.UserRole;
import com.montasaf.Repo.UserRepository;
import com.montasaf.Service.StudentFormException;
import com.montasaf.Service.User.InsertUserService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

// Renders the real templates through the real SecurityConfig. No database is needed.
@WebMvcTest({LoginController.class, RegisterController.class, AccessDeniedController.class})
@Import(SecurityConfig.class)
@ImportAutoConfiguration({SecurityAutoConfiguration.class, ServletWebSecurityAutoConfiguration.class})
class AuthPagesTests {

	@Autowired
	private WebApplicationContext context;

	// Replaces the JDBC lookup in SecurityConfig, so no DataSource is needed.
	@MockitoBean
	private UserDetailsService userDetailsService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@MockitoBean
	private UserRepository userRepository;

	@MockitoBean
	private InsertUserService insertUserService;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
	}

	@Test
	void loginPageShowsTheFormAndTheLoggedOutNavbar() throws Exception {
		String html = getHtml("/login");

		assertThat(html).contains("action=\"/login\"", "name=\"email\"", "name=\"password\"", "name=\"_csrf\"");
		assertThat(html).contains("Don't have an account?", "href=\"/register\"");
		assertThat(html).contains(">Log in</a>", ">Register</a>");
		assertThat(html).doesNotContain("Log out", "nav-link", "sec:");
		assertThat(html).doesNotContain("Invalid email or password.", "You have been logged out.", "Account created.");
	}

	@Test
	void loginPageShowsOneMessagePerParameter() throws Exception {
		assertThat(getHtml("/login?error")).contains("Invalid email or password.");
		assertThat(getHtml("/login?logout")).contains("You have been logged out.");
		assertThat(getHtml("/login?registered")).contains("Account created. Please log in.");
	}

	@Test
	void loginWithTheRightPasswordGoesHome() throws Exception {
		stubLogin("user@example.com", "password1");

		mockMvc.perform(post("/login").with(csrf()).param("email", "user@example.com").param("password", "password1"))
				.andExpect(redirectedUrl("/"))
				.andExpect(authenticated().withUsername("user@example.com").withRoles("USER"));
	}

	@Test
	void wrongPasswordAndUnknownEmailGetTheSameRedirect() throws Exception {
		stubLogin("user@example.com", "password1");
		when(userDetailsService.loadUserByUsername("nobody@example.com"))
				.thenThrow(new UsernameNotFoundException("nobody@example.com"));

		mockMvc.perform(post("/login").with(csrf()).param("email", "user@example.com").param("password", "wrong-password"))
				.andExpect(redirectedUrl("/login?error"))
				.andExpect(unauthenticated());
		mockMvc.perform(post("/login").with(csrf()).param("email", "nobody@example.com").param("password", "password1"))
				.andExpect(redirectedUrl("/login?error"))
				.andExpect(unauthenticated());
	}

	@Test
	void logoutIsAPostThatReturnsToTheLoginPage() throws Exception {
		mockMvc.perform(post("/logout").with(csrf()).with(user("user@example.com").roles("USER")))
				.andExpect(redirectedUrl("/login?logout"))
				.andExpect(unauthenticated());
	}

	@Test
	void loginWithoutCsrfTokenIsRejected() throws Exception {
		mockMvc.perform(post("/login").param("email", "a@example.com").param("password", "password1"))
				.andExpect(status().isForbidden());
	}

	@Test
	void registerSavesThroughInsertUserServiceAndRedirectsToLogin() throws Exception {
		mockMvc.perform(post("/register").with(csrf())
						.param("fullName", "Test User")
						.param("email", "Test.User@Example.com")
						.param("password", "password1")
						.param("confirmPassword", "password1"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login?registered"));

		ArgumentCaptor<RegisterForm> saved = ArgumentCaptor.forClass(RegisterForm.class);
		verify(insertUserService).registerUser(saved.capture());
		assertThat(saved.getValue().getFullName()).isEqualTo("Test User");
		assertThat(saved.getValue().getEmail()).isEqualTo("Test.User@Example.com");
		assertThat(saved.getValue().getPassword()).isEqualTo("password1");
	}

	@Test
	void mismatchedPasswordsShowAnErrorAndNeverRefillThePasswords() throws Exception {
		String html = mockMvc.perform(post("/register").with(csrf())
						.param("fullName", "Test User")
						.param("email", "test@example.com")
						.param("password", "secret-password-1")
						.param("confirmPassword", "secret-password-2"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		assertThat(html).contains("Passwords do not match.");
		assertThat(html).contains("value=\"Test User\"", "value=\"test@example.com\"");
		assertThat(html).doesNotContain("secret-password");
		verify(insertUserService, never()).registerUser(any());
	}

	@Test
	void registerValidatesRequiredFieldsEmailFormatAndPasswordLength() throws Exception {
		String html = mockMvc.perform(post("/register").with(csrf())
						.param("fullName", "")
						.param("email", "not-an-email")
						.param("password", "short")
						.param("confirmPassword", ""))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		assertThat(html).contains("Full name is required.", "Please enter a valid email address.",
				"Password must be at least 8 characters.", "Please confirm your password.");
		verify(insertUserService, never()).registerUser(any());
	}

	@Test
	void duplicateEmailShowsTheServiceErrorOnTheEmailField() throws Exception {
		when(insertUserService.registerUser(any()))
				.thenThrow(new StudentFormException("email", "A user with this email already exists."));

		String html = mockMvc.perform(post("/register").with(csrf())
						.param("fullName", "Test User")
						.param("email", "taken@example.com")
						.param("password", "password1")
						.param("confirmPassword", "password1"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		assertThat(html).contains("A user with this email already exists.", "value=\"taken@example.com\"");
		assertThat(html).doesNotContain("password1");
	}

	@Test
	void passwordLongerThanBcryptAllowsIsRejected() throws Exception {
		String password = "p".repeat(73);

		String html = mockMvc.perform(post("/register").with(csrf())
						.param("fullName", "Test User")
						.param("email", "test@example.com")
						.param("password", password)
						.param("confirmPassword", password))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		assertThat(html).contains("Password is too long.");
		verify(insertUserService, never()).registerUser(any());
	}

	@Test
	void loggedInUsersAreSentHomeFromLoginAndRegister() throws Exception {
		mockMvc.perform(get("/login").with(user("user@example.com").roles("USER")))
				.andExpect(redirectedUrl("/"));
		mockMvc.perform(get("/register").with(user("user@example.com").roles("USER")))
				.andExpect(redirectedUrl("/"));
		mockMvc.perform(post("/register").with(csrf()).with(user("user@example.com").roles("USER")))
				.andExpect(redirectedUrl("/"));
	}

	@Test
	void userOpeningUsersIsForwardedToAccessDenied() throws Exception {
		mockMvc.perform(get("/users").with(user("user@example.com").roles("USER")))
				.andExpect(status().isForbidden())
				.andExpect(forwardedUrl("/access-denied"));
	}

	@Test
	void anonymousVisitorOpeningUsersIsSentToLogin() throws Exception {
		mockMvc.perform(get("/users"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}

	@Test
	void accessDeniedPageShowsTheUserNameRoleAndLogoutForm() throws Exception {
		when(userRepository.findByEmailIgnoreCase("user@example.com"))
				.thenReturn(Optional.of(account("Sara Ahmed", UserRole.USER)));

		String html = mockMvc.perform(get("/access-denied").with(user("user@example.com").roles("USER")))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();

		assertThat(html).contains("You don't have permission to view this page.");
		assertThat(html).contains("Sara Ahmed", "badge-user", "action=\"/logout\"", "name=\"_csrf\"", "Log out");
		assertThat(html).doesNotContain(">Log in</a>", ">Register</a>", "sec:");
		// A USER sees only the sections SecurityConfig lets every logged-in user open.
		assertThat(html).contains(">Universities<", ">Majors<", ">Departments<", ">Opportunities<", ">Applications<");
		assertThat(html).doesNotContain(">Students<", ">Users<", ">Opportunity Majors<");
	}

	// The denied request is forwarded with its original method.
	@Test
	void accessDeniedPageAlsoAnswersPost() throws Exception {
		mockMvc.perform(post("/access-denied").with(csrf()).with(user("user@example.com").roles("USER")))
				.andExpect(status().isOk());
	}

	@Test
	void departmentAdminSeesOpportunityMajorsButNotSuperAdminLinks() throws Exception {
		when(userRepository.findByEmailIgnoreCase("admin@example.com"))
				.thenReturn(Optional.of(account("Dept Admin", UserRole.DEPARTMENT_ADMIN)));

		String html = mockMvc.perform(get("/access-denied").with(user("admin@example.com").roles("DEPARTMENT_ADMIN")))
				.andReturn().getResponse().getContentAsString();

		assertThat(html).contains(">Opportunity Majors<", ">Universities<", "badge-department");
		assertThat(html).doesNotContain(">Students<", ">Users<");
	}

	// SUPER_ADMIN only reaches the DEPARTMENT_ADMIN link through the role hierarchy.
	@Test
	void superAdminSeesEveryLink() throws Exception {
		when(userRepository.findByEmailIgnoreCase("super@example.com"))
				.thenReturn(Optional.of(account("Super Admin", UserRole.SUPER_ADMIN)));

		String html = mockMvc.perform(get("/access-denied").with(user("super@example.com").roles("SUPER_ADMIN")))
				.andReturn().getResponse().getContentAsString();

		assertThat(html).contains(">Students<", ">Universities<", ">Majors<", ">Departments<", ">Users<",
				">Opportunities<", ">Opportunity Majors<", ">Applications<", "badge-super");
	}

	private String getHtml(String url) throws Exception {
		return mockMvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
	}

	private void stubLogin(String email, String password) {
		when(userDetailsService.loadUserByUsername(email))
				.thenAnswer(invocation -> org.springframework.security.core.userdetails.User.withUsername(email)
						.password(passwordEncoder.encode(password)).roles("USER").build());
	}

	private User account(String fullName, UserRole role) {
		User user = new User();
		user.setFullName(fullName);
		user.setRole(role);
		return user;
	}

}
