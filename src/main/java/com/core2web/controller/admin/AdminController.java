package com.core2web.controller.admin;

import com.core2web.dao.admindao.AdminDao;
import com.core2web.model.admin.AdminDB;

public class AdminController {

    AdminDao dao = new AdminDao();

    public void saveData(String fullName, String email, String phoneNo) {
        AdminDB admindb = new AdminDB(fullName, email, phoneNo);
        dao.dataSave(admindb);
    }

    // ✅ NEW
    public boolean verifyAdmin(String email) {
        return dao.isAdminExists(email);
    }
}
    
