package com.alves_dev.sos.controller;

import com.alves_dev.sos.model.BucketAction;
import com.alves_dev.sos.service.AdminConsoleService;
import com.alves_dev.sos.service.ClientManagementService.CreatedClient;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.EnumSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@ConditionalOnProperty(prefix = "admin-ui", name = "enabled", havingValue = "true")
public class AdminConsoleController {

    private final AdminConsoleService console;
    private final ObjectMapper objectMapper;

    public AdminConsoleController(AdminConsoleService console, ObjectMapper objectMapper) {
        this.console = console;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    @GetMapping({"", "/"})
    public String home() {
        return "redirect:/admin/buckets";
    }

    @GetMapping("/buckets")
    public String buckets(@RequestParam(defaultValue = "0") int page, Model model) {
        var bucketPage = console.buckets(page);
        model.addAttribute("bucketPage", bucketPage);
        model.addAttribute("randomImageUrls", bucketPage.getContent().stream().collect(
                java.util.stream.Collectors.toMap(
                        row -> row.bucket().getName(),
                        row -> console.randomImageUrl(row.bucket().getName()))));
        model.addAttribute("clients", console.clients());
        return "admin/buckets";
    }

    @PostMapping("/buckets")
    public String createBucket(@RequestParam String name, @RequestParam String ownerClientId,
                               @RequestParam(defaultValue = "true") boolean privateByDefault,
                               RedirectAttributes redirect) {
        try {
            console.createBucket(name, ownerClientId, privateByDefault);
            redirect.addFlashAttribute("success", "Bucket created.");
        } catch (RuntimeException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/buckets";
    }

    @GetMapping("/buckets/{bucketName}")
    public String bucket(@PathVariable String bucketName, Model model) {
        var bucket = console.bucket(bucketName);
        model.addAttribute("bucket", bucket);
        var permissions = console.permissions(bucketName);
        model.addAttribute("clients", console.clients());
        model.addAttribute("actions", BucketAction.values());
        model.addAttribute("permissionByClient", permissions.stream()
                .collect(java.util.stream.Collectors.toMap(
                        AdminConsoleService.PermissionView::clientId,
                        AdminConsoleService.PermissionView::actions)));
        return "admin/bucket";
    }

    @GetMapping("/buckets/{bucketName}/files")
    public String bucketFiles(@PathVariable String bucketName,
                              @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("bucket", console.bucket(bucketName));
        var filePage = console.files(bucketName, page);
        model.addAttribute("filePage", filePage);
        model.addAttribute("fileCopyUrls", filePage.getContent().stream().collect(
                java.util.stream.Collectors.toMap(file -> file.getFileId(), console::copyUrl)));
        return "admin/bucket-files";
    }

    @PostMapping("/buckets/{bucketName}/enabled")
    public String setBucketEnabled(@PathVariable String bucketName, @RequestParam boolean enabled,
                                   RedirectAttributes redirect) {
        try {
            console.setBucketEnabled(bucketName, enabled);
            redirect.addFlashAttribute("success", "Bucket status updated.");
        } catch (RuntimeException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/buckets/" + bucketName;
    }

    @PostMapping("/buckets/{bucketName}/private-by-default")
    public String setBucketPrivateByDefault(@PathVariable String bucketName,
                                            @RequestParam(required = false) Boolean privateByDefault,
                                            RedirectAttributes redirect) {
        try {
            boolean effectiveValue = privateByDefault == null
                    ? console.bucket(bucketName).isPrivateByDefault()
                    : privateByDefault;
            console.setBucketPrivateByDefault(bucketName, effectiveValue);
            redirect.addFlashAttribute("success", "Bucket file visibility default updated to "
                    + (effectiveValue ? "Private" : "Public") + ".");
        } catch (RuntimeException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/buckets/" + bucketName;
    }

    @PostMapping("/buckets/{bucketName}/delete")
    public String deleteBucket(@PathVariable String bucketName, RedirectAttributes redirect) {
        try {
            console.deleteBucket(bucketName);
            redirect.addFlashAttribute("success", "Bucket deleted.");
            return "redirect:/admin/buckets";
        } catch (RuntimeException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
            return "redirect:/admin/buckets/" + bucketName;
        }
    }

    @PostMapping("/buckets/{bucketName}/permissions/{clientId}")
    public String setPermissions(@PathVariable String bucketName, @PathVariable String clientId,
                                 @RequestParam(name = "actions", required = false) List<String> selectedActions,
                                 RedirectAttributes redirect) {
        try {
            EnumSet<BucketAction> actions = EnumSet.noneOf(BucketAction.class);
            if (selectedActions != null) {
                for (String action : selectedActions) actions.add(BucketAction.valueOf(action));
            }
            console.setPermissions(bucketName, clientId, actions);
            redirect.addFlashAttribute("success", actions.isEmpty()
                    ? "Bucket permissions removed." : "Bucket permissions updated.");
        } catch (RuntimeException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/buckets/" + bucketName;
    }

    @GetMapping("/clients")
    public String clients(Model model) {
        model.addAttribute("clients", console.clients());
        return "admin/clients";
    }

    @PostMapping("/clients")
    public String createClient(@RequestParam String clientId, @RequestParam String name,
                               @RequestParam(defaultValue = "false") boolean admin,
                               RedirectAttributes redirect) {
        try {
            CreatedClient created = console.createClient(clientId, name, admin);
            redirect.addFlashAttribute("createdClient", created);
            redirect.addFlashAttribute("success", "Client created. Copy its API key now; it will not be shown again.");
        } catch (RuntimeException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/clients";
    }

    @PostMapping("/clients/{clientId}/enabled")
    public String setClientEnabled(@PathVariable String clientId, @RequestParam boolean enabled,
                                   RedirectAttributes redirect) {
        try {
            console.setClientEnabled(clientId, enabled);
            redirect.addFlashAttribute("success", "Client status updated.");
        } catch (RuntimeException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/clients";
    }

    @PostMapping("/buckets/{bucketName}/files")
    public String upload(@PathVariable String bucketName,
                         @RequestParam(value = "file", required = false) List<MultipartFile> files,
                         @RequestParam(required = false) String sourceUrl,
                         @RequestParam(required = false) String filename,
                         @RequestParam(required = false) Boolean isPublic,
                         @RequestParam(defaultValue = "false") boolean friendlyUrl,
                         @RequestParam(defaultValue = "false") boolean forceReplace,
                         @RequestParam(required = false) String metadata,
                         RedirectAttributes redirect) {
        try {
            if (isPublic == null) {
                isPublic = !console.bucket(bucketName).isPrivateByDefault();
            }
            List<MultipartFile> selectedFiles = files == null ? List.of()
                    : files.stream().filter(file -> file != null && !file.isEmpty()).toList();
            boolean hasLocalFile = !selectedFiles.isEmpty();
            boolean hasRemoteFile = StringUtils.hasText(sourceUrl);
            if (hasLocalFile == hasRemoteFile) {
                throw new IllegalArgumentException("Choose either a local file or an image URL");
            }
            Map<String, Object> parsedMetadata = parseMetadata(metadata);
            List<UploadView> results = new ArrayList<>();
            if (hasRemoteFile) {
                try {
                    var result = console.uploadFromUrl(bucketName, sourceUrl, filename, isPublic,
                            parsedMetadata, StringUtils.hasText(metadata), forceReplace, friendlyUrl);
                    results.add(UploadView.success(sourceUrl, result.response().fileId(),
                            console.copyUrl(result.response().fileId()), result.created(),
                            result.response().contentType()));
                } catch (RuntimeException exception) {
                    results.add(UploadView.failure(sourceUrl, exception.getMessage()));
                }
            } else {
                for (MultipartFile selectedFile : selectedFiles) {
                    String requestedFilename = selectedFiles.size() == 1 ? filename : null;
                    try {
                        var result = console.upload(bucketName, selectedFile, requestedFilename, isPublic,
                                parsedMetadata, StringUtils.hasText(metadata), forceReplace, friendlyUrl);
                        results.add(UploadView.success(selectedFile.getOriginalFilename(), result.response().fileId(),
                                console.copyUrl(result.response().fileId()), result.created(),
                                result.response().contentType()));
                    } catch (RuntimeException exception) {
                        results.add(UploadView.failure(selectedFile.getOriginalFilename(), exception.getMessage()));
                    }
                }
            }
            redirect.addFlashAttribute("uploadResults", results);
            redirect.addFlashAttribute("success", results.stream().allMatch(UploadView::successful)
                    ? "All files uploaded successfully."
                    : "Upload finished with some files requiring attention.");
        } catch (RuntimeException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/buckets/" + bucketName + "/files";
    }

    public record UploadView(String filename, String fileId, String url, String error,
                             boolean successful, boolean created, String mimeType) {
        static UploadView success(String filename, String fileId, String url, boolean created, String mimeType) {
            return new UploadView(filename, fileId, url, null, true, created, mimeType);
        }

        static UploadView failure(String filename, String error) {
            return new UploadView(filename, null, null, error, false, false, null);
        }
    }

    @GetMapping("/files/{fileId}")
    public String fileDetails(@PathVariable String fileId, Model model) {
        var file = console.file(fileId);
        model.addAttribute("file", file);
        model.addAttribute("copyUrl", console.copyUrl(file));
        return "admin/file";
    }

    @GetMapping("/files/{fileId}/preview")
    public ResponseEntity<byte[]> preview(@PathVariable String fileId) {
        var file = console.file(fileId);
        MediaType mediaType = MediaType.parseMediaType(file.getMimeType());
        return ResponseEntity.ok()
                .contentType(mediaType)
                .cacheControl(CacheControl.noStore().cachePrivate())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header("Content-Security-Policy",
                        "default-src 'none'; img-src data:; style-src 'unsafe-inline'; base-uri 'none'; form-action 'none'; sandbox")
                .header("X-Content-Type-Options", "nosniff")
                .body(console.preview(fileId));
    }

    @PostMapping("/files/{fileId}/delete")
    public String deleteFile(@PathVariable String fileId, RedirectAttributes redirect) {
        String bucketName = console.file(fileId).getBucket();
        try {
            console.deleteFile(fileId);
            redirect.addFlashAttribute("success", "File deleted.");
        } catch (RuntimeException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/buckets/" + bucketName + "/files";
    }

    private Map<String, Object> parseMetadata(String metadata) {
        if (!StringUtils.hasText(metadata)) return null;
        try {
            return objectMapper.readValue(metadata, new TypeReference<>() {});
        } catch (Exception exception) {
            throw new IllegalArgumentException("Metadata must be a valid JSON object");
        }
    }
}
