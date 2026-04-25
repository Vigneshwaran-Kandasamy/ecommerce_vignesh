package com.vignesh.ecommerce.upload;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Receives multipart image uploads and stores them under {@code app.uploads.dir}.
 * Returns a public URL the frontend can save into Product.imageUrl. Auth/role
 * checks land with M4; the endpoint stays under /api/admin to match its future
 * gating.
 */
@RestController
@RequestMapping("/api/admin/uploads")
public class UploadController {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png");
    private static final long MAX_BYTES = 10L * 1024 * 1024;

    private final UploadProperties props;

    public UploadController(UploadProperties props) {
        this.props = props;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadResponse upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Max upload size is 10 MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Only JPG and PNG files are accepted");
        }

        Path dir = Paths.get(props.getDir()).toAbsolutePath().normalize();
        Files.createDirectories(dir);

        String ext = extensionFor(contentType, file.getOriginalFilename());
        String filename = UUID.randomUUID() + ext;
        Path target = dir.resolve(filename);
        file.transferTo(target);

        String url = props.getUrlPrefix() + "/" + filename;
        return new UploadResponse(url, filename, file.getSize(), contentType);
    }

    private static String extensionFor(String contentType, String original) {
        return switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/jpeg" -> ".jpg";
            case "image/png"  -> ".png";
            default -> {
                if (original != null && original.contains(".")) {
                    yield original.substring(original.lastIndexOf('.')).toLowerCase(Locale.ROOT);
                }
                yield "";
            }
        };
    }

    public record UploadResponse(String url, String filename, long size, String contentType) {}
}
