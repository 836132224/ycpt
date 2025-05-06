package com.ruoyi.feishu.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.feishu.domain.UserBasicInfo;
import com.ruoyi.feishu.service.FeishuAuthService;
import com.ruoyi.framework.web.service.PermissionService;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

import static com.ruoyi.framework.datasource.DynamicDataSourceContextHolder.log;

@RestController
@RequestMapping("/priceCalculation")
public class FeishuTestController {

    @Autowired
    private FeishuAuthService feishuAuthService;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private TokenService tokenService;

    @GetMapping("/watchView")
    public String handleOAuthCallback(
            @RequestParam("code") String code,
            @RequestParam("state") String state,
            @RequestParam("mechanismId") String mechanismId,
            @RequestParam("activeType") String activeType) {

        try {
            // 1. 使用code获取access_token
            String accessToken = feishuAuthService.getAccessToken(code);


            // 2. 获取用户信息
            UserBasicInfo userBasicInfo = feishuAuthService.getUserBasicInfo(accessToken);
            String feishuUserId = userBasicInfo.getUnion_id();
            // 3. 自动登录逻辑
            SysUser user = userService.selectUserByFeishuUserId(feishuUserId);
//            request.getSession().setAttribute("currentUser", user);

            // 4.生成token
            LoginUser loginUser = new LoginUser();
            loginUser.setUser(user);
            loginUser.setDeptId(user.getDeptId());
            loginUser.setUserId(user.getUserId());
            loginUser.setPermissions(permissionService.getMenuPermission(user));
            String token = tokenService.createToken(loginUser);
            // 4. 跳转到详情页
            return "redirect:/priceCalculation/watchView?mechanismId="+mechanismId+"&activeType="+activeType+"&token="+token;
        } catch (Exception e) {
            log.error("OAuth回调处理失败", e);
            return "error";
        }
    }
}
