package com.mall.controller.admin;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.common.util.FileUploadUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "文件上传")
@RestController
@RequestMapping("/api/admin/upload")
@RequiredArgsConstructor
public class UploadController {

    private final FileUploadUtil fileUploadUtil;

    @Operation(summary = "上传图片")
    @OperLog(module = "文件上传", operation = "上传图片")
    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        String url = fileUploadUtil.uploadImage(file);
        return Result.success(url);
    }

    @Operation(summary = "上传文件")
    @OperLog(module = "文件上传", operation = "上传文件")
    @PostMapping("/file")
    public Result<String> uploadFile(@RequestParam("file") MultipartFile file) {
        String url = fileUploadUtil.upload(file);
        return Result.success(url);
    }
}
