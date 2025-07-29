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
    private SysPermissionService permissionService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private ISysUserService sysUserService;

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
//                    "https://yc.xajuzi.com/priceCalculation/watchView?mechanismId=%s&activeType=%s&token=%s",
//                    encodedMechanismId, encodedActiveType, encodedToken
//            );
            String targetUrl = String.format(
                    "https://applink.feishu.cn/client/web_url/open?app_id=cli_a76b450c2fe3100c&url=%s",
                    URLEncoder.encode(
                            String.format("https://yc.xajuzi.com/priceCalculation/watchView?mechanismId=%s&activeType=%s&token=%s",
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

}
