package br.com.tcc.kireiengine.strategy;

import br.com.tcc.kireiengine.config.model.CleanTemporaryFoldersRule;
import br.com.tcc.kireiengine.config.model.Configuration;
import br.com.tcc.kireiengine.config.model.SeisoConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Set;

@Component
public class SeisoTempFoldersStrategy implements ScheduledTaskStrategy
{
    private static final Logger logger = LoggerFactory.getLogger(SeisoTempFoldersStrategy.class);

    private static final Set<String> PROTECTED_PATHS = Set.of(
            "/System", "/Library", "/usr", "/bin", "/sbin", "/private",
            "com.apple.", "com.google.", "com.microsoft."
    );

    @Override
    public void execute(Configuration config)
    {
        SeisoConfig seisoConfig = config.getSeisoConfig();

        if (seisoConfig == null || !seisoConfig.isEnabled() ||
                seisoConfig.getRules() == null ||
                seisoConfig.getRules().getCleanTemporaryFolders() == null)
        {
            logger.debug("SEISO STRATEGY: Limpeza de pastas temporárias não configurada.");
            return;
        }

        CleanTemporaryFoldersRule rule = seisoConfig.getRules().getCleanTemporaryFolders();

        if (!rule.isEnabled())
        {
            logger.info("SEISO STRATEGY: Limpeza de pastas temporárias desabilitada.");
            return;
        }

        logger.info("[SEISO STRATEGY] Iniciando limpeza de pastas temporárias...");

        for (String folderPath : rule.getFolders())
        {
            cleanFolder(folderPath);
        }
    }

    private void cleanFolder(String folderPath)
    {
        Path path = Paths.get(folderPath);

        if (Files.notExists(path))
        {
            logger.warn("SEISO STRATEGY: Pasta não existe: {}", path);
            return;
        }

        if (isProtectedPath(folderPath))
        {
            logger.warn("SEISO STRATEGY: Pasta protegida ignorada: {}", path);
            return;
        }

        try
        {
            Files.walkFileTree(path, new SafeCleanupVisitor(path));
            logger.info("SEISO STRATEGY: Limpeza concluída: {}", path);
        }
        catch (AccessDeniedException e)
        {
            logger.warn("SEISO STRATEGY: Acesso negado para: {}", path);
        }
        catch (IOException e)
        {
            logger.error("SEISO STRATEGY: Erro ao limpar pasta {}: {}", path, e.getMessage());
        }
    }

    private boolean isProtectedPath(String path)
    {
        return PROTECTED_PATHS.stream().anyMatch(path::contains);
    }

    private static class SafeCleanupVisitor extends SimpleFileVisitor<Path>
    {
        private final Path rootPath;
        private final Logger logger = LoggerFactory.getLogger(SafeCleanupVisitor.class);

        public SafeCleanupVisitor(Path rootPath)
        {
            this.rootPath = rootPath;
        }

        @Override
        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException
        {
            try
            {
                if (!file.equals(rootPath))
                {
                    Files.delete(file);
                    logger.debug("SEISO: Arquivo deletado: {}", file);
                }
            }
            catch (AccessDeniedException e)
            {
                logger.debug("SEISO: Acesso negado: {}", file);
            }
            catch (IOException e)
            {
                logger.debug("SEISO: Erro deletando {}: {}", file, e.getMessage());
            }

            return FileVisitResult.CONTINUE;
        }

        @Override
        public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException
        {
            try
            {
                if (!dir.equals(rootPath) && isDirEmpty(dir))
                {
                    Files.delete(dir);
                    logger.debug("SEISO: Pasta deletada: {}", dir);
                }
            }
            catch (AccessDeniedException e)
            {
                logger.debug("SEISO: Acesso negado: {}", dir);
            }
            catch (IOException e)
            {
                logger.debug("SEISO: Erro deletando pasta {}: {}", dir, e.getMessage());
            }

            return FileVisitResult.CONTINUE;
        }

        @Override
        public FileVisitResult visitFileFailed(Path file, IOException exc) throws IOException
        {
            logger.debug("SEISO: Falha ao visitar: {}", file);
            return FileVisitResult.CONTINUE;
        }

        private boolean isDirEmpty(Path dir)
        {
            try (DirectoryStream<Path> dirStream = Files.newDirectoryStream(dir))
            {
                return !dirStream.iterator().hasNext();
            }
            catch (IOException e)
            {
                return false;
            }
        }
    }
}