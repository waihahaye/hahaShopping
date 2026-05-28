package com.atguigu.ssyx.product.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * ClassName: FileUploadService
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/12 12:55
 * @Version 1.0
 */
public interface FileUploadService {
    String fileUpload(MultipartFile file);
}
