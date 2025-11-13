package com.niit.qgj.controller;

import com.niit.qgj.common.Result;
import com.niit.qgj.storage.LocalStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
}