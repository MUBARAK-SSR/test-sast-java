package com.sygalin.pooledprofit;

import com.sygalin.pooledprofit.configurations.*;
import com.sygalin.pooledprofit.feignclients.ExampleFeignClient;
import com.sygalin.pooledprofit.security.TokenManager;
import com.sygalin.pooledprofit.security.TokenManagerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

import java.time.LocalDateTime;
import java.util.*;

@SpringBootApplication
@EnableFeignClients
public class PooledprofitApplication {

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication.run(PooledprofitApplication.class, args);
	}

	@Bean
	public StorageService storageService(StorageProperties properties, Environment env) throws AppException {
		String appEnvironment = env.getProperty("application.environment");
		if (Objects.equals(appEnvironment,"DEV")){
			StorageService storageService = new StorageServiceProvider(properties);
			storageService.init();
			return storageService;
		}
		return null;
	}
	@Bean
	public TokenManager tokenManager(){
		return new TokenManagerService("HMAC","1|H","");
	}

}
