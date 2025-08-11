package com.example.demo.sheets;


import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.*;

import java.io.InputStream;
import java.util.List;

@Configuration
public class SheetsConfig {

    @Value("${scraper.google.credentials}")
    private String credentialsPath;

    @Bean
    public Sheets sheetsClient() throws Exception {
        Resource resource = new DefaultResourceLoader().getResource(credentialsPath);
        if (!resource.exists()) {
            throw new IllegalStateException("Credentials file not found at: " + credentialsPath);
        }

        try (InputStream in = resource.getInputStream()) {
            GoogleCredentials credentials = GoogleCredentials.fromStream(in)
                    .createScoped(List.of(SheetsScopes.SPREADSHEETS));

            return new Sheets.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    new HttpCredentialsAdapter(credentials))
                    .setApplicationName("Techstars Job Scraper")
                    .build();
        }
    }
}

