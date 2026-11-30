/*package com.core2web.controller.AuthController;

public class AuthController {
    
}
*/
package com.core2web.controller.AuthController;

import com.core2web.config.AppConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONObject;

public class AuthController {
    //api key used for firebase authentication
    private final String API_KEY = AppConfig.get("FIREBASE_API_KEY");
    public boolean signUp(String email, String password) {

        // ✅ FIX: Added returnSecureToken -> true
        //here email and password are sent to firebase for authentication and returnSecureToken is used to get the token from firebase
        JSONObject payload = new JSONObject()
                .put("email", email)
                .put("password", password)
                .put("returnSecureToken", true);
        
        try {
            //http client is used to send the request to firebase and get the response from firebase
            HttpClient client = HttpClient.newHttpClient();
            // uir
            URI uri = URI.create("https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + API_KEY);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("📝 SignUp Status Code: " + response.statusCode());
            System.out.println("📝 SignUp Response: " + response.body());

            if (response.statusCode() == 200) {
                JSONObject jsonResponse = new JSONObject(response.body());
                String uid = jsonResponse.optString("localId");
                System.out.println("✅ Firebase User Created with UID: " + uid);
                return true;
            } else {
                System.err.println("❌ SignUp Failed: " + response.body());
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    public boolean signIn(String email, String password) {

        JSONObject payload = new JSONObject()
                .put("email", email)
                .put("password", password)
                .put("returnSecureToken", true);

        try {
            HttpClient client = HttpClient.newHttpClient();
            URI uri = URI.create("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + API_KEY);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("🔐 SignIn Status Code: " + response.statusCode());
            System.out.println("🔐 SignIn Response: " + response.body());

            if (response.statusCode() == 200) {
                JSONObject jsonResponse = new JSONObject(response.body());
                String uid = jsonResponse.optString("localId");
                System.out.println("✅ Firebase Login Success for UID: " + uid);
                return true;
            } else {
                System.err.println("❌ SignIn Failed: " + response.body());
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}

