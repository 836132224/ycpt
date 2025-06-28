package com.ruoyi.feishu.controller;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.domain.UserBasicInfo;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.feishu.service.FeishuAuthService;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static com.ruoyi.framework.datasource.DynamicDataSourceContextHolder.log;

@RestController
@RequestMapping("/priceCalculation")
public class FeishuTestController {

    @Autowired
    private FeishuAuthService feishuAuthService;

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private FeishuConfig feishuConfig;


//    @GetMapping("/watchView")
//    public String handleOAuthCallback(
//            @RequestParam("code") String code,
//            @RequestParam("mechanismId") String mechanismId,
//            @RequestParam("activeType") String activeType) {
//
//        try {
//            // 1. 使用code获取access_token
//            String accessToken = feishuAuthService.getAccessToken(code);
//
//
//            // 2. 获取用户信息
//            UserBasicInfo userBasicInfo = feishuAuthService.getUserBasicInfo(accessToken);
//            String feishuUserId = userBasicInfo.getUnion_id();
//            // 3. 自动登录逻辑
//            SysUser user = userService.selectUserByFeishuUserId(feishuUserId);

    /// /            request.getSession().setAttribute("currentUser", user);
//
//            // 4.生成token
//            LoginUser loginUser = new LoginUser();
//            loginUser.setUser(user);
//            loginUser.setDeptId(user.getDeptId());
//            loginUser.setUserId(user.getUserId());
//            loginUser.setPermissions(permissionService.getMenuPermission(user));
//            String token = tokenService.createToken(loginUser);
//            // 4. 跳转到详情页
//            return "redirect:/priceCalculation/watchView?mechanismId="+mechanismId+"&activeType="+activeType+"&token="+token;
//        } catch (Exception e) {
//            log.error("OAuth回调处理失败", e);
//            return "error";
//        }
//    }

    @GetMapping("/watchView")
    public void handleFeishuCallback(@RequestParam("mechanismId") String mechanismId,
                                     @RequestParam("activeType") String activeType,
                                     @RequestParam("code") String code,
                                     HttpServletResponse response,
                                     HttpServletRequest request) throws IOException {
        try {
            // 1. 使用 code 获取 access_token
            String tenantAccessToken = feishuAuthService.getAccessToken(code);

            // 2. 使用 access_token 获取当前用户 openId
            UserBasicInfo userInfo = feishuAuthService.getUserBasicInfo(tenantAccessToken);
            String openId = userInfo.getOpen_id();

            // 3. 查询用户信息
            SysUser user = sysUserService.selectUserByFeishuUserId(openId);
            LoginUser loginUser = new LoginUser();
            if(Objects.nonNull(user)){
                // 4. 将token返回给前端
                loginUser.setUser(user);
                loginUser.setDeptId(user.getDeptId());
                loginUser.setUserId(user.getUserId());
                loginUser.setPermissions(permissionService.getMenuPermission(user));
                SysUser u = loginUser.getUser();
                System.out.println("登录用户信息：" + u);
            }
            String token = tokenService.createToken(loginUser);

            // 对每个参数单独编码
            String encodedMechanismId = URLEncoder.encode(mechanismId, StandardCharsets.UTF_8.toString());
            String encodedActiveType = URLEncoder.encode(activeType, StandardCharsets.UTF_8.toString());
            String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8.toString());
//            String targetUrl = String.format(
//                    "https://internalai1.xajuzi.com/priceCalculation/watchView?mechanismId=%s&activeType=%s&token=%s",
//                    encodedMechanismId, encodedActiveType, encodedToken
//            );
            String targetUrl = String.format(
                    "https://applink.feishu.cn/client/web_url/open?app_id=cli_a76b450c2fe3100c&url=%s",
                    URLEncoder.encode(
                            String.format("https://internalai1.xajuzi.com/priceCalculation/watchView?mechanismId=%s&activeType=%s&token=%s",
                                    encodedMechanismId, encodedActiveType, encodedToken),
                            StandardCharsets.UTF_8.toString()
                    )
            );
            System.out.println("飞书回调处理成功，跳转到飞书审批详情页：" + targetUrl);
            // 6. 重定向到飞书审批详情页
            response.sendRedirect(targetUrl);
        } catch (Exception e) {
            log.error("处理飞书回调失败", e);
            response.sendRedirect("/error");
        }
    }

//    @GetMapping("/watchView")
//    public void handleFeishuCallback(
//            @RequestParam("mechanismId") String mechanismId,
//            @RequestParam("activeType") String activeType,
//            @RequestParam("code") String code,
//            HttpServletResponse response,
//            HttpServletRequest request) throws IOException {
//
//        try {
//            // 1. 使用 code 获取 access_token
//            String tenantAccessToken = feishuAuthService.getAccessToken(code);
//
//            // 2. 使用 access_token 获取当前用户 openId
//            UserBasicInfo userInfo = feishuAuthService.getUserBasicInfo(tenantAccessToken);
//            String openId = userInfo.getOpen_id();
//
//            // 3. 查询用户信息
//            SysUser user = sysUserService.selectUserByFeishuUserId(openId);
//            LoginUser loginUser = new LoginUser();
//            if (Objects.nonNull(user)) {
//                loginUser.setUser(user);
//                loginUser.setDeptId(user.getDeptId());
//                loginUser.setUserId(user.getUserId());
//                loginUser.setPermissions(permissionService.getMenuPermission(user));
//            }
//
//            // 4. 生成 token
//            String token = tokenService.createToken(loginUser);
//
//            // 5. 对每个参数进行 URL 编码
//            String encodedMechanismId = URLEncoder.encode(mechanismId, StandardCharsets.UTF_8.toString());
//            String encodedActiveType = URLEncoder.encode(activeType, StandardCharsets.UTF_8.toString());
//            String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8.toString());
//
//            // 6. 构造目标 URL（前端业务页面）
//            String targetUrl = String.format(
//                    "https://internalai1.xajuzi.com/priceCalculation/watchView?mechanismId=%s&activeType=%s&token=%s",
//                    encodedMechanismId, encodedActiveType, encodedToken);
//
//            // 7. 构造 HTML 页面，使用按钮包裹跳转逻辑
//            String htmlContent = "<!DOCTYPE html>\n" +
//                    "<html lang=\"zh\">\n" +
//                    "<head>\n" +
//                    "    <meta charset=\"UTF-8\">\n" +
//                    "    <title>请手动跳转查看机制详情</title>\n" +
//                    "    <style>\n" +
//                    "        body { font-family: Arial, sans-serif; padding: 40px; text-align: center; }\n" +
//                    "        .btn {\n" +
//                    "            display: inline-block;\n" +
//                    "            margin-top: 40px;\n" +
//                    "            padding: 15px 30px;\n" +
//                    "            background-color: #409EFF;\n" +
//                    "            color: white;\n" +
//                    "            border-radius: 5px;\n" +
//                    "            text-decoration: none;\n" +
//                    "            font-size: 18px;\n" +
//                    "            cursor: pointer;\n" +
//                    "        }\n" +
//                    "        .tip {\n" +
//                    "            margin-top: 20px;\n" +
//                    "            color: #666;\n" +
//                    "            font-size: 16px;\n" +
//                    "        }\n" +
//                    "    </style>\n" +
//                    "</head>\n" +
//                    "<body>\n" +
//                    "    <h2>请点击下方按钮，在浏览器中打开：</h2>\n" +
//                    "    <button class=\"btn\" onclick=\"copyAndPrompt('%s')\">查看机制详情</button>\n" +
//                    "    <p class=\"tip\">点击后会复制链接，请手动粘贴到浏览器中打开</p>\n" +
//                    "\n" +
//                    "    <script>\n" +
//                    "        function copyAndPrompt(url) {\n" +
//                    "            navigator.clipboard.writeText(url).then(() => {\n" +
//                    "                alert('已复制链接，请打开浏览器粘贴访问');\n" +
//                    "            });\n" +
//                    "        }\n" +
//                    "    </script>\n" +
//                    "</body>\n" +
//                    "</html>";
//
//            htmlContent = String.format(htmlContent, targetUrl);
//
//            // 设置响应头并输出 HTML 内容
//            response.setContentType("text/html;charset=UTF-8");
//            response.getWriter().write(htmlContent);
//
//        } catch (Exception e) {
//            log.error("处理飞书回调失败", e);
//            response.sendRedirect("/error");
//        }
//    }


}
