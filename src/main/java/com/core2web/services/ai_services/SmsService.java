package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class SmsService {
    
    // Twilio credentials are loaded from the local environment configuration.
    private static final String ACCOUNT_SID = AppConfig.get("TWILIO_ACCOUNT_SID");
    private static final String AUTH_TOKEN = AppConfig.get("TWILIO_AUTH_TOKEN");
    private static final String FROM_NUMBER = AppConfig.get("TWILIO_FROM_NUMBER"); // Twilio number
    
    private static boolean initializeTwilio() {
        if (ACCOUNT_SID.isBlank() || AUTH_TOKEN.isBlank() || FROM_NUMBER.isBlank()) {
            System.err.println("Twilio credentials are not configured.");
            return false;
        }
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
        return true;
    }
    /**
     * Send an SMS to a single phone number.
     */
    public static boolean sendSms(String toPhoneNumber, String messageBody) {
        try {
            if (!initializeTwilio()) {
                return false;
            }
            // Add the +91 country code when the phone number does not include one.
            if (!toPhoneNumber.startsWith("+")) {
                toPhoneNumber = "+91" + toPhoneNumber.replaceAll("[^0-9]", "");
            }
            
            Message message = Message.creator(
                    new PhoneNumber(toPhoneNumber),
                    new PhoneNumber(FROM_NUMBER),
                    messageBody
            ).create();
            
            System.out.println("✅ SMS Sent! SID: " + message.getSid());
            return true;
            
        } catch (Exception e) {
            System.err.println("❌ SMS Failed: " + e.getMessage());
            return false;
        }
    }
}
