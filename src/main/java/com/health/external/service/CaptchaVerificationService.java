package com.health.external.service;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class CaptchaVerificationService {

	private static final String SECRET_PARAM_NAME = "secret";


    private final String cloudflareSigninSecretKey;
    private final String cloudflareSignupSecretKey;
    private final String cloudflareUrl;

    
    public boolean verifyToken(String token, String type) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(cloudflareUrl);

            List<BasicNameValuePair> params = new ArrayList<>();
            params.add(new BasicNameValuePair(SECRET_PARAM_NAME, 
                "signin".equalsIgnoreCase(type) ? cloudflareSigninSecretKey : cloudflareSignupSecretKey));
            params.add(new BasicNameValuePair("response", token));
            httpPost.setEntity(new UrlEncodedFormEntity(params));

            HttpResponse response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                String responseString = EntityUtils.toString(entity);
                
                // Parse JSON response
                JSONParser parser = new JSONParser();
                JSONObject jsonResponse = (JSONObject) parser.parse(responseString);

                // Check success field
                return jsonResponse.containsKey("success") && (boolean) jsonResponse.get("success");
            }
        } catch (IOException | ParseException e) {
            System.err.println("Error verifying Captcha token: " + e.getMessage());
        }
        return false;
    }
}
