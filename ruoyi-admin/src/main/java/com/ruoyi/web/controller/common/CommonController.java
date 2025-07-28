package com.ruoyi.web.controller.common;

import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.framework.config.ServerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 通用请求处理
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/common")
public class CommonController
{
    private static final Logger log = LoggerFactory.getLogger(CommonController.class);

    @Autowired
    private ServerConfig serverConfig;

    private static final String FILE_DELIMETER = ",";

    /**
     * 通用下载请求
     * 
     * @param fileName 文件名称
     * @param delete 是否删除
     */
    @GetMapping("/download")
    public void fileDownload(String fileName, Boolean delete, HttpServletResponse response, HttpServletRequest request)
    {
        try
        {
            if (!FileUtils.checkAllowDownload(fileName))
            {
                throw new Exception(StringUtils.format("文件名称({})非法，不允许下载。 ", fileName));
            }
            String realFileName = System.currentTimeMillis() + fileName.substring(fileName.indexOf("_") + 1);
            String filePath = RuoYiConfig.getDownloadPath() + fileName;

            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            FileUtils.setAttachmentResponseHeader(response, realFileName);
            FileUtils.writeBytes(filePath, response.getOutputStream());
            if (delete)
            {
                FileUtils.deleteFile(filePath);
            }
        }
        catch (Exception e)
        {
            log.error("下载文件失败", e);
        }
    }

    /**
     * 通用上传请求（单个）
     */
    @PostMapping("/upload")
    public AjaxResult uploadFile(MultipartFile file) throws Exception {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            return AjaxResult.error("原始文件名为空");
        }
        String mimeType = file.getContentType();

        try {
            // 上传文件路径
            String filePath = RuoYiConfig.getUploadPath();

            // 上传并返回新文件名称
            String fileName = FileUploadUtils.upload(filePath, file);
            String url = serverConfig.getUrl() + fileName;


            String uploadUrl = ensureHttpsForDomain(url);
            AjaxResult ajax = AjaxResult.success();
            // 提取文件后缀
            String fileSuffix = "";
            if (originalFilename.contains(".")) {
                fileSuffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
            }

            // 使用 MIME 类型作为文件类型
            String fileType = mimeType != null && !mimeType.isEmpty() ? mimeType : "unknown";

            ajax.put("url", uploadUrl);
            ajax.put("fileName", fileName);
            ajax.put("newFileName", FileUtils.getName(fileName));
            ajax.put("originalFilename", originalFilename);
            ajax.put("fileSuffix", fileSuffix);
            ajax.put("fileType", fileType);

            return ajax;
        } catch (IOException e) {
            // 记录日志便于排查
            log.error("文件上传失败: {}", e.getMessage(), e);
            return AjaxResult.error("文件上传失败");
        } catch (Exception e) {
            log.error("未知错误: {}", e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 强制将 HTTP 替换为 HTTPS，仅保留本地地址不变
     */
    /**
     * 强制将 HTTP 替换为 HTTPS，并添加 /prod-api 前缀
     */
    public static String ensureHttpsForDomain(String url) {
        try {
            // 本地地址不处理
            if (isLocalAddress(url)) {
                return url;
            }

            // 如果是目标域名 pricetest.xajuzi.com
            if (url.contains("pricetest.xajuzi.com")) {
                // 先确保是 HTTPS
                if (url.startsWith("http://")) {
                    url = "https://" + url.substring(7);
                }

                // 再添加 /prod-api 路径
                if (!url.contains("/prod-api")) {
                    // 找到域名部分的结束位置
                    int domainEndIndex = url.indexOf("pricetest.xajuzi.com") + "pricetest.xajuzi.com".length();
                    if (domainEndIndex > 0) {
                        String beforePath = url.substring(0, domainEndIndex);
                        String afterPath = url.substring(domainEndIndex);
                        url = beforePath + "/prod-api" + afterPath;
                    }
                }

                return url;
            }

            // 如果是新添加的目标域名，例如: your-new-domain.com
            if (url.contains("yc.xajuzi.com")) {
                // 先确保是 HTTPS
                if (url.startsWith("http://")) {
                    url = "https://" + url.substring(7);
                }

                // 再添加 /prod-api 路径（如果需要）
                if (!url.contains("/prod-api")) {
                    // 找到域名部分的结束位置
                    int domainEndIndex = url.indexOf("yc.xajuzi.com") + "yc.xajuzi.com".length();
                    if (domainEndIndex > 0) {
                        String beforePath = url.substring(0, domainEndIndex);
                        String afterPath = url.substring(domainEndIndex);
                        url = beforePath + "/prod-api" + afterPath;
                    }
                }

                return url;
            }

            // 其他域名只做 HTTPS 替换
            if (url.startsWith("http://")) {
                return "https://" + url.substring(7);
            }

            return url;
        } catch (Exception e) {
            return url; // 出错保持原样
        }
    }


    /**
     * 判断是否是本地地址
     */
    private static boolean isLocalAddress(String url) {
        if (url == null) return false;

        // 去掉协议部分，提取主机名
        String hostPart = url.contains("://") ? url.split("://")[1] : url;
        int colonIndex = hostPart.indexOf(':');
        String host = (colonIndex == -1) ? hostPart : hostPart.substring(0, colonIndex);

        return host.equals("localhost") || host.matches("127\\.0\\.0\\.1") || host.matches("\\[::1\\]");
    }



    /**
     * 通用上传请求（多个）
     */
    /**
     * 通用上传请求（多个）
     */
    @PostMapping("/uploads")
    public AjaxResult uploadFiles(List<MultipartFile> files) throws Exception {
        String[] resultUrls = new String[files.size()];
        String[] resultFileNames = new String[files.size()];
        String[] resultNewFileNames = new String[files.size()];
        String[] resultOriginalFilenames = new String[files.size()];

        String[] fileTypes = new String[files.size()];
        String[] fileSuffixs = new String[files.size()];


        try {
            // 上传文件路径
            String filePath = RuoYiConfig.getUploadPath();

            for (int i = 0; i < files.size(); i++) {
                MultipartFile file = files.get(i);
                // 上传并返回新文件名称
                String fileName = FileUploadUtils.upload(filePath, file);
                String url = serverConfig.getUrl() + fileName;

                // 提取文件后缀
                String fileSuffix = "";
                if (file.getOriginalFilename().contains(".")) {
                    fileSuffix = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);
                }
                String mimeType = file.getContentType();
                // 使用 MIME 类型作为文件类型
                String fileType = mimeType != null && !mimeType.isEmpty() ? mimeType : "unknown";

                resultUrls[i] = url;
                resultFileNames[i] = fileName;
                resultNewFileNames[i] = FileUtils.getName(fileName);
                resultOriginalFilenames[i] = file.getOriginalFilename();
                fileTypes[i] = fileType;
                fileSuffixs[i] = fileSuffix;

            }
            AjaxResult ajax = AjaxResult.success();
            ajax.put("urls", StringUtils.join(resultUrls, FILE_DELIMETER));
            ajax.put("fileNames", StringUtils.join(resultFileNames, FILE_DELIMETER));
            ajax.put("newFileNames", StringUtils.join(resultNewFileNames, FILE_DELIMETER));
            ajax.put("originalFilenames", StringUtils.join(resultOriginalFilenames, FILE_DELIMETER));
            ajax.put("fileTypes", StringUtils.join(fileTypes, FILE_DELIMETER));
            ajax.put("fileSuffixs", StringUtils.join(fileSuffixs, FILE_DELIMETER));


            return ajax;

        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return AjaxResult.error("文件上传失败");
        } catch (Exception e) {
            log.error("未知错误: {}", e.getMessage(), e);
            return AjaxResult.error(e.getMessage());
        }
    }


    /**
     *
     * 本地资源通用下载
     */
    @GetMapping("/download/resource")
    public void resourceDownload(String resource, HttpServletRequest request, HttpServletResponse response)
            throws Exception
    {
        try
        {
            if (!FileUtils.checkAllowDownload(resource))
            {
                throw new Exception(StringUtils.format("资源文件({})非法，不允许下载。 ", resource));
            }
            // 本地资源路径
            String localPath = RuoYiConfig.getProfile();
            // 数据库资源地址
            String downloadPath = localPath + StringUtils.substringAfter(resource, Constants.RESOURCE_PREFIX);
            // 下载名称
            String downloadName = StringUtils.substringAfterLast(downloadPath, "/");
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            FileUtils.setAttachmentResponseHeader(response, downloadName);
            FileUtils.writeBytes(downloadPath, response.getOutputStream());
        }
        catch (Exception e)
        {
            log.error("下载文件失败", e);
        }
    }
}
