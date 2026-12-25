package com.prisme.documents.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class ContentTypeDetectorTest {

    @Test
    void detectsPdfFromItsSignature() {
        assertThat(ContentTypeDetector.detect("%PDF-1.7 ...".getBytes(StandardCharsets.US_ASCII)))
                .contains("application/pdf");
    }

    @Test
    void detectsPngAndJpeg() {
        byte[] png = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00};
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};

        assertThat(ContentTypeDetector.detect(png)).contains("image/png");
        assertThat(ContentTypeDetector.detect(jpeg)).contains("image/jpeg");
    }

    @Test
    void ignoresTheFileExtensionAndRejectsUnknownContent() {
        byte[] executable = {0x4D, 0x5A, (byte) 0x90, 0x00};

        assertThat(ContentTypeDetector.detect(executable)).isEmpty();
        assertThat(ContentTypeDetector.detect(new byte[0])).isEmpty();
    }
}
