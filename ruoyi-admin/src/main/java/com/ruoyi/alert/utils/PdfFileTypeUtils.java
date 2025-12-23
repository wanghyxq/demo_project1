package com.ruoyi.alert.utils;

import com.ruoyi.common.utils.file.FileUploadUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * PDF文件类型验证工具类
 */
public class PdfFileTypeUtils {
    /**
     * 允许的PDF文件扩展名
     */
    public static final String[] PDF_EXTENSION = {"pdf", "PDF"};

    /**
     * PDF文件的MIME类型
     */
    public static final String[] PDF_MIME_TYPES = {"application/pdf"};

    /**
     * 检查文件是否是PDF格式
     */
    public static boolean isPdfFile(MultipartFile file) {
        try {
            String extension = FileUploadUtils.getExtension(file);
            return isPdfExtension(extension);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 检查文件扩展名是否是PDF
     */
    public static boolean isPdfExtension(String extension) {
        for (String ext : PDF_EXTENSION) {
            if (ext.equalsIgnoreCase(extension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取PDF文件的允许扩展名数组
     */
    public static String[] getAllowedExtension() {
        return PDF_EXTENSION;
    }
}
