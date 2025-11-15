package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.storage.LocalStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.HandlerMapping;
import javax.servlet.http.HttpServletRequest;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/files")
@Validated
@Tag(name = "文件上传", description = "图片上传接口")
public class FileController {
    private final LocalStorageService storage;
    public FileController(LocalStorageService storage) { this.storage = storage; }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传图片")
    public Result<String> upload(@RequestPart("file") MultipartFile file) {
        try { String url = storage.saveImage(file); return Result.ok(url); }
        catch (IllegalArgumentException e) { return Result.fail(400, e.getMessage()); }
        catch (Exception e) { return Result.fail(500, "上传失败"); }
    }

    @GetMapping("/view/**")
    @Operation(summary = "按路径读取上传文件原始内容")
    public ResponseEntity<Resource> view(HttpServletRequest request) {
        String pathWithin = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        String best = (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        String rel = new AntPathMatcher().extractPathWithinPattern(best, pathWithin);
        if (rel == null || rel.isEmpty()) { return ResponseEntity.notFound().build(); }
        if (rel.startsWith("uploads/")) { rel = rel.substring("uploads/".length()); }
        Path p = storage.resolve(rel);
        if (p == null || !Files.exists(p)) { return ResponseEntity.notFound().build(); }
        MediaType mt = MediaTypeFactory.getMediaType(p.getFileName().toString()).orElse(MediaType.APPLICATION_OCTET_STREAM);
        Resource res = new FileSystemResource(p.toFile());
        return ResponseEntity.ok().contentType(mt).body(res);
    }
}