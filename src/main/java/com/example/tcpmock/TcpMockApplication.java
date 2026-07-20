package com.example.tcpmock;

import com.example.tcpmock.config.TcpMockProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(TcpMockProperties.class)
public class TcpMockApplication {

    public static void main(String[] args) {
        SpringApplication.run(TcpMockApplication.class, args);
    }
}
