package br.com.tcc.kireiengine.service;

import br.com.tcc.kireiengine.config.model.Configuration;
import br.com.tcc.kireiengine.strategy.ScheduledTaskStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScheduledTaskService
{
    private static final Logger logger = LoggerFactory.getLogger(ScheduledTaskService.class);

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private List<ScheduledTaskStrategy> scheduledStrategies;

    private boolean enabled = false;

    public void enable()
    {
        enabled = true;
        logger.info("Tarefas agendadas habilitadas");
    }

    public void disable()
    {
        enabled = false;
        logger.info("Tarefas agendadas desabilitadas");
    }

    @Scheduled(fixedRate = 1800000) // 30 minutos
    public void executeSeiriTasks()
    {
        if (!enabled) return;

        try
        {
            Configuration config = configurationService.getCurrentConfiguration();
            if (config == null || config.getSeiriConfig() == null || !config.getSeiriConfig().isEnabled())
            {
                return;
            }

            logger.info("[AGENDADOR] Executando tarefas Seiri...");

            for (ScheduledTaskStrategy strategy : scheduledStrategies)
            {
                if (strategy.getClass().getSimpleName().contains("Seiri"))
                {
                    strategy.execute(config);
                }
            }
        }
        catch (Exception e)
        {
            logger.error("Erro executando tarefas Seiri", e);
        }
    }

    @Scheduled(fixedRate = 7200000) // 2 horas
    public void executeSeisoTasks()
    {
        if (!enabled) return;

        try
        {
            Configuration config = configurationService.getCurrentConfiguration();
            if (config == null || config.getSeisoConfig() == null || !config.getSeisoConfig().isEnabled())
            {
                return;
            }

            logger.info("[AGENDADOR] Executando tarefas Seiso...");

            for (ScheduledTaskStrategy strategy : scheduledStrategies)
            {
                if (strategy.getClass().getSimpleName().contains("Seiso"))
                {
                    strategy.execute(config);
                }
            }
        }
        catch (Exception e)
        {
            logger.error("Erro executando tarefas Seiso", e);
        }
    }

    @Scheduled(fixedRate = 21600000) // 6 horas
    public void executeDuplicateDetection()
    {
        if (!enabled) return;

        try
        {
            Configuration config = configurationService.getCurrentConfiguration();
            if (config == null || config.getDuplicateDetectionConfig() == null || !config.getDuplicateDetectionConfig().isEnabled())
            {
                return;
            }

            logger.info("[AGENDADOR] Executando detecção de duplicados...");

            for (ScheduledTaskStrategy strategy : scheduledStrategies)
            {
                if (strategy.getClass().getSimpleName().contains("Duplicate"))
                {
                    strategy.execute(config);
                }
            }
        }
        catch (Exception e)
        {
            logger.error("Erro executando detecção de duplicados", e);
        }
    }
}