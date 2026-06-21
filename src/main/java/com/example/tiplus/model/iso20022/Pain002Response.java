package com.example.tiplus.model.iso20022;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;

import java.util.Date;

@Data
@JacksonXmlRootElement(localName = "Document", namespace = "urn:iso:std:iso:20022:tech:xsd:pain.002.001.10")
public class Pain002Response {
    @JacksonXmlProperty(localName = "CstmrPmtStsRpt")
    private CustomerPaymentStatusReport report;

    @Data
    public static class CustomerPaymentStatusReport {
        @JacksonXmlProperty(localName = "GrpHdr")
        private GroupHeader groupHeader;

        @JacksonXmlProperty(localName = "OrgnlGrpInfAndSts")
        private OriginalGroupInformationAndStatus originalGroupInformationAndStatus;
    }

    @Data
    public static class GroupHeader {
        @JacksonXmlProperty(localName = "MsgId")
        private String messageId;

        @JacksonXmlProperty(localName = "CreDtTm")
        private Date creationDateTime;
    }

    @Data
    public static class OriginalGroupInformationAndStatus {
        @JacksonXmlProperty(localName = "OrgnlMsgId")
        private String originalMessageId;

        @JacksonXmlProperty(localName = "OrgnlMsgNmId")
        private String originalMessageNameId;

        @JacksonXmlProperty(localName = "GrpSts")
        private String groupStatus;
    }
}
