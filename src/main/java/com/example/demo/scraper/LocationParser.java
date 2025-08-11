package com.example.demo.scraper;

import java.util.Arrays;
import java.util.Set;

public class LocationParser {
    private static final Set<String> COUNTRIES = Set.of(
            "USA","United States","UK","United Kingdom","Canada","Germany","France","Spain","Italy","Netherlands","Poland","Ukraine","Austria","Sweden","Norway","Denmark","Finland","Ireland","Switzerland");

    public static ParsedLocation parse(String raw) {
        if (raw == null || raw.isBlank()) return new ParsedLocation(null,null,null, null, null, null, null, null, null, null, null, raw);

        String primary = raw.split(";")[0].trim();
        String[] parts = Arrays.stream(primary.split(",")).map(String::trim).toArray(String[]::new);

        String city = null, region = null, country = null;
        if (parts.length >= 1) city = emptyToNull(parts[0]);
        if (parts.length >= 2) {
            String p1 = parts[1];
            if (COUNTRIES.contains(p1)) country = p1; else region = p1;
        }
        if (parts.length >= 3) country = emptyToNull(parts[2]);
        return new ParsedLocation(city, region, country, null,null,null,null,null,null,null,null, raw);
    }

    private static String emptyToNull(String s){ return s==null||s.isBlank()?null:s; }

    public record ParsedLocation(String city, String region, String country,
                                 String state, String zip, String street,
                                 Double lat, Double lng,
                                 String timeZone, String geoSource,
                                 String normalized, String rawText) {}
}
