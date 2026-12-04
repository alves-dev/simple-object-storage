package com.alves_dev.sos.service;

import com.alves_dev.sos.config.StorageConfig;
import com.alves_dev.sos.exception.FileTooLargeException;
import com.alves_dev.sos.exception.StorageException;
import com.alves_dev.sos.util.FilenameNormalizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.OptionalLong;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Flow;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
@ConditionalOnProperty(prefix = "admin-ui", name = "enabled", havingValue = "true")
public class RemoteFileDownloadService {

    private static final int MAX_REDIRECTS = 3;
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(4);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(20);
    private static final Set<String> BLOCKED_HOST_SUFFIXES = Set.of(
            ".localhost", ".local", ".internal", ".test", ".invalid");
    private static final Set<String> RASTER_IMAGE_TYPES = Set.of(
            "image/avif", "image/bmp", "image/gif", "image/jpeg", "image/png",
            "image/tiff", "image/vnd.microsoft.icon", "image/webp", "image/x-icon");

    private final HttpClient httpClient;
    private final StorageConfig storageConfig;
    private final FilenameNormalizer filenameNormalizer;

    public RemoteFileDownloadService(StorageConfig storageConfig, FilenameNormalizer filenameNormalizer) {
        this.storageConfig = storageConfig;
        this.filenameNormalizer = filenameNormalizer;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public DownloadedImage download(String sourceUrl) {
        URI current = validatePublicHttpUri(parseUri(sourceUrl));
        for (int redirectCount = 0; redirectCount <= MAX_REDIRECTS; redirectCount++) {
            HttpResponse<byte[]> response = request(current);
            if (isRedirect(response.statusCode())) {
                if (redirectCount == MAX_REDIRECTS) {
                    throw new IllegalArgumentException("The image URL redirected too many times");
                }
                String location = response.headers().firstValue("Location")
                        .orElseThrow(() -> new IllegalArgumentException("The image URL returned an invalid redirect"));
                try {
                    current = validatePublicHttpUri(current.resolve(location));
                } catch (IllegalArgumentException exception) {
                    throw exception;
                } catch (RuntimeException exception) {
                    throw new IllegalArgumentException("The image URL returned an invalid redirect");
                }
                continue;
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalArgumentException("The image server returned HTTP " + response.statusCode());
            }
            String contentType = response.headers().firstValue("Content-Type")
                    .map(RemoteFileDownloadService::mediaType)
                    .orElse("");
            if (!RASTER_IMAGE_TYPES.contains(contentType)) {
                throw new IllegalArgumentException("The URL must return a supported raster image, not SVG");
            }
            byte[] bytes = response.body();
            if (bytes.length == 0) {
                throw new IllegalArgumentException("The remote image is empty");
            }
            return new DownloadedImage(filename(current, contentType), contentType, bytes);
        }
        throw new IllegalArgumentException("The image URL could not be downloaded");
    }

    URI validatePublicHttpUri(URI uri) {
        String scheme = uri.getScheme();
        String host = uri.getHost();
        if (scheme == null || host == null || uri.getRawUserInfo() != null || uri.getRawFragment() != null) {
            throw new IllegalArgumentException("Enter a public HTTP or HTTPS image URL without credentials");
        }
        scheme = scheme.toLowerCase(Locale.ROOT);
        int expectedPort = "https".equals(scheme) ? 443 : 80;
        if (!("http".equals(scheme) || "https".equals(scheme))
                || (uri.getPort() != -1 && uri.getPort() != expectedPort)) {
            throw new IllegalArgumentException("Only HTTP or HTTPS URLs on their standard ports are supported");
        }
        String normalizedHost = host.startsWith("[") && host.endsWith("]")
                ? host.substring(1, host.length() - 1).toLowerCase(Locale.ROOT)
                : host.toLowerCase(Locale.ROOT);
        if (normalizedHost.equals("localhost")
                || BLOCKED_HOST_SUFFIXES.stream().anyMatch(normalizedHost::endsWith)) {
            throw new IllegalArgumentException("The URL must point to a public internet host");
        }
        try {
            InetAddress[] addresses = InetAddress.getAllByName(normalizedHost);
            if (addresses.length == 0) {
                throw new IllegalArgumentException("The URL host could not be resolved");
            }
            for (InetAddress address : addresses) {
                if (!isPublicAddress(address)) {
                    throw new IllegalArgumentException("The URL must point to a public internet host");
                }
            }
        } catch (java.net.UnknownHostException exception) {
            throw new IllegalArgumentException("The URL host could not be resolved");
        }
        return uri;
    }

    static boolean isPublicAddress(InetAddress address) {
        if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()
                || address.isSiteLocalAddress() || address.isMulticastAddress()) {
            return false;
        }
        byte[] bytes = address.getAddress();
        if (address instanceof Inet4Address) {
            int first = Byte.toUnsignedInt(bytes[0]);
            int second = Byte.toUnsignedInt(bytes[1]);
            int third = Byte.toUnsignedInt(bytes[2]);
            return first != 0 && first != 10 && first != 127 && first < 224
                    && !(first == 100 && second >= 64 && second <= 127)
                    && !(first == 169 && second == 254)
                    && !(first == 172 && second >= 16 && second <= 31)
                    && !(first == 192 && (second == 0 || second == 168))
                    && !(first == 192 && second == 88 && third == 99)
                    && !(first == 198 && (second == 18 || second == 19
                    || (second == 51 && third == 100)))
                    && !(first == 203 && second == 0 && third == 113);
        }
        if (address instanceof Inet6Address) {
            int first = Byte.toUnsignedInt(bytes[0]);
            int second = Byte.toUnsignedInt(bytes[1]);
            int third = Byte.toUnsignedInt(bytes[2]);
            int fourth = Byte.toUnsignedInt(bytes[3]);
            boolean globalUnicast = (first & 0xE0) == 0x20;
            boolean documentation = first == 0x20 && second == 0x01 && third == 0x0D && fourth == 0xB8;
            boolean protocolAssignment = first == 0x20 && second == 0x01 && third == 0
                    && (fourth & 0xFE) == 0;
            boolean sixToFour = first == 0x20 && second == 0x02;
            return globalUnicast && !documentation && !protocolAssignment && !sixToFour;
        }
        return false;
    }

    static boolean isRasterImageType(String contentType) {
        return RASTER_IMAGE_TYPES.contains(mediaType(contentType));
    }

    private HttpResponse<byte[]> request(URI uri) {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "image/avif,image/webp,image/png,image/jpeg,image/gif,image/bmp,image/tiff")
                .header("Accept-Encoding", "identity")
                .header("User-Agent", "SOS-Remote-Image-Importer/1.0")
                .GET()
                .build();
        CompletableFuture<HttpResponse<byte[]>> future = httpClient.sendAsync(request, responseInfo -> {
            int status = responseInfo.statusCode();
            if (status >= 200 && status < 300) {
                OptionalLong contentLength = responseInfo.headers().firstValueAsLong("Content-Length");
                if (contentLength.isPresent() && contentLength.getAsLong() > storageConfig.maxFileSize()) {
                    return HttpResponse.BodySubscribers.replacing(new byte[0]);
                }
                return new BoundedByteArraySubscriber(storageConfig.maxFileSize());
            }
            return HttpResponse.BodySubscribers.replacing(new byte[0]);
        });
        try {
            HttpResponse<byte[]> response = future.get(REQUEST_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
            OptionalLong contentLength = response.headers().firstValueAsLong("Content-Length");
            if (contentLength.isPresent() && contentLength.getAsLong() > storageConfig.maxFileSize()) {
                throw new FileTooLargeException();
            }
            return response;
        } catch (TimeoutException exception) {
            future.cancel(true);
            throw new StorageException("Remote image download timed out", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            future.cancel(true);
            throw new StorageException("Remote image download was interrupted", exception);
        } catch (ExecutionException exception) {
            Throwable cause = unwrap(exception.getCause());
            if (cause instanceof FileTooLargeException tooLarge) {
                throw tooLarge;
            }
            throw new StorageException("Could not download the remote image", cause);
        }
    }

    private URI parseUri(String sourceUrl) {
        if (sourceUrl == null || sourceUrl.isBlank() || sourceUrl.length() > 2048) {
            throw new IllegalArgumentException("Enter a valid public image URL");
        }
        try {
            return URI.create(sourceUrl.trim());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Enter a valid public image URL");
        }
    }

    private static boolean isRedirect(int status) {
        return status == 301 || status == 302 || status == 303 || status == 307 || status == 308;
    }

    private String filename(URI uri, String contentType) {
        String path = uri.getPath();
        String filename = path == null ? "" : path.substring(path.lastIndexOf('/') + 1);
        filename = filenameNormalizer.derive(filename);
        if (!filename.contains(".")) {
            String extension = switch (contentType) {
                case "image/avif" -> ".avif";
                case "image/bmp" -> ".bmp";
                case "image/gif" -> ".gif";
                case "image/jpeg" -> ".jpg";
                case "image/png" -> ".png";
                case "image/tiff" -> ".tiff";
                case "image/vnd.microsoft.icon", "image/x-icon" -> ".ico";
                case "image/webp" -> ".webp";
                default -> ".img";
            };
            if (filename.length() + extension.length() > 255) {
                filename = filename.substring(0, 255 - extension.length());
            }
            filename += extension;
        }
        return filename;
    }

    private static String mediaType(String value) {
        if (value == null) return "";
        int parameters = value.indexOf(';');
        return (parameters >= 0 ? value.substring(0, parameters) : value).trim().toLowerCase(Locale.ROOT);
    }

    private static Throwable unwrap(Throwable cause) {
        Throwable current = cause;
        while (current.getCause() != null && (current instanceof java.util.concurrent.CompletionException
                || current instanceof java.util.concurrent.ExecutionException)) {
            current = current.getCause();
        }
        return current;
    }

    private static final class BoundedByteArraySubscriber implements HttpResponse.BodySubscriber<byte[]> {
        private final long maxBytes;
        private final ByteArrayOutputStream output = new ByteArrayOutputStream();
        private final CompletableFuture<byte[]> body = new CompletableFuture<>();
        private Flow.Subscription subscription;
        private long byteCount;

        private BoundedByteArraySubscriber(long maxBytes) {
            this.maxBytes = maxBytes;
        }

        @Override
        public java.util.concurrent.CompletionStage<byte[]> getBody() {
            return body;
        }

        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            this.subscription = subscription;
            subscription.request(1);
        }

        @Override
        public void onNext(java.util.List<java.nio.ByteBuffer> buffers) {
            for (java.nio.ByteBuffer buffer : buffers) {
                int remaining = buffer.remaining();
                if (byteCount + remaining > maxBytes) {
                    subscription.cancel();
                    body.completeExceptionally(new FileTooLargeException());
                    return;
                }
                byte[] chunk = new byte[remaining];
                buffer.get(chunk);
                output.writeBytes(chunk);
                byteCount += remaining;
            }
            subscription.request(1);
        }

        @Override
        public void onError(Throwable throwable) {
            body.completeExceptionally(throwable);
        }

        @Override
        public void onComplete() {
            body.complete(output.toByteArray());
        }
    }

    public record DownloadedImage(String filename, String contentType, byte[] bytes) {
    }
}
