package com.allegro.zabix.card.config;

import java.io.IOException;
import java.util.Optional;

import javax.sql.DataSource;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions;
import org.springframework.data.jdbc.core.mapping.JdbcMappingContext;
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;
import org.springframework.data.relational.RelationalManagedTypes;
import org.springframework.data.relational.core.mapping.NamingStrategy;
import org.springframework.stereotype.Component;

import com.allegro.zabix.card.utils.ConfigProperties;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Database configuration.
 */
@Configuration
@Component
@EnableJdbcRepositories("com.allegro.zabix.card.data")
public class DatabaseConfig extends AbstractJdbcConfiguration
{
    ConfigProperties configProperties;

    public DatabaseConfig(ConfigProperties configProperties)
    {
        this.configProperties = configProperties;
    }

    /**
     * Configures the connection to the database.
     */
    @ConfigurationProperties(prefix = "spring.datasource")
    @Bean
    @Primary
    public DataSource dataSource() throws IOException
    {
        String driver = configProperties.databaseDriverClass();
        String url = configProperties.databaseConnectionUrl();
        String username = configProperties.databaseUser();
        String password = configProperties.databasePassword();

        HikariDataSource dataSource = DataSourceBuilder.create().driverClassName(driver).url(url).username(username).password(password)
            .type(HikariDataSource.class).build();

        dataSource.setConnectionInitSql("SET SEARCH_PATH TO public");
        dataSource.addDataSourceProperty("stringtype", "unspecified");

        return dataSource;
    }

    /**
     * Configures JDBC mappings - mainly for the lowercase naming strategy.
     */
    @Bean
    @Override
    public JdbcMappingContext jdbcMappingContext(
        Optional<NamingStrategy> namingStrategy, JdbcCustomConversions customConversions, RelationalManagedTypes jdbcManagedTypes
    )
    {
        JdbcMappingContext mappingContext = new JdbcMappingContext(new LowerCaseNamingStrategy());
        mappingContext.setSimpleTypeHolder(customConversions.getSimpleTypeHolder());
        mappingContext.setManagedTypes(jdbcManagedTypes);

        return mappingContext;
    }
}
