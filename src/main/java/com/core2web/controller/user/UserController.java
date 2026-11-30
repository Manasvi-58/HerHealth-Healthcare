
package com.core2web.controller.user;

import com.core2web.dao.user.UserDao;
import com.core2web.model.user.UserDB;
import com.core2web.model.user.UserSession;

public class UserController {
    private final UserDao dao = new UserDao();

    public void saveData(String FullName, String Email, String PhoneNo, String userID, String role, String password) {
        UserDB userdb = new UserDB(FullName, Email, PhoneNo, userID, role);
        dao.saveUser(Email, role, FullName);
    }

    public static String getLoggedInEmail() {
        return UserSession.getLoggedInEmail();
    }

    public String getLoggedInRole() {
        return UserSession.getRole();
    }

    public String getRoleByEmail(String email) {
        return dao.getRoleByEmail(email);
    }
}
