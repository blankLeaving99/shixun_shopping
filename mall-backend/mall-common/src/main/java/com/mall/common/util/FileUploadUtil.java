package com.mall.common.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.mall.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Component
public class FileUploadUtil {

    @Value("${file.upload-path:./uploads}")
    private String uploadPath;

    @Value("${file.allowed-types:jpg,jpeg,png,gif,bmp,webp}")
    private String allowedTypes;

    @Value("${file.max-size:5242880}")
    private long maxSize;

    private static final List<String> IMAGE_TYPES = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );

    /**
     * 上传文件
     */
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }

        // 检查文件大小
        if (file.getSize() > maxSize) {
            throw new BusinessException("文件大小超过限制，最大允许 " + (maxSize / 1024 / 1024) + "MB");
        }

        // 检查文件类型
        String originalFilename = file.getOriginalFilename();
        String extension = FileUtil.extName(originalFilename).toLowerCase();
        List<String> allowedList = Arrays.asList(allowedTypes.split(","));
        if (!allowedList.contains(extension)) {
            throw new BusinessException("不支持的文件类型: " + extension);
        }

        // 生成存储路径：uploads/yyyy/MM/dd/随机ID.扩展名
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String newFileName = IdUtil.fastSimpleUUID() + "." + extension;
        String relativePath = datePath + "/" + newFileName;
        String fullPath = uploadPath + "/" + relativePath;

        // 创建目录
        File dest = new File(fullPath);
        FileUtil.mkParentDirs(dest);

        // 保存文件
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new BusinessException("文件上传失败");
        }

        // 返回访问URL
        return "/uploads/" + relativePath;
    }

    /**
     * 上传图片（专用）
     */
    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }

        String extension = FileUtil.extName(file.getOriginalFilename()).toLowerCase();
        if (!IMAGE_TYPES.contains(extension)) {
            throw new BusinessException("只支持图片格式: jpg, jpeg, png, gif, bmp, webp");
        }

        return upload(file);
    }

    /**
     * 上传多个图片
     */
    public List<String> uploadImages(MultipartFile[] files) {
        return Arrays.stream(files)
                .map(this::uploadImage)
                .toList();
    }

    /**
     * 删除文件
     */
    public boolean delete(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        String filePath = uploadPath + url.replace("/uploads/", "/");
        return FileUtil.del(filePath);
    }
}
