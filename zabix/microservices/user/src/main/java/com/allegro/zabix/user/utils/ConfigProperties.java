package com.allegro.zabix.user.utils;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.allegro.zabix.user.exceptions.UnreachableResourceException;

import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * Class that reads application.properties and stores runtime arguments.
 */
@Component
@Accessors(fluent = true)
@Getter
@Slf4j
public class ConfigProperties
{
    private Environment env;

    public ConfigProperties(Environment env)
    {
        this.env = env;
    }

    // name of the file that contains postgres database password
    @Value("${secrets.postgres-password.filename}")
    private String databasePasswordFilename;

    /**
     * Returns the postgres database password.
     */
    public String databasePassword()
    {
        return readSecretFile(databasePasswordFilename);
    }

    // name of the file that contains jwt secret
    @Value("${secrets.jwt-secret.filename}")
    private String jwtSecretFilename;

    /**
     * Returns the jwt secret.
     */
    public String jwtSecret()
    {
        return readSecretFile(jwtSecretFilename);
    }

    // name of the file that contains automation password
    @Value("${secrets.automation-password.filename}")
    private String automationPasswordFilename;

    /**
     * Returns the automation password.
     */
    public String automationPassword()
    {
        return readSecretFile(automationPasswordFilename);
    }

    // name of the file that contains default admin password
    @Value("${secrets.admin-password.filename}")
    private String adminPasswordFilename;

    /**
     * Returns the default admin password.
     */
    public String adminPassword()
    {
        return readSecretFile(adminPasswordFilename);
    }

    // absolute path to the directory with files with secrets
    @Value("${secrets.directory}")
    private String secretsDirectory;

    // full Java class name of the database driver
    @Value("${database.driver}")
    private String databaseDriverClass;

    // database connection string
    @Value("${database.url}")
    private String databaseConnectionUrl;

    // database username
    @Value("${database.username}")
    private String databaseUser;

    // url of the card microservice
    @Value("${microservice.card.url}")
    private String microserviceCardUrl;

    // fetch page size, how many entries to fetch in one request
    @Value("${database.page-size}")
    private Integer pageSize;

    // id of the system automation user
    @Value("${database.user.automation.id}")
    private Integer automationId;

    // name of the system automation user
    @Value("${database.user.automation.name}")
    private String automationName;

    // email of the system automation user
    @Value("${database.user.automation.email}")
    private String automationEmail;

    // id of the default admin user
    @Value("${database.user.admin.id}")
    private Integer adminId;

    // name of the default admin user
    @Value("${database.user.admin.name}")
    private String adminName;

    // email of the default admin user
    @Value("${database.user.admin.email}")
    private String adminEmail;

    // time in minutes after which json web token expires
    @Value("${jwt.expire-minutes}")
    private Integer jwtExpireTimeInMinutes;

    /**
     * Returns Spring profiles the server was started with.
     */
    public List<String> getActiveProfiles()
    {
        return Arrays.asList(env.getActiveProfiles());
    }

    private String readSecretFile(String secretFileName)
    {
        Path secretPath = Paths.get(secretsDirectory, secretFileName);
        try
        {
            return FileUtils.readFile(secretPath).strip();
        }
        catch (IOException e)
        {
            log.error("Couldn't read secret from {}.", secretPath, e);
            throw new UnreachableResourceException("Couldn't read secret from " + secretPath + ".", e);
        }
    }
}
