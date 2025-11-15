package com.niit.qgj.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class LocalStorageService {

    @Value("${storage.upload-dir:uploads}")
    private String uploadDir;

    private static final String[] ALLOWED_TYPES = {
            "image/jpeg", "image/png", "image/gif", "image/webp"
    };

    public String saveImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) { throw new IllegalArgumentException("文件不能为空"); }
        String ct = file.getContentType();
        boolean ok = false;
        if (ct != null) { for (String t : ALLOWED_TYPES) { if (t.equalsIgnoreCase(ct)) { ok = true; break; } } }
        if (!ok) { throw new IllegalArgumentException("仅支持图片上传"); }

        String ext = getExt(file.getOriginalFilename());
        if (ext == null) { ext = guessExt(ct); }
        if (ext == null) { ext = "jpg"; }

        LocalDate d = LocalDate.now();
        String sub = d.getYear() + "/" + String.format("%02d", d.getMonthValue()) + "/" + String.format("%02d", d.getDayOfMonth());
        Path base = getBaseDir().resolve(sub);
        Files.createDirectories(base);
        String name = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path dest = base.resolve(name);
        try { file.transferTo(dest.toFile()); } catch (Throwable e) { Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING); }
        String url = "/uploads/" + sub + "/" + name;
        return url.replace("\\", "/");
    }

    public Path resolve(String relative) {
        String r = relative == null ? "" : relative.replace("\\", "/");
        if (r.startsWith("/")) { r = r.substring(1); }
        return getBaseDir().resolve(r);
    }

    private Path getBaseDir() {
        Path p = Paths.get(uploadDir);
        if (!p.isAbsolute()) { p = Paths.get(System.getProperty("user.dir")).resolve(uploadDir); }
        return p;
    }

    private String getExt(String filename) {
        if (filename == null) { return null; }
        int i = filename.lastIndexOf('.');
        if (i > 0 && i < filename.length() - 1) { return filename.substring(i + 1).toLowerCase(); }
        return null;
    }

    private String guessExt(String ct) {
        if (ct == null) { return null; }
        if (ct.contains("jpeg")) { return "jpg"; }
        if (ct.contains("png")) { return "png"; }
        if (ct.contains("gif")) { return "gif"; }
        if (ct.contains("webp")) { return "webp"; }
        return null;
    }
}