package com.example.tcpmock.service;

import com.example.tcpmock.config.TcpMockProperties;
import com.example.tcpmock.config.TcpMockProperties.MockRule;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class MockResponseService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MockResponseService.class);
    private static final Pattern NAMED_GROUP_PATTERN = Pattern.compile("\\(\\?<([a-zA-Z]\\w*)>");

    private final TcpMockProperties properties;
    private final TemplateRenderer renderer;
    private final List<CompiledRule> compiledRules = new ArrayList<>();

    public MockResponseService(TcpMockProperties properties, TemplateRenderer renderer) {
        this.properties = properties;
        this.renderer = renderer;
    }

    @PostConstruct
    void init() {
        compiledRules.clear();
        for (MockRule rule : properties.getMocks()) {
            Pattern pattern = Pattern.compile(rule.getRequestPattern(), Pattern.DOTALL);
            Set<String> groupNames = extractNamedGroupNames(rule.getRequestPattern());
            compiledRules.add(new CompiledRule(rule, pattern, groupNames));
        }
    }

    public Optional<String> resolve(String request) {
        for (CompiledRule compiledRule : compiledRules) {
            Matcher matcher = compiledRule.pattern.matcher(request);
            if (!matcher.matches()) {
                continue;
            }

            Map<String, String> values = extractValues(request, matcher, compiledRule.groupNames);
            Map<String, String> defaults = buildDefaults(compiledRule.rule);
            String response = renderer.render(compiledRule.rule.getResponseTemplate(), values, defaults);
            LOGGER.info("Matched mock '{}' for request '{}'.", compiledRule.rule.getName(), request);
            return Optional.of(response);
        }

        return Optional.empty();
    }

    public String renderNoMatchTemplate(String request) {
        Map<String, String> values = new HashMap<>();
        values.put("request", request);
        return renderer.render(properties.getNoMatchTemplate(), values, properties.getDefaults());
    }

    private Map<String, String> extractValues(String request, Matcher matcher, Set<String> groupNames) {
        Map<String, String> values = new HashMap<>();
        values.put("request", request);
        values.put("match", matcher.group(0));

        for (int i = 1; i <= matcher.groupCount(); i++) {
            String groupValue = matcher.group(i);
            if (groupValue != null) {
                values.put("g" + i, groupValue);
                values.put(String.valueOf(i), groupValue);
            }
        }

        for (String groupName : groupNames) {
            try {
                String groupValue = matcher.group(groupName);
                if (groupValue != null) {
                    values.put(groupName, groupValue);
                }
            } catch (IllegalArgumentException ignored) {
                // Safe guard: only named groups discovered from the pattern are accessed.
            }
        }

        return values;
    }

    private Map<String, String> buildDefaults(MockRule rule) {
        Map<String, String> defaults = new HashMap<>(properties.getDefaults());
        if (rule.getDefaults() != null) {
            defaults.putAll(rule.getDefaults());
        }
        return defaults;
    }

    private Set<String> extractNamedGroupNames(String expression) {
        Set<String> names = new HashSet<>();
        Matcher namedGroupMatcher = NAMED_GROUP_PATTERN.matcher(expression);
        while (namedGroupMatcher.find()) {
            names.add(namedGroupMatcher.group(1));
        }
        return names;
    }

    private record CompiledRule(MockRule rule, Pattern pattern, Set<String> groupNames) {
    }
}
