package com.example.transactionmcp.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseConfig {
    @Bean
    @ConfigurationProperties("app.datasource.mysql")
    public HikariDataSource mysqlDataSource() {
        return readOnlyPool("mysql-reader");
    }

    @Bean
    @ConfigurationProperties("app.datasource.postgres")
    public HikariDataSource postgresDataSource() {
        return readOnlyPool("postgres-reader");
    }

    @Bean
    public JdbcTemplate mysqlJdbc(@Qualifier("mysqlDataSource") HikariDataSource ds) {
        return jdbc(ds);
    }

    @Bean
    public JdbcTemplate postgresJdbc(@Qualifier("postgresDataSource") HikariDataSource ds) {
        return jdbc(ds);
    }

    private HikariDataSource readOnlyPool(String name) {
        HikariDataSource ds = new HikariDataSource();
        ds.setPoolName(name);
        ds.setReadOnly(true);
        ds.setMaximumPoolSize(4);
        ds.setMinimumIdle(0);
        ds.setConnectionTimeout(5000);
        ds.setInitializationFailTimeout(-1);
        return ds;
    }

    private JdbcTemplate jdbc(HikariDataSource ds) {
        JdbcTemplate jdbc = new JdbcTemplate(ds);
        jdbc.setQueryTimeout(5);
        return jdbc;
    }
}
