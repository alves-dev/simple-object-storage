package com.alves_dev.sos.service;

import com.alves_dev.sos.config.ServerConfig;
import com.alves_dev.sos.config.TemporaryUrlConfig;
import com.alves_dev.sos.exception.FileNotFoundException;
import com.alves_dev.sos.model.Bucket;
import com.alves_dev.sos.model.BucketAction;
import com.alves_dev.sos.model.BucketPermission;
import com.alves_dev.sos.model.Client;
import com.alves_dev.sos.model.FileMetadata;
import com.alves_dev.sos.repository.BucketPermissionRepository;
import com.alves_dev.sos.repository.ClientRepository;
import com.alves_dev.sos.repository.FileMetadataRepository;
import com.alves_dev.sos.security.AuthenticatedClient;
import com.alves_dev.sos.service.ClientManagementService.CreatedClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@ConditionalOnProperty(prefix = "admin-ui", name = "enabled", havingValue = "true")
public class AdminConsoleService {

    private static final int BUCKET_PAGE_SIZE = 25;
    private static final int FILE_PAGE_SIZE = 24;

    private final BucketService bucketService;
    private final ClientManagementService clientManagementService;
    private final ClientRepository clientRepository;
    private final BucketPermissionRepository permissionRepository;
    private final FileMetadataRepository fileRepository;
    private final FileMetadataService metadataService;
    private final FileStorageService storageService;
    private final FileContentCacheService cacheService;
    private final FileContentService contentService;
    private final FileV2Service fileV2Service;
    private final TemporaryUrlService temporaryUrlService;
    private final TemporaryUrlConfig temporaryUrlConfig;
    private final ServerConfig serverConfig;
    private final RemoteFileDownloadService remoteFileDownloadService;

    public AdminConsoleService(BucketService bucketService, ClientManagementService clientManagementService,
                               ClientRepository clientRepository, BucketPermissionRepository permissionRepository,
                               FileMetadataRepository fileRepository, FileMetadataService metadataService,
                               FileStorageService storageService, FileContentCacheService cacheService,
                               FileContentService contentService, FileV2Service fileV2Service,
                               TemporaryUrlService temporaryUrlService, TemporaryUrlConfig temporaryUrlConfig,
                               ServerConfig serverConfig, RemoteFileDownloadService remoteFileDownloadService) {
        this.bucketService = bucketService;
        this.clientManagementService = clientManagementService;
        this.clientRepository = clientRepository;
        this.permissionRepository = permissionRepository;
        this.fileRepository = fileRepository;
        this.metadataService = metadataService;
        this.storageService = storageService;
        this.cacheService = cacheService;
        this.contentService = contentService;
        this.fileV2Service = fileV2Service;
        this.temporaryUrlService = temporaryUrlService;
        this.temporaryUrlConfig = temporaryUrlConfig;
        this.serverConfig = serverConfig;
        this.remoteFileDownloadService = remoteFileDownloadService;
    }

    public Page<BucketRow> buckets(int requestedPage) {
        var page = bucketService.list(PageRequest.of(Math.max(requestedPage, 0), BUCKET_PAGE_SIZE));
        return page.map(bucket -> new BucketRow(bucket, bucketService.countFiles(bucket)));
    }

    public Page<FileMetadata> files(String bucketName, int requestedPage) {
        Bucket bucket = bucketService.findOrThrow(bucketName);
        return metadataService.findByBucket(bucket.getName(),
                PageRequest.of(Math.max(requestedPage, 0), FILE_PAGE_SIZE));
    }

    public List<ClientView> clients() {
        return clientRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(client -> new ClientView(client.getClientId(), client.getName(),
                        client.isEnabled(), client.isAdmin(), client.getCreatedAt()))
                .toList();
    }

    public List<PermissionView> permissions(String bucketName) {
        Bucket bucket = bucketService.findOrThrow(bucketName);
        Map<String, String> clientNames = clientRepository.findAllByOrderByCreatedAtDesc().stream()
                .collect(java.util.stream.Collectors.toMap(Client::getClientId, Client::getName));
        return permissionRepository.findAllByBucketNameOrderByClientIdAsc(bucket.getName()).stream()
                .map(permission -> new PermissionView(permission.getClientId(),
                        clientNames.getOrDefault(permission.getClientId(), "Unknown client"),
                        permission.getActions() == null ? Set.of() : permission.getActions()))
                .toList();
    }

    public Bucket bucket(String name) {
        return bucketService.findOrThrow(name);
    }

    public String randomImageUrl(String bucketName) {
        Bucket bucket = bucketService.findOrThrow(bucketName);
        return serverConfig.baseUrl() + "/api/v2/buckets/" + bucket.getName() + "/random-image";
    }

    public void createBucket(String name, String ownerClientId, boolean privateByDefault) {
        Client owner = clientRepository.findByClientId(Client.normalizeClientId(ownerClientId))
                .orElseThrow(() -> new IllegalArgumentException("Select an existing client as bucket owner"));
        if (!owner.isEnabled()) {
            throw new IllegalArgumentException("A disabled client cannot own a bucket");
        }
        Bucket bucket = bucketService.createForAdmin(name, owner.getClientId());
        bucket.setPrivateByDefault(privateByDefault);
        bucketService.save(bucket);
    }

    public void setBucketEnabled(String name, boolean enabled) {
        Bucket bucket = bucketService.findOrThrow(name);
        bucket.setEnabled(enabled);
        bucketService.save(bucket);
    }

    public void setBucketPrivateByDefault(String name, boolean privateByDefault) {
        Bucket bucket = bucketService.findOrThrow(name);
        bucket.setPrivateByDefault(privateByDefault);
        bucketService.save(bucket);
    }

    public void deleteBucket(String name) {
        Bucket bucket = bucketService.findOrThrow(name);
        bucketService.deleteForAdmin(bucket.getName());
    }

    public void setPermissions(String bucketName, String clientId, Set<BucketAction> actions) {
        Bucket bucket = bucketService.findOrThrow(bucketName);
        String normalizedClientId = Client.normalizeClientId(clientId);
        if (clientRepository.findByClientId(normalizedClientId).isEmpty()) {
            throw new IllegalArgumentException("Client not found: " + normalizedClientId);
        }
        var existing = permissionRepository.findByClientIdAndBucketName(normalizedClientId, bucket.getName());
        if (actions.isEmpty()) {
            existing.ifPresent(permissionRepository::delete);
            return;
        }
        if (existing.isPresent()) {
            var permission = existing.get();
            permission.setActions(actions);
            permissionRepository.save(permission);
        } else {
            permissionRepository.save(new BucketPermission(normalizedClientId, bucket.getName(), actions));
        }
    }

    public CreatedClient createClient(String clientId, String name, boolean admin) {
        return clientManagementService.create(clientId, name, admin);
    }

    public void setClientEnabled(String clientId, boolean enabled) {
        Client client = clientRepository.findByClientId(Client.normalizeClientId(clientId))
                .orElseThrow(() -> new IllegalArgumentException("Client not found: " + clientId));
        client.setEnabled(enabled);
        clientRepository.save(client);
    }

    public FileV2Service.UploadResult upload(String bucketName, MultipartFile file, String filename,
                                             boolean isPublic, Map<String, Object> metadata,
                                             boolean metadataProvided, boolean forceReplace,
                                             boolean friendlyUrl) {
        Bucket bucket = bucketService.findOrThrow(bucketName);
        return fileV2Service.upload(file, bucket.getName(), filename, isPublic, metadata,
                metadataProvided, forceReplace, friendlyUrl,
                new AuthenticatedClient(bucket.getCreatedByClientId(), true));
    }

    public FileV2Service.UploadResult uploadFromUrl(String bucketName, String sourceUrl, String filename,
                                                    boolean isPublic, Map<String, Object> metadata,
                                                    boolean metadataProvided, boolean forceReplace,
                                                    boolean friendlyUrl) {
        var image = remoteFileDownloadService.download(sourceUrl);
        MultipartFile remoteFile = new DownloadedMultipartFile(image.filename(), image.contentType(), image.bytes());
        return upload(bucketName, remoteFile, filename, isPublic, metadata, metadataProvided,
                forceReplace, friendlyUrl);
    }

    public FileMetadata file(String fileId) {
        return metadataService.findByFileIdOrThrow(fileId);
    }

    public byte[] preview(String fileId) {
        FileMetadata file = file(fileId);
        if (file.getMimeType() == null || !file.getMimeType().startsWith("image/")) {
            throw new IllegalArgumentException("Only images can be previewed");
        }
        return contentService.load(file);
    }

    public String copyUrl(FileMetadata file) {
        String value = Boolean.TRUE.equals(file.getFriendlyUrlEnabled())
                ? file.getFilename() : file.getFileId();
        String url = serverConfig.baseUrl() + "/files/" + file.getBucket() + "/" + value;
        if (Boolean.TRUE.equals(file.getIsPublic())) {
            return url;
        }
        long duration = Math.max(temporaryUrlConfig.minDuration().toSeconds(),
                Math.min(900, temporaryUrlConfig.maxDuration().toSeconds()));
        String temporaryUrl = temporaryUrlService.create(file, duration).url();
        if (!Boolean.TRUE.equals(file.getFriendlyUrlEnabled())) {
            return temporaryUrl;
        }
        int queryStart = temporaryUrl.indexOf('?');
        return serverConfig.baseUrl() + "/files/" + file.getBucket() + "/" + file.getFilename()
                + temporaryUrl.substring(queryStart);
    }

    public String copyUrl(String fileId) {
        return copyUrl(file(fileId));
    }

    public void deleteFile(String fileId) {
        FileMetadata file = fileRepository.findByFileId(fileId)
                .orElseThrow(() -> new FileNotFoundException(fileId));
        cacheService.invalidate(file);
        storageService.delete(file.getFilePath());
        metadataService.deleteByFileId(fileId);
    }

    public record BucketRow(Bucket bucket, long fileCount) {
    }

    public record ClientView(String clientId, String name, boolean enabled, boolean admin,
                             java.time.Instant createdAt) {
    }

    public record PermissionView(String clientId, String clientName, Set<BucketAction> actions) {
    }

    private record DownloadedMultipartFile(String originalFilename, String contentType, byte[] bytes)
            implements MultipartFile {
        @Override
        public String getName() {
            return "file";
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return bytes.length == 0;
        }

        @Override
        public long getSize() {
            return bytes.length;
        }

        @Override
        public byte[] getBytes() {
            return bytes.clone();
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(bytes);
        }

        @Override
        public void transferTo(File dest) throws IOException, IllegalStateException {
            Files.write(dest.toPath(), bytes);
        }
    }
}
