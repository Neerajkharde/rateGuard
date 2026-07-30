package com.neeraj.rateguard;

import com.neeraj.rateguard.config.RateLimiterProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(RateLimiterProperties.class)
public class RateguardApplication {

	public static void main(String[] args) {
		SpringApplication.run(RateguardApplication.class, args);
	}

}
