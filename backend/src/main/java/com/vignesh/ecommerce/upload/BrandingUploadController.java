package com.vignesh.ecommerce.upload;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Branding image upload (logo + favicon). Raster files are downscaled
 * server-side via AWT to enforce a consistent header logo / favicon size.
 * Vector (SVG) and binary (ICO) formats pass through untouched because AWT
 * cannot decode them; browsers handle them at the source resolution.
 */
@RestController
@RequestMapping("/api/admin/uploads/branding")
public class BrandingUploadController {

    private static final long MAX_BYTES = 3L * 1024 * 1024;

    /** Per-kind: target max width/height for raster resize. */
    private static final Map<String, int[]> KIND_BOUNDS = Map.of(
        "logo", new int[]{240, 80},
        "favicon", new int[]{64, 64}
    );

    /** Per-kind: accepted MIME content types. */
    private static final Map<String, Set<String>> KIND_TYPES = Map.of(
        "logo", Set.of("image/png", "image/svg+xml", "image/gif", "image/jpeg"),
        "favicon", Set.of("image/png", "image/jpeg", "image/x-icon", "image/vnd.microsoft.icon")
    );

    private final UploadProperties props;

    public BrandingUploadController(UploadProperties props) {
        this.props = props;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadController.UploadResponse upload(
        @RequestParam("file") MultipartFile file,
        @RequestParam("kind") String kind
    ) throws IOException {
        kind = kind == null ? "" : kind.toLowerCase(Locale.ROOT);
        if (!KIND_BOUNDS.containsKey(kind)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "kind must be one of: " + KIND_BOUNDS.keySet());
        }
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
                "Max upload size is 3 MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !KIND_TYPES.get(kind).contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Allowed types for " + kind + ": " + KIND_TYPES.get(kind));
        }

        Path dir = Paths.get(props.getDir()).toAbsolutePath().normalize().resolve("branding");
        Files.createDirectories(dir);

        boolean raster = !contentType.equalsIgnoreCase("image/svg+xml")
            && !contentType.equalsIgnoreCase("image/x-icon")
            && !contentType.equalsIgnoreCase("image/vnd.microsoft.icon");

        String filename;
        long savedSize;
        String savedContentType;

        if (raster) {
            byte[] resized = resizeRaster(file.getBytes(), KIND_BOUNDS.get(kind)[0], KIND_BOUNDS.get(kind)[1]);
            filename = UUID.randomUUID() + "-" + kind + ".png";
            Path target = dir.resolve(filename);
            Files.write(target, resized);
            savedSize = resized.length;
            savedContentType = "image/png";
        } else {
            String ext = contentType.equalsIgnoreCase("image/svg+xml") ? ".svg" : ".ico";
            filename = UUID.randomUUID() + "-" + kind + ext;
            Path target = dir.resolve(filename);
            file.transferTo(target);
            savedSize = file.getSize();
            savedContentType = contentType;
        }

        String url = props.getUrlPrefix() + "/branding/" + filename;
        return new UploadController.UploadResponse(url, filename, savedSize, savedContentType);
    }

    /** Resize preserving aspect ratio so the image fits within (maxW, maxH). */
    private static byte[] resizeRaster(byte[] input, int maxW, int maxH) throws IOException {
        BufferedImage src = ImageIO.read(new ByteArrayInputStream(input));
        if (src == null) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Could not decode image");
        }
        int srcW = src.getWidth();
        int srcH = src.getHeight();
        double scale = Math.min((double) maxW / srcW, (double) maxH / srcH);
        if (scale > 1.0) scale = 1.0; // never upscale
        int dstW = Math.max(1, (int) Math.round(srcW * scale));
        int dstH = Math.max(1, (int) Math.round(srcH * scale));

        BufferedImage dst = new BufferedImage(dstW, dstH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setComposite(java.awt.AlphaComposite.Src);
        g.setBackground(new Color(0, 0, 0, 0));
        g.clearRect(0, 0, dstW, dstH);
        g.drawImage(src, 0, 0, dstW, dstH, null);
        g.dispose();

        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        ImageIO.write(dst, "png", out);
        return out.toByteArray();
    }
}
