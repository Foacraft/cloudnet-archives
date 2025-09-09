package com.foacraft.cloudnet.archives.config;

import com.electronwill.nightconfig.core.ConfigFormat;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.yaml.YamlFormat;
import com.foacraft.cloudnet.archives.CloudArchivesModule;
import eu.cloudnetservice.modules.bridge.BridgeServiceHelper;
import eu.cloudnetservice.node.service.CloudService;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * CloudNet-Archives
 * com.foacraft.cloudnet.archives.config.ConfigManager
 *
 * @author scorez
 * @since 9/9/25 02:10.
 */
@Singleton
public class ConfigManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigManager.class);

    @Getter
    private final CloudArchivesModule module;
    private final Path baseDir;

    @Getter
    private List<String> includeFiles;
    @Getter
    private String archiveDirectory;
    private String archiveFormat;
    private String archiveMessage;
    private String timeFormat;

    @Inject
    public ConfigManager(@NotNull CloudArchivesModule module) {
        this.module = module;
        this.baseDir = module.moduleWrapper().dataDirectory();
    }

    public void printMessage(CloudService service) {
        var path = archivePath(service);
        var message = BridgeServiceHelper.fillCommonPlaceholders(archiveMessage, null, service.serviceInfo())
                .replace("%path%", path.toString());
        
        // Replace %time% placeholder with formatted current time
        message = message.replace("%time%", formatCurrentTime());
        
        LOGGER.info(message);
    }
    
    private String formatCurrentTime() {
        try {
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(timeFormat);
            return now.format(formatter);
        } catch (Exception e) {
            // If time format is invalid, return a default format
            return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd-HHmmss"));
        }
    }

    public Path archivePath(@NonNull CloudService service) {
        var basePath = Path.of(archiveDirectory);
        return basePath.resolve(
            BridgeServiceHelper.fillCommonPlaceholders(archiveFormat, null, service.serviceInfo())
                    .replace("%time%", formatCurrentTime())
                    + ".zip"
        );
    }

    public void loadConfigs() throws IOException {
        var configPath = baseDir.resolve("config.yml");
        if (Files.notExists(baseDir)) {
            Files.createDirectories(baseDir);
            Files.createFile(configPath);
            try (InputStream in = CloudArchivesModule.class.getResourceAsStream("/config.yml")) {
                Files.copy(in, configPath, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        ConfigFormat format = YamlFormat.defaultInstance();
        var config = CommentedFileConfig.builder(configPath, format).build();
        config.load();
        this.includeFiles = config.get("includes-files");
        this.archiveDirectory = config.get("archive-directory");
        this.archiveFormat = config.get("archive-format");
        this.archiveMessage = config.get("archive-message");
        this.timeFormat = config.get("time-format");
    }

}
