package com.example.tcpmock.service;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

@Component
public class TemplateRenderer {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{\\s*([a-zA-Z0-9_.-]+)\\s*(?:\\|\\s*([^}]*))?}");

    public String render(String template, Map<String, String> values, Map<String, String> defaultValues) {
        if (template == null) {
            return "";
        }

        Matcher matcher = PLACEHOLDER.matcher(template);
        StringBuffer out = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            String inlineDefault = matcher.group(2);

            String replacement = values.get(key);
            if (replacement == null) {
                replacement = defaultValues.get(key);
            }
            if (replacement == null) {
                replacement = inlineDefault != null ? inlineDefault : "";
            }

            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(out);
        return out.toString();
    }
}
