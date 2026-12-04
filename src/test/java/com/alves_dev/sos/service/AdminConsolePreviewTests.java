package com.alves_dev.sos.service;

import com.alves_dev.sos.config.ServerConfig;
import com.alves_dev.sos.config.TemporaryUrlConfig;
import com.alves_dev.sos.model.FileMetadata;
import com.alves_dev.sos.repository.BucketPermissionRepository;
import com.alves_dev.sos.repository.ClientRepository;
import com.alves_dev.sos.repository.FileMetadataRepository;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminConsolePreviewTests {

    @Test
    void allowsSvgForAuthenticatedConsolePreview() {
        FileMetadataService metadataService = mock(FileMetadataService.class);
        FileContentService contentService = mock(FileContentService.class);
        FileMetadata file = mock(FileMetadata.class);
        byte[] svg = "<svg xmlns=\"http://www.w3.org/2000/svg\"/>".getBytes();
        when(metadataService.findByFileIdOrThrow("svg-file")).thenReturn(file);
        when(file.getMimeType()).thenReturn("image/svg+xml");
        when(contentService.load(file)).thenReturn(svg);

        AdminConsoleService service = new AdminConsoleService(
                mock(BucketService.class), mock(ClientManagementService.class), mock(ClientRepository.class),
                mock(BucketPermissionRepository.class), mock(FileMetadataRepository.class), metadataService,
                mock(FileStorageService.class), mock(FileContentCacheService.class), contentService,
                mock(FileV2Service.class), mock(TemporaryUrlService.class),
                new TemporaryUrlConfig("a-test-secret-that-is-long-enough", Duration.ofMinutes(5), Duration.ofDays(30)),
                new ServerConfig("https://storage.example"), mock(RemoteFileDownloadService.class));

        assertThat(service.preview("svg-file")).isEqualTo(svg);
    }
}
