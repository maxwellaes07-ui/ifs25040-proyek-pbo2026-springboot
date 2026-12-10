package org.delcom.ifs25040springbootabsensi.framework.auth;

import com.vaadin.flow.server.VaadinSession;
import org.delcom.ifs25040springbootabsensi.domain.entity.Role;
import org.delcom.ifs25040springbootabsensi.domain.entity.User;

public final class SessionManager {
    private static final String KEY = "CURRENT_USER";

    private SessionManager() {}

    public static void setCurrentUser(User user) {
        VaadinSession.getCurrent().setAttribute(KEY, user);
    }

    public static User getCurrentUser() {
        VaadinSession session = VaadinSession.getCurrent();
        return session != null ? (User) session.getAttribute(KEY) : null;
    }

    public static boolean isLoggedIn() {
        return getCurrentUser() != null;
    }

    public static boolean isAdmin() {
        User u = getCurrentUser();
        return u != null && u.getRole() == Role.ADMIN;
    }

    public static void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) {
            session.setAttribute(KEY, null);
        }
    }
}
