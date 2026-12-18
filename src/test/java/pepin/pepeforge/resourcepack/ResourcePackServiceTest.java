package pepin.pepeforge.resourcepack;

import org.junit.jupiter.api.Test;

import java.util.HexFormat;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourcePackServiceTest {

    @Test
    void buildsTheVersionedGitHubReleaseUrl() {
        assertEquals(
                "https://github.com/mazurpiotr/pepeforge/releases/download/v1.4.1/PepeForge-ResourcePack.zip",
                ResourcePackService.buildPackUrl("1.4.1"));
    }

    @Test
    void parsesSha1SidecarWithOptionalFilename() {
        byte[] expected = HexFormat.of().parseHex("b66705d9a4cac6f38bdbacc511bed059da120705");

        assertArrayEquals(expected, ResourcePackService.parseSha1(
                "b66705d9a4cac6f38bdbacc511bed059da120705  PepeForge-ResourcePack.zip\n"));
    }

    @Test
    void metadataGeneratedForAnOlderReleaseIsStale() {
        assertTrue(ResourcePackService.isStaleGeneratedMetadata(metadata("1.4.1",
                ResourcePackService.buildPackUrl("1.4.1")), "1.5.0"));
        assertTrue(ResourcePackService.isStaleGeneratedMetadata(metadata("1.4.1\t", null), "1.5.0"));
    }

    @Test
    void currentOrCustomMetadataIsKept() {
        assertFalse(ResourcePackService.isStaleGeneratedMetadata(metadata("1.5.0",
                ResourcePackService.buildPackUrl("1.5.0")), "1.5.0"));
        assertFalse(ResourcePackService.isStaleGeneratedMetadata(metadata("1.4.1",
                "https://example.com/packs/PepeForge-ResourcePack.zip"), "1.5.0"));
        assertFalse(ResourcePackService.isStaleGeneratedMetadata(metadata(null,
                ResourcePackService.buildPackUrl("1.4.1")), "1.5.0"));
    }

    private static Properties metadata(String version, String url) {
        Properties properties = new Properties();
        if (version != null) {
            properties.setProperty("version", version);
        }
        if (url != null) {
            properties.setProperty("url", url);
        }
        return properties;
    }

    @Test
    void rejectsMalformedSha1Sidecar() {
        assertThrows(IllegalArgumentException.class, () -> ResourcePackService.parseSha1("not-a-sha1"));
        assertThrows(IllegalArgumentException.class, () -> ResourcePackService.parseSha1(
                "b66705d9a4cac6f38bdbacc511bed059da12070"));
    }
}
