package com.example.tiplus.scheduler;

import com.example.tiplus.service.DocumentProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;

@Component
public class DocumentWatcher {

    @Value("${tiplus.input.folder}")
    private String inputFolder;

    private final DocumentProcessingService documentProcessingService;

    @Autowired
    public DocumentWatcher(DocumentProcessingService documentProcessingService) {
        this.documentProcessingService = documentProcessingService;
    }

    @Scheduled(fixedDelay = 5000)
    public void watchFolder() {
        File folder = new File(inputFolder);
        File[] files = folder.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    try {
                        documentProcessingService.processFile(file);
                        System.out.println("Processed file: " + file.getName());
                    } catch (IOException e) {
                        System.err.println("Error processing file: " + file.getName() + " - " + e.getMessage());
                    }
                }
            }
        }
    }
}
