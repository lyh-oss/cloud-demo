package com.atwang.product.controller;

import com.atwang.product.common.R;
import com.atwang.product.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Autowired
    private FileStorageService fileStorageService;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".webp");
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @PostMapping("/image")
    public R uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return R.error("请选择要上传的文件");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            return R.error("文件名不能为空");
        }

        String fileExtension = getFileExtension(originalFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(fileExtension)) {
            return R.error("不支持的文件格式，仅支持: " + String.join(", ", ALLOWED_EXTENSIONS));
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            return R.error("文件大小不能超过 10MB");
        }

        try {
            String url = fileStorageService.storeFile(file);
            return R.success("上传成功", Map.of("url", url, "filename", originalFilename));
        } catch (IOException e) {
            return R.error("上传失败：" + e.getMessage());
        }
    }

    @PostMapping("/images")
    public R uploadImages(@RequestParam("files") List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return R.error("请选择要上传的文件");
        }

        List<Map<String, String>> results = files.stream()
                .map(file -> {
                    try {
                        String originalFilename = file.getOriginalFilename();
                        String fileExtension = getFileExtension(originalFilename).toLowerCase();
                        
                        if (!ALLOWED_EXTENSIONS.contains(fileExtension)) {
                            return Map.of("filename", originalFilename, "url", null, "error", "不支持的文件格式");
                        }
                        
                        if (file.getSize() > MAX_FILE_SIZE) {
                            return Map.of("filename", originalFilename, "url", null, "error", "文件大小超过限制");
                        }
                        
                        String url = fileStorageService.storeFile(file);
                        return Map.of("filename", originalFilename, "url", url, "error", null);
                    } catch (Exception e) {
                        return Map.of("filename", file.getOriginalFilename(), "url", null, "error", e.getMessage());
                    }
                })
                .collect(Collectors.toList());

        return R.success("上传完成", results);
    }

    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }
}