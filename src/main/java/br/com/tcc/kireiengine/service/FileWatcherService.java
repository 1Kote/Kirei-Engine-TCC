package br.com.tcc.kireiengine.service;

import br.com.tcc.kireiengine.config.model.Configuration;
import br.com.tcc.kireiengine.strategy.RuleStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Serviço Spring Boot para monitoramento de arquivos em tempo real (Seiton)
 */
@Service
public class FileWatcherService
{
    private static final Logger logger = LoggerFactory.getLogger(FileWatcherService.class);

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private List<RuleStrategy> ruleStrategies;

    private final Map<WatchKey, Path> watchKeyToPath = new HashMap<>();
    private volatile boolean running = false;
    private WatchService watchService;
    private Thread watcherThread;

    /**
     * Inicia monitoramento de arquivos
     */
    public synchronized void startWatching()
    {
        if (running)
        {
            logger.warn("FileWatcher já está em execução");
            return;
        }

        try
        {
            Configuration config = configurationService.loadConfiguration();
            watchService = FileSystems.getDefault().newWatchService();

            //Registra diretórios para monitoramento
            for (String folderPath : config.getMonitorFolders())
            {
                Path path = Paths.get(folderPath);
                if (Files.isDirectory(path))
                {
                    WatchKey key = path.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);
                    watchKeyToPath.put(key, path);
                    logger.info("Monitorando diretório: {}", path);
                }
            }

            running = true;

            //Thread de monitoramento
            watcherThread = new Thread(this::monitoringLoop, "FileWatcher-Thread");
            watcherThread.start();

            logger.info("FileWatcher iniciado com sucesso");

        }
        catch (Exception e)
        {
            logger.error("Erro ao iniciar FileWatcher", e);
            running = false;
        }
    }

    /**
     * Para o monitoramento
     */
    public synchronized void stopWatching()
    {
        if (!running) return;

        logger.info("Parando FileWatcher...");
        running = false;

        if (watcherThread != null)
        {
            watcherThread.interrupt();
        }

        if (watchService != null)
        {
            try
            {
                watchService.close();
            }
            catch (IOException e)
            {
                logger.error("Erro ao fechar WatchService", e);
            }
        }
    }

    /**
     * Loop principal de monitoramento
     */
    private void monitoringLoop()
    {
        while (running)
        {
            try
            {
                WatchKey key = watchService.take();
                Path directory = watchKeyToPath.get(key);

                if (directory == null)
                {
                    key.reset();
                    continue;
                }

                //Processa eventos
                for (WatchEvent<?> event : key.pollEvents())
                {
                    if (event.kind() == StandardWatchEventKinds.ENTRY_CREATE)
                    {
                        handleFileCreated(event, directory);
                    }
                }

                boolean valid = key.reset();
                if (!valid)
                {
                    watchKeyToPath.remove(key);
                }

            }
            catch (InterruptedException e)
            {
                Thread.currentThread().interrupt();
                break;
            }
            catch (Exception e)
            {
                logger.error("Erro no loop de monitoramento", e);
            }
        }

        logger.info("Loop de monitoramento encerrado");
    }

    /**
     * Processa criação de arquivo
     */
    private void handleFileCreated(WatchEvent<?> event, Path directory)
    {
        try
        {
            Thread.sleep(500); //Aguarda escrita completa

            Path fullPath = directory.resolve((Path) event.context());

            if (!Files.isRegularFile(fullPath))
            {
                return;
            }

            logger.info("Processando arquivo: {}", fullPath);

            //Aplica strategies registradas
            for (RuleStrategy strategy : ruleStrategies)
            {
                strategy.apply(fullPath);
            }

        }
        catch (Exception e)
        {
            logger.error("Erro processando arquivo", e);
        }
    }

    public boolean isRunning()
    {
        return running;
    }

    @PreDestroy
    public void cleanup()
    {
        stopWatching();
    }
}