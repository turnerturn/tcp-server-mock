package com.example.tcpmock.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tcp-mock")
public class TcpMockProperties {

    private Server server = new Server();
    private List<MockRule> mocks = new ArrayList<>();
    private Map<String, String> defaults = new HashMap<>();
    private Echo echo = new Echo();
    private String noMatchTemplate;

    public Server getServer() {
        return server;
    }

    public void setServer(Server server) {
        this.server = server;
    }

    public List<MockRule> getMocks() {
        return mocks;
    }

    public void setMocks(List<MockRule> mocks) {
        this.mocks = mocks;
    }

    public Map<String, String> getDefaults() {
        return defaults;
    }

    public void setDefaults(Map<String, String> defaults) {
        this.defaults = defaults;
    }

    public Echo getEcho() {
        return echo;
    }

    public void setEcho(Echo echo) {
        this.echo = echo;
    }

    public String getNoMatchTemplate() {
        return noMatchTemplate;
    }

    public void setNoMatchTemplate(String noMatchTemplate) {
        this.noMatchTemplate = noMatchTemplate;
    }

    public static class Server {
        private String host = "0.0.0.0";
        private int port = 1502;
        private String charset = "UTF-8";
        private int readTimeoutMs = 200;
        private int backlog = 50;

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public String getCharset() {
            return charset;
        }

        public void setCharset(String charset) {
            this.charset = charset;
        }

        public int getReadTimeoutMs() {
            return readTimeoutMs;
        }

        public void setReadTimeoutMs(int readTimeoutMs) {
            this.readTimeoutMs = readTimeoutMs;
        }

        public int getBacklog() {
            return backlog;
        }

        public void setBacklog(int backlog) {
            this.backlog = backlog;
        }
    }

    public static class Echo {
        private boolean enabled = true;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class MockRule {
        private String name;
        private String requestPattern;
        private String responseTemplate;
        private Map<String, String> defaults = new HashMap<>();

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getRequestPattern() {
            return requestPattern;
        }

        public void setRequestPattern(String requestPattern) {
            this.requestPattern = requestPattern;
        }

        public String getResponseTemplate() {
            return responseTemplate;
        }

        public void setResponseTemplate(String responseTemplate) {
            this.responseTemplate = responseTemplate;
        }

        public Map<String, String> getDefaults() {
            return defaults;
        }

        public void setDefaults(Map<String, String> defaults) {
            this.defaults = defaults;
        }
    }
}
