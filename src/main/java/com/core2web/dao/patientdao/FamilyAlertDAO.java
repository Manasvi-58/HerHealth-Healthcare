package com.core2web.dao.patientdao;

import com.core2web.model.patient.AlertHistory;
import com.core2web.model.patient.FamilyAlertDoc;
import com.core2web.model.patient.FamilyMember;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.firebase.cloud.FirestoreClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FamilyAlertDAO {
    private static final String COLLECTION = "family_alert";

    public FamilyAlertDoc getFamilyData(String email) {
        FamilyAlertDoc familyDoc = new FamilyAlertDoc();
        familyDoc.setUserEmail(email);

        try {
            // Use the email address directly (for example, patient@example.com).
            DocumentSnapshot doc = FirestoreClient.getFirestore().collection(COLLECTION).document(email).get().get();
            if (doc.exists()) {
                List<Map<String, Object>> membersMap = (List<Map<String, Object>>) doc.get("members");
                if (membersMap != null) {
                    for (Map<String, Object> map : membersMap) {
                        FamilyMember m = new FamilyMember((String) map.get("id"), (String) map.get("name"), (String) map.get("relation"), (String) map.get("phone"), (String) map.get("email"), (String) map.get("status"), (String) map.get("icon"));
                        familyDoc.getMembers().add(m);
                    }
                }
                List<Map<String, Object>> historyMap = (List<Map<String, Object>>) doc.get("alertHistory");
                if (historyMap != null) {
                    for (Map<String, Object> map : historyMap) {
                        AlertHistory h = new AlertHistory((String) map.get("id"), (String) map.get("sentTo"), (String) map.get("sentToPhone"), (String) map.get("message"), (String) map.get("timestamp"), (String) map.get("alertType"));
                        familyDoc.getAlertHistory().add(h);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return familyDoc;
    }

    public boolean saveFamilyData(FamilyAlertDoc data) {
        try {
            Map<String, Object> docData = new HashMap<>();
            docData.put("userEmail", data.getUserEmail());

            List<Map<String, Object>> membersList = new ArrayList<>();
            for (FamilyMember m : data.getMembers()) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", m.getId()); map.put("name", m.getName()); map.put("relation", m.getRelation());
                map.put("phone", m.getPhone()); map.put("email", m.getEmail()); map.put("status", m.getStatus()); map.put("icon", m.getIcon());
                membersList.add(map);
            }
            docData.put("members", membersList);

            List<Map<String, Object>> historyList = new ArrayList<>();
            for (AlertHistory h : data.getAlertHistory()) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", h.getId()); map.put("sentTo", h.getSentTo()); map.put("sentToPhone", h.getSentToPhone());
                map.put("message", h.getMessage()); map.put("timestamp", h.getTimestamp()); map.put("alertType", h.getAlertType());
                historyList.add(map);
            }
            docData.put("alertHistory", historyList);

            FirestoreClient.getFirestore().collection(COLLECTION).document(data.getUserEmail()).set(docData).get();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
