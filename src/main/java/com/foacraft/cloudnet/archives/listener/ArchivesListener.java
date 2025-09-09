package com.foacraft.cloudnet.archives.listener;

import com.foacraft.cloudnet.archives.config.ConfigManager;
import eu.cloudnetservice.driver.event.EventListener;
import eu.cloudnetservice.driver.service.ServiceLifeCycle;
import eu.cloudnetservice.modules.bridge.BridgeServiceHelper;
import eu.cloudnetservice.node.event.service.CloudServicePreForceStopEvent;
import eu.cloudnetservice.node.event.service.CloudServicePreLifecycleEvent;
import eu.cloudnetservice.node.service.CloudService;
import lombok.NonNull;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * CloudNet-Archives
 * com.foacraft.cloudnet.archives.listener.ArchivesListener
 *
 * @author scorez
 * @since 9/9/25 02:10.
 */
public class ArchivesListener {

    private final ConfigManager configManager;

    public ArchivesListener(
        @NonNull ConfigManager configManager
    ) {
        this.configManager = configManager;
    }

    @EventListener
    public void handleServiceStop(@NonNull CloudServicePreLifecycleEvent event) {
        var lifecycle = event.targetLifecycle();
        if (lifecycle == ServiceLifeCycle.STOPPED || lifecycle == ServiceLifeCycle.DELETED) {
            try {
                this.archiveFiles(event.service());
                this.configManager.printMessage(event.service());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void archiveFiles(@NonNull CloudService service) throws IOException {
        var serviceBaseDir = service.directory();
        var archivePath = configManager.archivePath(service);
        
        // ensure archive directory exists
        Files.createDirectories(archivePath.getParent());
        
        // collect all matches file (use Set to avoid duplicates)
        Set<Path> matchedFilesSet = new HashSet<>();
        for (String pattern : configManager.getIncludeFiles()) {
            matchedFilesSet.addAll(findMatchingFiles(serviceBaseDir, pattern));
        }
        List<Path> matchedFiles = new ArrayList<>(matchedFilesSet);
        
        // create the zip file
        if (!matchedFiles.isEmpty()) {
            try (var zipOut = new ZipOutputStream(Files.newOutputStream(archivePath))) {
                for (Path file : matchedFiles) {
                    addFileToZip(zipOut, serviceBaseDir, file);
                }
            }
        }
    }
    
    private List<Path> findMatchingFiles(Path baseDir, String globPattern) throws IOException {
        List<Path> matchedFiles = new ArrayList<>();
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + globPattern);
        
        if (Files.exists(baseDir)) {
            Files.walkFileTree(baseDir, new SimpleFileVisitor<>() {
                @Override
                public @NonNull FileVisitResult visitFile(@NonNull Path file, @NonNull BasicFileAttributes attrs) {
                    Path relativePath = baseDir.relativize(file);
                    if (matcher.matches(relativePath)) {
                        matchedFiles.add(file);
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        }
        
        return matchedFiles;
    }
    
    private void addFileToZip(ZipOutputStream zipOut, Path baseDir, Path file) throws IOException {
        Path relativePath = baseDir.relativize(file);
        ZipEntry entry = new ZipEntry(relativePath.toString().replace('\\', '/'));
        zipOut.putNextEntry(entry);
        Files.copy(file, zipOut);
        zipOut.closeEntry();
    }
}
