package com.foacraft.cloudnet.archives;

import com.foacraft.cloudnet.archives.command.ArchivesCommand;
import com.foacraft.cloudnet.archives.config.ConfigManager;
import com.foacraft.cloudnet.archives.listener.ArchivesListener;
import eu.cloudnetservice.driver.event.EventManager;
import eu.cloudnetservice.driver.module.ModuleLifeCycle;
import eu.cloudnetservice.driver.module.ModuleTask;
import eu.cloudnetservice.driver.module.driver.DriverModule;
import eu.cloudnetservice.driver.template.TemplateStorageProvider;
import eu.cloudnetservice.node.command.CommandProvider;
import jakarta.inject.Singleton;
import lombok.Getter;
import lombok.NonNull;

import java.io.IOException;

/**
 * CloudNet-Archives
 * com.foacraft.cloudnet.archives.CloudArchivesModule
 *
 * @author scorez
 * @since 9/9/25 02:10.
 */
@Singleton
public class CloudArchivesModule extends DriverModule {

    @Getter
    private ConfigManager configManager;
    private EventManager eventManager;

    @ModuleTask(order = 10, lifecycle = ModuleLifeCycle.LOADED)
    public void loadModule(
            @NonNull EventManager eventManager,
            @NonNull CommandProvider commandProvider,
            @NonNull ConfigManager configManager
    ) {
        this.eventManager = eventManager;
        this.configManager = configManager;
        eventManager.registerListeners(new ArchivesListener(configManager));
        commandProvider.register(ArchivesCommand.class);

        try {
            this.configManager.loadConfigs();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
