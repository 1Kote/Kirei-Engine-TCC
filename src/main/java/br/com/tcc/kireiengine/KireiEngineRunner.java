package br.com.tcc.kireiengine;

import br.com.tcc.kireiengine.config.model.Configuration;
import br.com.tcc.kireiengine.service.FileWatcherService;
import br.com.tcc.kireiengine.service.ScheduledTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Component que inicia os serviços do Kirei Engine após o Spring Boot carregar.
 */
@Component
public class KireiEngineRunner implements ApplicationRunner {

    private static final Logger logger = LogManager.getLogger(KireiEngineRunner.class);

    @Autowired
    private Configuration configuration;

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @Autowired
    private FileWatcherService fileWatcherService;

    private ExecutorService executorService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        logger.info("========================================");
        logger.info("  Iniciando serviços do Kirei Engine   ");
        logger.info("========================================");

        // Valida a configuração
        if (!validateConfiguration(configuration)) {
            logger.error("Configuração inválida! Verifique os erros acima.");
            throw new RuntimeException("Configuração inválida");
        }

        logger.info("✓ Configuração validada com sucesso!");
        logger.info("✓ {} regras de Seiton encontradas", configuration.getSeitonRules().size());
        logger.info("✓ {} pastas sendo monitoradas", configuration.getMonitorFolders().size());

        // Registra shutdown hook
        registerShutdownHook();

        // Inicia o agendador de tarefas
        scheduledTaskService.startScheduler();
        logger.info("✓ Serviço de tarefas agendadas iniciado");

        // Inicia o monitoramento em uma thread separada
        executorService = Executors.newSingleThreadExecutor();
        executorService.submit(() -> {
            logger.info("✓ Iniciando monitoramento de arquivos...");
            fileWatcherService.startWatching();
        });

        logger.info("========================================");
        logger.info("  Kirei Engine está rodando!           ");
        logger.info("  Pressione CTRL+C para encerrar       ");
        logger.info("========================================");
    }

    private boolean validateConfiguration(Configuration config) {
        logger.debug("Validando configuração...");
        boolean isValid = true;

        // Valida pastas de monitoramento
        if (config.getMonitorFolders() == null || config.getMonitorFolders().isEmpty()) {
            logger.error("ERRO: Nenhuma pasta configurada para monitoramento");
            isValid = false;
        }

        // Valida regras de Seiton
        if (config.getSeitonRules() == null || config.getSeitonRules().isEmpty()) {
            logger.warn("AVISO: Nenhuma regra de Seiton configurada");
        }

        return isValid;
    }

    private void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("========================================");
            logger.info("  Encerrando Kirei Engine...           ");
            logger.info("========================================");

            if (fileWatcherService != null) {
                fileWatcherService.stopWatching();
            }

            if (scheduledTaskService != null) {
                scheduledTaskService.stopScheduler();
            }

            if (executorService != null) {
                executorService.shutdown();
            }

            logger.info("Kirei Engine encerrado com sucesso!");
        }));
    }
}