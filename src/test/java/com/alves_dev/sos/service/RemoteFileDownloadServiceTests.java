package com.alves_dev.sos.service;

import com.alves_dev.sos.config.StorageConfig;
import com.alves_dev.sos.util.FilenameNormalizer;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RemoteFileDownloadServiceTests {

    private final RemoteFileDownloadService service = new RemoteFileDownloadService(
            new StorageConfig("/tmp/storage", 50L * 1024 * 1024, null, null, null),
            new FilenameNormalizer());

    @Test
    void acceptsPublicHttpAndHttpsUrlsOnStandardPorts() {
        assertThat(service.validatePublicHttpUri(URI.create("https://example.com/image.png")))
                .hasHost("example.com");
        assertThat(service.validatePublicHttpUri(URI.create("http://example.com:80/image.png")))
                .hasHost("example.com");
    }

    @Test
    void rejectsUnsupportedSchemesCredentialsAndNonStandardPorts() {
        assertRejected("file:///etc/passwd");
        assertRejected("https://user:password@example.com/image.png");
        assertRejected("https://example.com:8443/image.png");
    }

    @Test
    void rejectsLoopbackAndPrivateDestinations() {
        assertRejected("http://127.0.0.1/image.png");
        assertRejected("http://10.0.0.1/image.png");
        assertRejected("http://localhost/image.png");
    }

    @Test
    void acceptsOnlyRasterImageMediaTypes() {
        assertThat(RemoteFileDownloadService.isRasterImageType("image/png; charset=binary")).isTrue();
        assertThat(RemoteFileDownloadService.isRasterImageType("image/jpeg")).isTrue();
        assertThat(RemoteFileDownloadService.isRasterImageType("image/svg+xml")).isFalse();
        assertThat(RemoteFileDownloadService.isRasterImageType("text/html")).isFalse();
    }

    @Test
    void rejectsReservedIpRanges() throws Exception {
        assertThat(RemoteFileDownloadService.isPublicAddress(InetAddress.getByName("8.8.8.8"))).isTrue();
        assertThat(RemoteFileDownloadService.isPublicAddress(InetAddress.getByName("192.168.1.10"))).isFalse();
        assertThat(RemoteFileDownloadService.isPublicAddress(InetAddress.getByName("169.254.169.254"))).isFalse();
        assertThat(RemoteFileDownloadService.isPublicAddress(InetAddress.getByName("2001:db8::1"))).isFalse();
    }

    private void assertRejected(String url) {
        assertThatThrownBy(() -> service.validatePublicHttpUri(URI.create(url)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
