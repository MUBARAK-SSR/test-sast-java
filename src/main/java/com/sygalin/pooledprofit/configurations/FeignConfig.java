package com.sygalin.pooledprofit.configurations;

import feign.RequestInterceptor;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
@AllArgsConstructor
public class FeignConfig {
    private Environment env;
    public String getServiceUrl(String serviceName){
       return env.getProperty(serviceName);
    }
    @Bean
    public RequestInterceptor dynamicUrlInterceptor(){
        return requestTemplate -> {
            System.out.println("url "+requestTemplate.url()+"template "+requestTemplate.feignTarget().name());
            switch (requestTemplate.feignTarget().name()){
                case "usersServiceFeignClient":
                    requestTemplate.target(getServiceUrl("usersClient"));
                    break;
                case "emailFeignClient" :
                    requestTemplate.target(getServiceUrl("mailClient"));
                    break;
                case "associationServiceFeignClient" :
                    requestTemplate.target(getServiceUrl("associations"));
                    break;
                case "votingServiceFeignClient" :
                    requestTemplate.target(getServiceUrl("votingClient"));
                    break;
                case "memberServiceFeignClient" :
                    requestTemplate.target(getServiceUrl("memberClient"));
                    break;
            }
        };
    }
}
