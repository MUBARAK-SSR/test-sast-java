package com.sygalin.pooledprofit.configurations;


import jakarta.persistence.EntityManagerFactory;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

enum DataSourceType {
    READ_REPLICA, MASTER;
}

@Configuration
@EnableJpaRepositories(basePackages = {"com.sygalin.pooledprofit.dao"})
@EnableTransactionManagement
public class DataSourceConfig {
    @Value("${application.database}")
    private String database;
    @Value("${application.ASSOEASE-KEYS}")
    private String secretName;

    @Bean(name = "readDataSource")
    public DataSource readDataSource() {
        SecretsManagerClient secretsManagerClient = SecretsManagerClient.create();
        GetSecretValueResponse getSecretValueResponse= secretsManagerClient.getSecretValue(
                GetSecretValueRequest.builder().secretId(secretName).build());
        String secretString = getSecretValueResponse.secretString();
        JSONObject secretObject = new JSONObject(secretString);
        String username = secretObject.getString("DB_USERNAME");
        String pwd = secretObject.getString("DB_PASSWORD");
        String url = secretObject.getString("DB_HOST_READ");
        String dbName = secretObject.getString("DB_NAME");
        String driver = switch (database) {
            case "postgreSQL" -> "org.postgresql.Driver";
            case "mySQL" -> "com.mysql.cj.jdbc.Driver";
            case "H2" -> "org.h2.Driver";
            default -> "";
        };
        DataSourceBuilder readDataSource = DataSourceBuilder.create();
        readDataSource.url("jdbc:postgresql://"+url+"/"+dbName);
        readDataSource.driverClassName(driver);
        readDataSource.username(username);
        readDataSource.password(pwd);
        return readDataSource.build();
    }

    @Bean(name = "writeDataSource")
    public DataSource writeDataSource() {
        SecretsManagerClient secretsManagerClient = SecretsManagerClient.create();
        GetSecretValueResponse getSecretValueResponse= secretsManagerClient.getSecretValue(
                GetSecretValueRequest.builder().secretId(secretName).build());
        String secretString = getSecretValueResponse.secretString();
        JSONObject secretObject = new JSONObject(secretString);
        String username = secretObject.getString("DB_USERNAME");
        String pwd = secretObject.getString("DB_PASSWORD");
        String url = secretObject.getString("DB_HOST_WRITE");
        String dbName = secretObject.getString("DB_NAME");

        String driver = switch (database) {
            case "postgreSQL" -> "org.postgresql.Driver";
            case "mySQL" -> "com.mysql.cj.jdbc.Driver";
            case "H2" -> "org.h2.Driver";
            default -> "";
        };
        DataSourceBuilder writeDataSource = DataSourceBuilder.create();
        writeDataSource.url("jdbc:postgresql://"+url+"/"+dbName);
        writeDataSource.driverClassName(driver);
        writeDataSource.username(username);
        writeDataSource.password(pwd);
        return writeDataSource.build();
    }

    @Bean(name = "routingDataSource")
    @DependsOn({"writeDataSource", "readDataSource"})
    public DataSource routingDataSource(@Qualifier("writeDataSource") DataSource writeDataSource,
                                        @Qualifier("readDataSource") DataSource readDataSource) {
        final Map<Object, Object> dataSourceMap = new HashMap<>();
        dataSourceMap.put(DataSourceType.MASTER, writeDataSource);
        dataSourceMap.put(DataSourceType.READ_REPLICA, readDataSource);

        final AbstractRoutingDataSource routingDataSource = new AbstractRoutingDataSource() {

            @Override
            protected Object determineCurrentLookupKey() {
                return TransactionSynchronizationManager.isCurrentTransactionReadOnly() ? DataSourceType.READ_REPLICA : DataSourceType.MASTER;
            }
        };

        routingDataSource.setTargetDataSources(dataSourceMap);
        routingDataSource.setDefaultTargetDataSource(writeDataSource);
        return routingDataSource;
    }

    @Bean(name = "dataSource")
    @DependsOn("routingDataSource")
    public DataSource dataSource(@Qualifier("routingDataSource") DataSource routingDataSource) {
        return new LazyConnectionDataSourceProxy(routingDataSource);
    }

    @Bean
    public EntityManagerFactory entityManagerFactory(@Qualifier("dataSource") DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan("com.sygalin.pooledprofit.entities");
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        //em.setJpaPropertyMap(additionalProperties());
        em.afterPropertiesSet();
        return em.getObject();
    }

    Map<String, Object> additionalProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQL95Dialect");
        return properties;
    }

    @Bean
    public JpaTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager jpaTransactionManager = new JpaTransactionManager();
        jpaTransactionManager.setEntityManagerFactory(entityManagerFactory);
        return jpaTransactionManager;
    }
}
