package org.delcom.ifs25040springbootabsensi.framework;

import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.github.mvysny.kaributesting.v10.Routes;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.KeyPressEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import org.delcom.ifs25040springbootabsensi.framework.auth.SessionManager;
import org.delcom.ifs25040springbootabsensi.framework.view.DashboardView;
import org.delcom.ifs25040springbootabsensi.framework.view.LoginView;
import org.delcom.ifs25040springbootabsensi.framework.view.ProfileView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static com.github.mvysny.kaributesting.v10.LocatorJ.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class AbsensiKaribuUiTest {

    @Autowired
    private ApplicationContext ctx;

    @BeforeEach
    void setupVaadin() {
        Routes routes = new Routes().autoDiscoverViews("org.delcom.ifs25040springbootabsensi.framework.view");
        MockVaadin.setup(UI::new, new com.vaadin.flow.spring.SpringServlet(ctx, true));
        routes.register(VaadinService.getCurrent().getContext());
    }

    @AfterEach
    void tearDownVaadin() {
        SessionManager.logout();
        MockVaadin.tearDown();
    }

    @Test
    void testUnauthenticatedRedirectAndLoginFlow() {
        // Navigating to / without login must forward to /login
        UI.getCurrent().navigate("");
        assertNotNull(_get(LoginView.class));

        // Direct access to /profile must redirect to login when unauthenticated.
        UI.getCurrent().navigate(ProfileView.ROUTE_PATH);
        assertNotNull(_get(LoginView.class));

        // Fill login form using official IDs
        _setValue(_get(TextField.class, spec -> spec.withId("login-username")), "admin");
        PasswordField passwordField = _get(PasswordField.class, spec -> spec.withId("login-password"));
        _setValue(passwordField, "test-root-password-25");
        ComponentUtil.fireEvent(passwordField, new KeyPressEvent(passwordField, "Enter"));

        // Verify redirected to DashboardView
        assertTrue(SessionManager.isLoggedIn());
        assertTrue(SessionManager.isAdmin());
        assertNotNull(_get(DashboardView.class));

        // The explicit /profile path must resolve after authentication.
        UI.getCurrent().navigate(ProfileView.ROUTE_PATH);
        assertNotNull(_get(ProfileView.class));
    }
}
