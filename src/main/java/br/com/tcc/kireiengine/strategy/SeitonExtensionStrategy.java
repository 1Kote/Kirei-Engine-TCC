package br.com.tcc.kireiengine.strategy;

import br.com.tcc.kireiengine.config.model.Configuration;
import br.com.tcc.kireiengine.config.model.SeitonRule;
import br.com.tcc.kireiengine.service.ConfigurationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@Component
public class SeitonExtensionStrategy implements RuleStrategy
{
    private static final Logger logger = LoggerFactory.getLogger(SeitonExtensionStrategy.class);

    @Autowired
    private ConfigurationService configurationService;

    @Override
    public void apply(Path filePath)
    {
        Configuration config = configurationService.getCurrentConfiguration();
        if (config == null) return;

        String extension = getFileExtension(filePath.toString()).orElse("");
        if(extension.isEmpty())
        {
            return;
        }

        for(SeitonRule rule : config.getSeitonRules())
        {
            if(rule.getExtensions().contains(extension))
            {
                logger.info("[SEITON STRATEGY] Regra '{}' corresponde ao arquivo {}. Movendo...", rule.getName(), filePath);
                moveFile(filePath, rule.getDestination());
                return;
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
                    logger.info("Subpasta de destino não existe. Criando: {}", destinationPath);
                    Files.createDirectories(destinationPath);
                }

                Path target = destinationPath.resolve(source.getFileName());

                if (Files.exists(target))
                {
                    target = generateUniqueFileName(target);
                    logger.info("Arquivo já existe no destino. Usando nome único: {}", target.getFileName());
                }

                Files.move(source, target);
                logger.info("SUCESSO: Arquivo '{}' movido para '{}'", source.getFileName(), target);
            }
            catch (SecurityException e)
            {
                logger.error("FALHA DE PERMISSÃO: Não foi possível mover '{}'. Verifique as permissões do sistema.", source, e);
            }
            catch (IOException e)
            {
                logger.error("FALHA DE I/O: Não foi possível mover '{}'. O arquivo pode estar em uso ou o disco cheio.", source, e);
            }
            catch (Exception e)
            {
                logger.error("FALHA INESPERADA: Ocorreu um erro não previsto ao mover o arquivo '{}'.", source, e);
            }
        });
    }

    private Path generateUniqueFileName(Path target)
    {
        String fileName = target.getFileName().toString();
        String baseName;
        String extension;

        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0)
        {
            baseName = fileName.substring(0, dotIndex);
            extension = fileName.substring(dotIndex);
        }
        else
        {
            baseName = fileName;
            extension = "";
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