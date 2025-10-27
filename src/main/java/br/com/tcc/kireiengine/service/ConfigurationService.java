package br.com.tcc.kireiengine.service;

import br.com.tcc.kireiengine.config.model.Configuration;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

@Service
public class ConfigurationService
{
    private static final Logger logger = LoggerFactory.getLogger(ConfigurationService.class);

    @Value("${kirei.config.path:src/main/resources/config.json}")
    private String configPath;

    private final Gson gson = new Gson();
    private Configuration currentConfiguration;

    public Configuration loadConfiguration() throws IOException
    {
        try (FileReader reader = new FileReader(configPath))
        {
            currentConfiguration = gson.fromJson(reader, Configuration.class);
            logger.info("Configuração carregada de: {}", configPath);
            return currentConfiguration;
        }
    }

    public void saveConfiguration(Configuration config) throws IOException
    {
        try (FileWriter writer = new FileWriter(configPath))
        {
            gson.toJson(config, writer);
            currentConfiguration = config;
            logger.info("Configuração salva em: {}", configPath);
        }
    }

    public Configuration getCurrentConfiguration()
    {
        return currentConfiguration;
    }
}