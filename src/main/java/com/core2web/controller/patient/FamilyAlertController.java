package com.core2web.controller.patient;

import com.core2web.config.AppConfig;

import com.core2web.dao.patientdao.FamilyAlertDAO;
import com.core2web.model.patient.AlertHistory;
import com.core2web.model.patient.FamilyAlertDoc;
import com.core2web.model.patient.FamilyMember;
import com.core2web.model.user.UserSession;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class FamilyAlertController {
    private final FamilyAlertDAO dao;
    private final String userEmail;

    /*
     * ============================================================
     * FAST2SMS API KEY
     * ============================================================
     *
     * DO NOT hardcode your API key here.
     *
     * Windows PowerShell:
     *
     * $env:FAST2SMS_API_KEY="YOUR_FAST2SMS_API_KEY"
     *
     * Then restart your Java application.
     */
    private static final String FAST2SMS_API_KEY = AppConfig.get("FAST2SMS_API_KEY");

    public FamilyAlertController() {

        dao = new FamilyAlertDAO();

        String loggedInEmail = UserSession.getLoggedInEmail();

        if (loggedInEmail != null &&
                !loggedInEmail.isBlank()) {

            userEmail = loggedInEmail;

        } else {

            userEmail = "unknown@patient.com";
        }
    }

    public boolean addFamilyMember(
            String name,
            String relation,
            String phone,
            String email,
            String icon) {

        try {

            FamilyAlertDoc doc = dao.getFamilyData(userEmail);

            FamilyMember member = new FamilyMember(
                    UUID.randomUUID().toString(),
                    name,
                    relation,
                    phone,
                    email,
                    "Active",
                    icon);

            doc.getMembers().add(member);

            return dao.saveFamilyData(doc);

        } catch (Exception e) {

            System.err.println(
                    "Error adding family member: "
                            + e.getMessage());

            e.printStackTrace();

            return false;
        }
    }

    public List<FamilyMember> getAllFamilyMembers() {

        return dao
                .getFamilyData(userEmail)
                .getMembers();
    }

    public boolean updateFamilyMember(
            FamilyMember member) {

        try {

            FamilyAlertDoc doc = dao.getFamilyData(userEmail);

            for (int i = 0; i < doc.getMembers().size(); i++) {

                FamilyMember existing = doc.getMembers().get(i);

                if (existing.getId()
                        .equals(member.getId())) {

                    doc.getMembers()
                            .set(i, member);

                    break;
                }
            }

            return dao.saveFamilyData(doc);

        } catch (Exception e) {

            System.err.println(
                    "Error updating family member: "
                            + e.getMessage());

            e.printStackTrace();

            return false;
        }
    }

    public boolean deleteFamilyMember(
            String memberId) {

        try {

            FamilyAlertDoc doc = dao.getFamilyData(userEmail);

            doc.getMembers()
                    .removeIf(
                            member -> member.getId()
                                    .equals(memberId));

            return dao.saveFamilyData(doc);

        } catch (Exception e) {

            System.err.println(
                    "Error deleting family member: "
                            + e.getMessage());

            e.printStackTrace();

            return false;
        }
    }

    public boolean sendAlertToAll(
            String message) {

        if (message == null ||
                message.isBlank()) {

            System.err.println(
                    "Cannot send empty message.");

            return false;
        }

        FamilyAlertDoc doc = dao.getFamilyData(userEmail);

        String timestamp = LocalDateTime.now()
                .format(
                        DateTimeFormatter.ofPattern(
                                "yyyy-MM-dd HH:mm:ss"));

        boolean anySent = false;

        for (FamilyMember member : doc.getMembers()) {

            // Only ACTIVE members
            if (!"Active".equalsIgnoreCase(
                    member.getStatus())) {

                continue;
            }

            System.out.println(
                    "Sending SMS to "
                            + member.getName()
                            + " : "
                            + member.getPhone());

            boolean sent = sendFast2SMS(
                    member.getPhone(),
                    message);

            if (sent) {

                System.out.println(
                        "SMS successfully sent to "
                                + member.getName());

                AlertHistory history = new AlertHistory(
                        UUID.randomUUID().toString(),
                        member.getName(),
                        member.getPhone(),
                        message,
                        timestamp,
                        "Emergency");

                doc.getAlertHistory()
                        .add(history);

                anySent = true;

            } else {

                System.err.println(
                        "SMS failed for "
                                + member.getName());
            }
        }

        /*
         * Save history only when at least one SMS
         * was successfully sent.
         */
        if (anySent) {

            dao.saveFamilyData(doc);
        }

        return anySent;
    }

    public boolean sendAlertToSelected(
            List<FamilyMember> selectedMembers,
            String message) {

        if (selectedMembers == null ||
                selectedMembers.isEmpty()) {

            System.err.println(
                    "No family members selected.");

            return false;
        }

        if (message == null ||
                message.isBlank()) {

            System.err.println(
                    "Cannot send empty message.");

            return false;
        }

        FamilyAlertDoc doc = dao.getFamilyData(userEmail);

        String timestamp = LocalDateTime.now()
                .format(
                        DateTimeFormatter.ofPattern(
                                "yyyy-MM-dd HH:mm:ss"));

        boolean anySent = false;

        for (FamilyMember member : selectedMembers) {

            System.out.println(
                    "Sending SMS to "
                            + member.getName()
                            + " : "
                            + member.getPhone());

            boolean sent = sendFast2SMS(
                    member.getPhone(),
                    message);

            if (sent) {

                System.out.println(
                        "SMS successfully sent to "
                                + member.getName());

                AlertHistory history = new AlertHistory(
                        UUID.randomUUID().toString(),
                        member.getName(),
                        member.getPhone(),
                        message,
                        timestamp,
                        "Custom");

                doc.getAlertHistory()
                        .add(history);

                anySent = true;

            } else {

                System.err.println(
                        "SMS failed for "
                                + member.getName());
            }
        }

        if (anySent) {

            dao.saveFamilyData(doc);
        }

        return anySent;
    }

    public List<AlertHistory> getAlertHistory() {

        List<AlertHistory> history = dao.getFamilyData(userEmail)
                .getAlertHistory();

        history.sort(
                (h1, h2) -> h2.getTimestamp()
                        .compareTo(
                                h1.getTimestamp()));

        return history;
    }

    private boolean sendFast2SMS(
            String phoneNumber,
            String messageBody) {

        HttpURLConnection connection = null;

        try {

            // ----------------------------------------------------
            // CHECK API KEY
            // ----------------------------------------------------

            if (FAST2SMS_API_KEY == null ||
                    FAST2SMS_API_KEY.isBlank()) {

                System.err.println(
                        "Fast2SMS API key is not configured.");

                return false;
            }

            // ----------------------------------------------------
            // CHECK PHONE NUMBER
            // ----------------------------------------------------

            if (phoneNumber == null ||
                    phoneNumber.isBlank()) {

                System.err.println(
                        "Phone number is empty.");

                return false;
            }

            String cleanedPhone = phoneNumber.replaceAll(
                    "[^0-9]",
                    "");

            /*
             * If +91 is included, keep only last
             * 10 digits.
             */
            if (cleanedPhone.length() > 10) {

                cleanedPhone = cleanedPhone.substring(
                        cleanedPhone.length() - 10);
            }

            if (cleanedPhone.length() != 10) {

                System.err.println(
                        "Invalid phone number: "
                                + phoneNumber);

                return false;
            }

            // ----------------------------------------------------
            // CLEAN MESSAGE
            // ----------------------------------------------------

            String cleanMessage = cleanMessageForSMS(
                    messageBody);

            if (cleanMessage.isBlank()) {

                System.err.println(
                        "SMS message is empty after cleaning.");

                return false;
            }

            // ----------------------------------------------------
            // FAST2SMS URL
            // ----------------------------------------------------

            URL url = URI.create(
                    "https://www.fast2sms.com/dev/bulkV2").toURL();

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod(
                    "POST");

            connection.setDoOutput(true);

            connection.setConnectTimeout(
                    10000);

            connection.setReadTimeout(
                    15000);

            // ----------------------------------------------------
            // HEADERS
            // ----------------------------------------------------

            connection.setRequestProperty(
                    "Authorization",
                    FAST2SMS_API_KEY);

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json");

            connection.setRequestProperty(
                    "Accept",
                    "application/json");

            // ----------------------------------------------------
            // ESCAPE JSON MESSAGE
            // ----------------------------------------------------

            String safeMessage = cleanMessage
                    .replace(
                            "\\",
                            "\\\\")
                    .replace(
                            "\"",
                            "\\\"")
                    .replace(
                            "\r",
                            "")
                    .replace(
                            "\n",
                            "\\n");

            // ----------------------------------------------------
            // JSON REQUEST
            // ----------------------------------------------------

            String json = "{"
                    + "\"route\":\"q\","
                    + "\"message\":\""
                    + safeMessage
                    + "\","
                    + "\"numbers\":\""
                    + cleanedPhone
                    + "\","
                    + "\"flash\":0"
                    + "}";

            System.out.println(
                    "Fast2SMS Request:");

            System.out.println(json);

            // ----------------------------------------------------
            // SEND REQUEST
            // ----------------------------------------------------

            try (OutputStream outputStream = connection.getOutputStream()) {

                byte[] data = json.getBytes(
                        StandardCharsets.UTF_8);

                outputStream.write(data);
                outputStream.flush();
            }

            // ----------------------------------------------------
            // GET RESPONSE CODE
            // ----------------------------------------------------

            int responseCode = connection.getResponseCode();

            BufferedReader reader;

            if (responseCode >= 200 &&
                    responseCode < 300) {

                reader = new BufferedReader(
                        new InputStreamReader(
                                connection
                                        .getInputStream(),
                                StandardCharsets.UTF_8));

            } else {

                reader = new BufferedReader(
                        new InputStreamReader(
                                connection
                                        .getErrorStream(),
                                StandardCharsets.UTF_8));
            }

            // ----------------------------------------------------
            // READ RESPONSE
            // ----------------------------------------------------

            StringBuilder response = new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {

                response.append(line);
            }

            reader.close();

            String responseText = response.toString();

            System.out.println(
                    "Fast2SMS HTTP Code: "
                            + responseCode);

            System.out.println(
                    "Fast2SMS Response: "
                            + responseText);

            // ----------------------------------------------------
            // SUCCESS
            // ----------------------------------------------------

            if (responseCode >= 200 &&
                    responseCode < 300 &&
                    responseText.contains(
                            "\"return\":true")) {

                System.out.println(
                        "SMS sent successfully to "
                                + cleanedPhone);

                return true;
            }

            // ----------------------------------------------------
            // ERROR
            // ----------------------------------------------------

            handleFast2SMSError(
                    responseCode,
                    responseText);

            return false;

        } catch (Exception e) {

            System.err.println(
                    "Fast2SMS Exception: "
                            + e.getMessage());

            e.printStackTrace();

            return false;

        } finally {

            if (connection != null) {

                connection.disconnect();
            }
        }
    }

    private String cleanMessageForSMS(
            String message) {

        if (message == null) {

            return "";
        }

        /*
         * Remove emoji and other non-ASCII characters
         * for Quick SMS testing.
         *
         * Example:
         *
         * 🚨 EMERGENCY!
         *
         * becomes:
         *
         * EMERGENCY!
         */
        return message
                .replaceAll(
                        "[^\\x00-\\x7F]",
                        "")
                .trim();
    }

    private void handleFast2SMSError(
            int responseCode,
            String responseText) {

        System.err.println(
                "SMS failed.");

        System.err.println(
                "HTTP Code: "
                        + responseCode);

        System.err.println(
                "Fast2SMS Error: "
                        + responseText);

        // --------------------------------------------------------
        // ₹100 TRANSACTION REQUIREMENT
        // --------------------------------------------------------

        if (responseText.contains(
                "one transaction of 100 INR")) {

            System.err.println(
                    "FAST2SMS ACCOUNT RESTRICTION:");

            System.err.println(
                    "Complete at least one "
                            + "transaction of INR 100 "
                            + "or more in your Fast2SMS "
                            + "account before using "
                            + "the API route.");

            return;
        }

        // --------------------------------------------------------
        // INVALID API KEY
        // --------------------------------------------------------

        if (responseCode == 401) {

            System.err.println(
                    "Fast2SMS API key is invalid "
                            + "or unauthorized.");

            return;
        }

        // --------------------------------------------------------
        // BALANCE
        // --------------------------------------------------------

        if (responseText
                .toLowerCase()
                .contains("balance")) {

            System.err.println(
                    "Fast2SMS account balance "
                            + "may be insufficient.");

            return;
        }

        // --------------------------------------------------------
        // GENERIC ERROR
        // --------------------------------------------------------

        System.err.println(
                "Fast2SMS rejected the request. "
                        + "Check the API response above.");
    }
}
