package com.sygalin.pooledprofit;

import com.sygalin.pooledprofit.configurations.*;
import com.sygalin.pooledprofit.security.TokenManager;
import com.sygalin.pooledprofit.security.TokenManagerService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import java.util.*;

@SpringBootApplication
@EnableFeignClients
public class PooledprofitApplication {
	@Value("${application.ASSOEASE-KEYS}")
	private String secretName;
	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		String assoEaseKeySecretManager = System.getenv("ASSOEASE-KEY");
		System.out.println("assoEaseKeySecretManager "+assoEaseKeySecretManager);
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
	public TokenManager tokenManagerAndHttpClientConfiguration(){
		SecretsManagerClient secretsManagerClient = SecretsManagerClient.create();
		GetSecretValueResponse getSecretValueResponse= secretsManagerClient.getSecretValue(
				GetSecretValueRequest.builder().secretId(secretName).build());
		String secretString = getSecretValueResponse.secretString();
		JSONObject secretObject = new JSONObject(secretString);
		String jwtKeyApi = secretObject.getString("JWT_KEY_API");
		String clientSecret = secretObject.getString("CLIENT_SECRET");
		String votingSecret = secretObject.getString("VOTING_SECRET");
		String httpMailClient = secretObject.getString("MAIL_CLIENT");
		String httpUserClient = secretObject.getString("USER_CLIENT");
		String httpVotingClient = secretObject.getString("VOTING_CLIENT");
		String httpAssociationClient = secretObject.getString("ASSOCIATION_CLIENT");
		String httpMemberClient = secretObject.getString("MEMBERSHIP_CLIENT");
		String httpFrontendClient = secretObject.getString("FRONTEND_CLIENT");
		String emailSupportAddress = secretObject.getString("EMAIL_SUPPORT");
		String queueUrl = secretObject.getString("ASSOEASE_ELECTION_QUEUE");
		assert jwtKeyApi != null;
		assert clientSecret != null;
		assert votingSecret != null;
		assert httpMailClient != null;
		assert httpUserClient != null;
		assert httpAssociationClient != null;
		assert httpMemberClient != null;
		assert httpFrontendClient != null;
		assert emailSupportAddress != null;
		assert httpVotingClient != null;
		assert queueUrl != null;
		System.out.println("Client secret from secret manager "+clientSecret);
		System.setProperty("JWT-KEY",jwtKeyApi);
		System.setProperty("usersClient",httpUserClient);
		System.setProperty("associations",httpAssociationClient);
		System.setProperty("memberClient",httpMemberClient);
		System.setProperty("mailClient",httpMailClient);
		System.setProperty("frontClient",httpFrontendClient);
		System.setProperty("emailSupport",emailSupportAddress);
		System.setProperty("votingClient",httpVotingClient);
		System.setProperty("queueUrl",queueUrl);
		System.setProperty("application.CLIENT-SECRET",clientSecret);
		System.setProperty("application.VOTING-SECRET",votingSecret);
		return new TokenManagerService("HMAC","1|H","",jwtKeyApi);
	}

}
