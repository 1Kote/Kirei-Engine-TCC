package br.com.tcc.kireiengine.spring;

import br.com.tcc.kireiengine.config.ConfigLoader;
import br.com.tcc.kireiengine.config.model.Configuration;
import br.com.tcc.kireiengine.service.FileWatcherService;
import br.com.tcc.kireiengine.service.ScheduledTaskService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Bean;

/**
 * Configuração Spring que integra o Kirei Engine com Spring Boot.
 * Mantém toda a estrutura original do projeto intacta.
 */
@org.springframework.context.annotation.Configuration
public class SpringConfiguration {

    private static final Logger logger = LogManager.getLogger(SpringConfiguration.class);
    private static final String CONFIG_FILE_PATH = "src/main/resources/config.json";

    /**
     * Cria o bean de Configuration usando o ConfigLoader existente.
     */
    @Bean
    public Configuration kireiConfiguration() {
        logger.info("Carregando configuração do Kirei Engine...");
        Configuration config = ConfigLoader.loadConfig(CONFIG_FILE_PATH);

        if (config == null) {
            logger.error("ERRO CRÍTICO: Falha ao carregar configuração!");
            throw new RuntimeException("Não foi possível carregar o arquivo de configuração");
        }

        logger.info("✓ Configuração carregada com sucesso!");
        logger.info("  - {} pastas para monitorar", config.getMonitorFolders().size());
        logger.info("  - {} regras de Seiton configuradas", config.getSeitonRules().size());

        return config;
    }

    /**
     * Cria o bean do ScheduledTaskService mantendo a implementação original.
     */
    @Bean
    public ScheduledTaskService scheduledTaskService(Configuration configuration) {
        logger.info("Criando serviço de tarefas agendadas...");
        return new ScheduledTaskService(configuration);
    }

    /**
     * Cria o bean do FileWatcherService mantendo a implementação original.
     */
    @Bean
    public FileWatcherService fileWatcherService(Configuration configuration) {
        logger.info("Criando serviço de monitoramento de arquivos...");
        return new FileWatcherService(configuration);
    }
}