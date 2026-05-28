package com.atguigu.ssyx.product.controller;

import com.atguigu.ssyx.common.result.Result;
import com.atguigu.ssyx.product.service.FileUploadService;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

/**
 * ClassName: FileUploadController
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/12 12:53
 * @Version 1.0
 */
@Api(tags = "文件上传接口")
@RestController
@RequestMapping("/admin/product")
@CrossOrigin

public class FileUploadController {
    @Resource
    private FileUploadService fileUploadService;
    //文件上传
    @PostMapping("fileUpload")
    public Result fileUpload(MultipartFile file) throws Exception{
        String uri=fileUploadService.fileUpload(file);
        System.out.println(uri);
        return Result.ok(uri);
    }
}
