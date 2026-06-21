package com.example.tiplus.service;

import com.example.tiplus.model.TiplusDocument;
import com.example.tiplus.repository.TiplusDocumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class DocumentProcessingServiceTest {

    @Autowired
    private DocumentProcessingService documentProcessingService;

    @Autowired
    private TiplusDocumentRepository documentRepository;

    @Value("${tiplus.input.folder}")
    private String inputFolder;

    @Value("${tiplus.output.folder}")
    private String outputFolder;

    @Value("${tiplus.archive.folder:archive_folder}")
    private String archiveFolder;

    @BeforeEach
    public void setup() throws IOException {
        documentRepository.deleteAll();

        new File(inputFolder).mkdirs();
        new File(outputFolder).mkdirs();
        new File(archiveFolder).mkdirs();

        cleanFolder(new File(inputFolder));
        cleanFolder(new File(outputFolder));
        cleanFolder(new File(archiveFolder));
    }

    private void cleanFolder(File folder) {
        File[] files = folder.listFiles();
        if (files != null) {
            for (File f : files) f.delete();
        }
    }

    @Test
    public void testProcessFile() throws IOException {
        String fileName = "test_doc.txt";
        File testFile = new File(inputFolder, fileName);
        Files.writeString(testFile.toPath(), "Mock TIPlus Content");

        documentProcessingService.processFile(testFile);

        // Verify Database update
        List<TiplusDocument> docs = documentRepository.findAll();
        assertEquals(1, docs.size());
        assertEquals(fileName, docs.get(0).getFileName());

        // Verify Response file generation
        File responseFile = new File(outputFolder, "RESP_" + fileName + ".xml");
        assertTrue(responseFile.exists());

        // Verify Archival
        File archiveDir = new File(archiveFolder);
        File[] archivedFiles = archiveDir.listFiles();
        assertTrue(archivedFiles != null && archivedFiles.length == 1);
        assertTrue(archivedFiles[0].getName().startsWith(fileName));
    }
}
