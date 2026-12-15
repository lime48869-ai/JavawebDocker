package com.agritrace.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    /** 保存上传图片，返回可访问的相对地址 */
    String upload(MultipartFile file);
}
