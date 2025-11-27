package com.orderapp.partnerservice.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = "com.orderapp.partnerservice.repository.partnerdb",
        entityManagerFactoryRef = "partnerEntityManagerFactory",
        transactionManagerRef = "partnerTransactionManager"
)
@EntityScan(basePackages = "com.orderapp.partnerservice.entity.partnerdb")
public class PartnerDbConfig {

    @Primary
    @Bean(name = "partnerDataSource")
    public DataSource partnerDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/taker_uway_partner_db");
        config.setUsername("postgres");
        config.setPassword("123456");
        config.setDriverClassName("org.postgresql.Driver");
        config.setPoolName("partnerPool");
        return new HikariDataSource(config);
    }

    @Primary
    @Bean(name = "partnerEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean partnerEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("partnerDataSource") DataSource dataSource
    ) {
        return builder
                .dataSource(dataSource)
                .packages("com.orderapp.partnerservice.entity.partnerdb"
                       )
                .persistenceUnit("partnerPU")
                .build();
    }

    @Primary
    @Bean(name = "partnerTransactionManager")
    public PlatformTransactionManager partnerTransactionManager(
            @Qualifier("partnerEntityManagerFactory") EntityManagerFactory emf
    ) {
        return new JpaTransactionManager(emf);
    }
}
