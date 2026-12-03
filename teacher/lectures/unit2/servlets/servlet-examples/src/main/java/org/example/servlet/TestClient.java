package org.example.servlet;


import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

public class TestClient {

    private static CookieManager cookieManager = new CookieManager();

    public static void main(String[] args) throws Exception {
        CookieHandler.setDefault(cookieManager);

        String url = "http://localhost:8083/UserServlet";

        String username = "Alice";
        System.out.println("Sending POST request with username=" + username);
        String postResponse = sendPost(url, "username=" + URLEncoder.encode(username, "UTF-8"));
        System.out.println("POST Response:\n" + postResponse);


        System.out.println("\nSending GET request to retrieve user info");
        String getResponse = sendGet(url);
        System.out.println("GET Response:\n" + getResponse);
    }

    private static String sendPost(String url, String urlParameters) throws IOException {
        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestMethod("POST");

        con.setDoOutput(true);
        con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

        Map<String, List<String>> cookieHeader = cookieManager.get(URI.create(url), con.getRequestProperties());
        if (cookieHeader.containsKey("Cookie")) {
            con.setRequestProperty("Cookie", String.join(";", cookieHeader.get("Cookie")));
        }

        try (DataOutputStream wr = new DataOutputStream(con.getOutputStream())) {
            wr.writeBytes(urlParameters);
            wr.flush();
        }

        return readResponse(con);
    }

    private static String sendGet(String url) throws IOException {
        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestMethod("GET");

        Map<String, List<String>> cookieHeader = cookieManager.get(URI.create(url), con.getRequestProperties());
        if (cookieHeader.containsKey("Cookie")) {
            con.setRequestProperty("Cookie", String.join(";", cookieHeader.get("Cookie")));
        }

        return readResponse(con);
    }

    private static String readResponse(HttpURLConnection con) throws IOException {
        int responseCode = con.getResponseCode();
        InputStream is = (responseCode >= 200 && responseCode < 400) ? con.getInputStream() : con.getErrorStream();
        BufferedReader in = new BufferedReader(new InputStreamReader(is));
        String inputLine;
        StringBuilder response = new StringBuilder();
        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine).append("\n");
        }
        in.close();
        return response.toString();
    }
}

