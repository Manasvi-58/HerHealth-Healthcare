package com.core2web.controller.patient;
import java.util.List;

import com.core2web.dao.patientdao.TimelineDao;
import com.core2web.model.patient.TimelineEventDB;

public class TimelineController {

    private final TimelineDao timelineDao = new TimelineDao();

    // ============ SAVE ============
    public boolean saveEvent(TimelineEventDB event) {
        if (event == null) {
            System.out.println("⚠️ Event is null!");
            return false;
        }
        if (event.getUserEmail() == null || event.getUserEmail().trim().isEmpty()) {
            System.out.println("⚠️ User email is missing!");
            return false;
        }
        if (event.getTitle() == null || event.getTitle().trim().isEmpty()) {
            System.out.println("⚠️ Title is missing!");
            return false;
        }
        if (event.getType() == null || event.getType().trim().isEmpty()) {
            System.out.println("⚠️ Timeline type is missing!");
            return false;
        }

        return timelineDao.saveEvent(event);
    }

    // ============ FETCH BY EMAIL ============
    public List<TimelineEventDB> getEventsByEmail(String userEmail) {
        if (userEmail == null || userEmail.trim().isEmpty()) {
            System.out.println("⚠️ Cannot fetch — email is missing!");
            return new java.util.ArrayList<>();
        }
        return timelineDao.getEventsByEmail(userEmail.trim().toLowerCase());
    }

    // ============ DELETE ============
    public boolean deleteEvent(String eventId) {
        if (eventId == null || eventId.trim().isEmpty()) return false;
        return timelineDao.deleteEvent(eventId);
    }
}
