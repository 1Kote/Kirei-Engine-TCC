package br.com.tcc.kireiengine.strategy;

import br.com.tcc.kireiengine.config.model.Configuration;
import br.com.tcc.kireiengine.config.model.MoveFilesRule;
import br.com.tcc.kireiengine.config.model.SeiriConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Component
public class SeiriOldFilesStrategy implements ScheduledTaskStrategy
{
    private static final Logger logger = LoggerFactory.getLogger(SeiriOldFilesStrategy.class);

    @Override
    public void execute(Configuration config)
    {
        SeiriConfig seiriConfig = config.getSeiriConfig();

        if (seiriConfig == null || !seiriConfig.isEnabled() || seiriConfig.getRules() == null || seiriConfig.getRules().getMoveFilesNotAccessedForDays() == null)
        {
            logger.debug("SEIRI STRATEGY: Regra para mover arquivos antigos não está definida ou habilitada. Ignorando.");
            return;
        }

        MoveFilesRule rule = seiriConfig.getRules().getMoveFilesNotAccessedForDays();
        if (!rule.isEnabled())
        {
            logger.info("SEIRI STRATEGY: A regra para mover arquivos antigos está desabilitada.");
            return;
        }

        long daysInMillis = TimeUnit.DAYS.toMillis(rule.getDays());
        long currentTime = System.currentTimeMillis();

        logger.info("[SEIRI STRATEGY] Verificando arquivos não modificados há {} dias...", rule.getDays());

        for (String folderPath : config.getMonitorFolders())
        {
            try
            {
                Files.walk(Paths.get(folderPath))
                        .filter(Files::isRegularFile)
                        .forEach(path ->
                        {
                            try
                            {
                                long lastModifiedTime = Files.getLastModifiedTime(path).toMillis();
                                if ((currentTime - lastModifiedTime) > daysInMillis)
                                {
                                    logger.info("[SEIRI STRATEGY] Arquivo {} é considerado antigo. Movendo...", path);
                                    moveFile(path, rule.getDestination());
                                }
                            }
                            catch (IOException e)
                            {
                                logger.error("[SEIRI STRATEGY] Erro ao obter atributos do arquivo {}", path, e);
                            }
                        });
            }
            catch (IOException e)
            {
                logger.error("[SEIRI STRATEGY] Erro ao percorrer o diretório {}", folderPath, e);
            }
        }
    }

    private void moveFile(Path source, String baseDestinationFolder)
    {
        getFileExtension(source.toString()).ifPresent(extension ->
        {
            try
            {
                Path destinationPath = Paths.get(baseDestinationFolder, extension.toUpperCase());

                if (Files.notExists(destinationPath))
                {
                    Files.createDirectories(destinationPath);
                }

                Path target = destinationPath.resolve(source.getFileName());

                if (Files.exists(target))
                {
                    target = generateUniqueFileName(target);
                }

                Files.move(source, target);
                logger.info("SUCESSO: Arquivo '{}' movido para '{}'", source.getFileName(), target);
            }
            catch (Exception e)
            {
                logger.error("FALHA: Não foi possível mover o arquivo '{}'.", source, e);
            }
        });
    }

    private Path generateUniqueFileName(Path target)
    {
        String fileName = target.getFileName().toString();
        String baseName = fileName;
        String extension = "";
        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex > 0)
        {
            baseName = fileName.substring(0, dotIndex);
            extension = fileName.substring(dotIndex);
        }

        int counter = 1;
        Path uniqueTarget = target;
        while (Files.exists(uniqueTarget))
        {
            String uniqueName = baseName + "_" + counter + extension;
            uniqueTarget = target.getParent().resolve(uniqueName);
            counter++;
        }
        return uniqueTarget;
    }

    private Optional<String> getFileExtension(String fileName)
    {
        return Optional.ofNullable(fileName)
                .filter(f -> f.contains("."))
                .map(f -> f.substring(fileName.lastIndexOf(".") + 1).toLowerCase());
    }
}