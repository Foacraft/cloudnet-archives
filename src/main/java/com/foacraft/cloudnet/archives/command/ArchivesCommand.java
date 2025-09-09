package com.foacraft.cloudnet.archives.command;


import com.foacraft.cloudnet.archives.CloudArchivesModule;
import com.foacraft.cloudnet.archives.config.ConfigManager;
import eu.cloudnetservice.node.command.annotation.CommandAlias;
import eu.cloudnetservice.node.command.annotation.Description;
import eu.cloudnetservice.node.command.source.CommandSource;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.NonNull;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/**
 * CloudNet-Archives
 * com.foacraft.cloudnet.archives.command.ArchivesCommand
 *
 * @author scorez
 * @since 9/9/25 02:10.
 */
@Singleton
@CommandAlias({"archive", "archives"})
@Permission("archive.command")
@Description("Manages LocalTemplate versions.")
public class ArchivesCommand {

    private CloudArchivesModule cloudArchivesModule;
    private ConfigManager configManager;

    @Inject
    public ArchivesCommand(
        @NonNull CloudArchivesModule cloudArchivesModule,
        @NonNull ConfigManager configManager
    ) {
        this.cloudArchivesModule = cloudArchivesModule;
        this.configManager = configManager;
    }

    @Command("archives reload")
    public void reload(@NotNull CommandSource source) {
        try {
            this.configManager.loadConfigs();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        source.sendMessage("CloudArchives was reloaded!");
    }
}