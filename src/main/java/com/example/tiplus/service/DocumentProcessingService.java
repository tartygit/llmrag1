package com.example.tiplus.service;

import com.example.tiplus.model.TiplusDocument;
import com.example.tiplus.model.iso20022.Pain002Response;
import com.example.tiplus.repository.TiplusDocumentRepository;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Service
public class DocumentProcessingService {

    @Value("${tiplus.output.folder}")
    private String outputFolder;

    @Value("${tiplus.archive.folder:archive_folder}")
    private String archiveFolder;

    private final TiplusDocumentRepository documentRepository;
    private final XmlMapper xmlMapper;

    @Autowired
    public DocumentProcessingService(TiplusDocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
        this.xmlMapper = new XmlMapper();
    }

    public void processFile(File file) throws IOException {
        String content = Files.readString(file.toPath());

        // Save to Database
        TiplusDocument doc = new TiplusDocument();
        doc.setFileName(file.getName());
        doc.setContent(content);
        doc.setStatus("PROCESSED");
        doc.setProcessedTimestamp(LocalDateTime.now());
        documentRepository.save(doc);

        // Generate ISO20022 Response
        generateResponse(file.getName(), doc.getId());

        // Move to archive folder
        File archiveDir = new File(archiveFolder);
        if (!archiveDir.exists()) archiveDir.mkdirs();

        File archivedFile = new File(archiveDir, file.getName() + "." + System.currentTimeMillis());
        Files.move(file.toPath(), archivedFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    private void generateResponse(String originalFileName, Long docId) throws IOException {
        Pain002Response response = new Pain002Response();

        Pain002Response.GroupHeader header = new Pain002Response.GroupHeader();
        header.setMessageId("MSG-" + UUID.randomUUID());
        header.setCreationDateTime(new Date());

        Pain002Response.OriginalGroupInformationAndStatus groupInf = new Pain002Response.OriginalGroupInformationAndStatus();
        groupInf.setOriginalMessageId(originalFileName);
        groupInf.setOriginalMessageNameId("TIPLUS_DOC_" + docId);
        groupInf.setGroupStatus("ACTC"); // Accepted Technical Validation

        Pain002Response.CustomerPaymentStatusReport report = new Pain002Response.CustomerPaymentStatusReport();
        report.setGroupHeader(header);
        report.setOriginalGroupInformationAndStatus(groupInf);

        response.setReport(report);

        File outDir = new File(outputFolder);
        if (!outDir.exists()) outDir.mkdirs();

        File responseFile = new File(outDir, "RESP_" + originalFileName + ".xml");
        xmlMapper.writeValue(responseFile, response);
    }
}
