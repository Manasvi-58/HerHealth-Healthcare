
package com.core2web.services.Razorpay;

import com.core2web.config.AppConfig;
import java.awt.Desktop;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.json.JSONObject;

import javafx.scene.control.Alert;

public class Razorpay {

    private static final String KEY_ID =
            AppConfig.get("RAZORPAY_KEY_ID");

    private static final String KEY_SECRET =
            AppConfig.get("RAZORPAY_KEY_SECRET");

    private static final String PAYMENT_LINK_URL =
            "https://api.razorpay.com/v1/payment_links";

    public void openPayment(double amount) throws Exception {

        if (amount <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than ₹0."
            );
        }

        System.out.println(
                "💳 Starting Razorpay payment: ₹" + amount
        );

        String paymentUrl = createPaymentLink(amount);

        System.out.println(
                "🔗 Razorpay Payment URL: " + paymentUrl
        );

        // Open Razorpay checkout/payment page
        if (Desktop.isDesktopSupported()) {

            Desktop.getDesktop().browse(
                    new URI(paymentUrl)
            );

        } else {

            throw new Exception(
                    "Desktop browser is not supported on this system."
            );
        }
    }

    private String createPaymentLink(
            double amount) throws Exception {

        long amountInPaise =
                Math.round(amount * 100);

        if (amountInPaise < 100) {

            throw new IllegalArgumentException(
                    "Razorpay minimum amount is ₹1."
            );
        }

        // -----------------------------------------------------
        // JSON REQUEST
        // -----------------------------------------------------

        JSONObject requestBody =
                new JSONObject();

        requestBody.put(
                "amount",
                amountInPaise
        );

        requestBody.put(
                "currency",
                "INR"
        );

        requestBody.put(
                "accept_partial",
                false
        );

        requestBody.put(
                "description",
                "HerHealth Appointment Payment"
        );

        // -----------------------------------------------------
        // UNIQUE REFERENCE ID
        // -----------------------------------------------------

        String referenceId =
                "HERHEALTH_" +
                System.currentTimeMillis();

        requestBody.put(
                "reference_id",
                referenceId
        );

        // -----------------------------------------------------
        // RAZORPAY BASIC AUTH
        //
        // KEY_ID:KEY_SECRET
        // -----------------------------------------------------

        String credentials =
                KEY_ID + ":" + KEY_SECRET;

        String encodedCredentials =
                Base64.getEncoder()
                        .encodeToString(
                                credentials.getBytes(
                                        StandardCharsets.UTF_8
                                )
                        );

        // -----------------------------------------------------
        // HTTP REQUEST
        // -----------------------------------------------------

        HttpRequest request =
                HttpRequest.newBuilder()

                        .uri(
                                URI.create(
                                        PAYMENT_LINK_URL
                                )
                        )

                        .header(
                                "Authorization",
                                "Basic " +
                                encodedCredentials
                        )

                        .header(
                                "Content-Type",
                                "application/json"
                        )

                        .POST(
                                HttpRequest.BodyPublishers
                                        .ofString(
                                                requestBody.toString()
                                        )
                        )

                        .build();

        // -----------------------------------------------------
        // SEND REQUEST
        // -----------------------------------------------------

        HttpClient client =
                HttpClient.newHttpClient();

        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        System.out.println(
                "Razorpay HTTP Status: " +
                response.statusCode()
        );

        System.out.println(
                "Razorpay Response: " +
                response.body()
        );

        // -----------------------------------------------------
        // ERROR HANDLING
        // -----------------------------------------------------

        if (response.statusCode() < 200 ||
                response.statusCode() >= 300) {

            throw new RuntimeException(
                    "Razorpay API Error:\n" +
                    response.body()
            );
        }

        // -----------------------------------------------------
        // PARSE RESPONSE
        // -----------------------------------------------------

        JSONObject responseJson =
                new JSONObject(
                        response.body()
                );

        if (!responseJson.has("short_url")) {

            throw new RuntimeException(
                    "Razorpay did not return a payment URL."
            );
        }

        // -----------------------------------------------------
        // RETURN PAYMENT LINK
        // -----------------------------------------------------

        return responseJson.getString(
                "short_url"
        );
    }

    private void showError(String message) {

        Alert alert =
                new Alert(
                        Alert.AlertType.ERROR
                );

        alert.setTitle(
                "Payment Error"
        );

        alert.setHeaderText(null);

        alert.setContentText(
                message
        );

        alert.showAndWait();
    }
}
