package com.ruoyi.feishu.controller;

import cn.hutool.json.JSONObject;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.domain.UserBasicInfo;
import com.ruoyi.framework.web.service.SysPermissionService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.feishu.service.FeishuAuthService;
import com.ruoyi.system.mapper.SysDeptMapper;
import com.ruoyi.system.service.ISysDeptService;
import com.ruoyi.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.ruoyi.framework.datasource.DynamicDataSourceContextHolder.log;


@RestController
@RequestMapping("/oauth")
public class FeishuAuthController {

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private FeishuAuthService feishuAuthService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private ISysUserService sysUserService;

    @GetMapping("/callbackApproval")
    public String handleOAuthCallback(
            @RequestParam("code") String code,
            @RequestParam("state") String state,
            @RequestParam("mechanismId") String mechanismId,
            @RequestParam("activeType") String activeType,
            HttpServletRequest request) {

        try {
            // 1. 使用code获取access_token
            String accessToken = feishuAuthService.getAccessToken(code);


            // 2. 获取用户信息
            UserBasicInfo userBasicInfo = feishuAuthService.getUserBasicInfo(accessToken);
            String feishuUserId = userBasicInfo.getUnion_id();

            // 3. 自动登录逻辑
            SysUser user = userService.selectUserByFeishuUserId(feishuUserId);
            request.getSession().setAttribute("currentUser", user);

            // 4. 跳转到详情页
            return "redirect:/priceCalculation/watchView?mechanismId="+mechanismId+"&activeType="+activeType;
        } catch (Exception e) {
            log.error("OAuth回调处理失败", e);
            return "error";
        }
    }

    /**
     * 跳转到飞书登录页
     */
    @GetMapping("/login")
    public void redirectToFeishu(HttpServletResponse response) throws IOException {
        String redirectUrl = feishuConfig.getRedirectUrl();
        String redirectUri = URLEncoder.encode(redirectUrl, "UTF-8");
        String appId = feishuConfig.getAppId();

        String url = String.format("https://open.feishu.cn/open-apis/authen/v1/index?" +
                "app_id=%s&redirect_uri=%s&state=ruoyi_sso", appId, redirectUri);
        response.sendRedirect(url);
    }




    /**
     * 飞书回调接口
     */
    @GetMapping("/callback")
    public AjaxResult callback(@RequestParam String code) {

        // 1. 通过code获取access_token
        String accessToken = feishuAuthService.getAccessToken(code);
        System.out.println("Access Token: " + accessToken);

        // 2. 获取用户信息
        UserBasicInfo userBasicInfo = feishuAuthService.getUserBasicInfo(accessToken);
        System.out.println("User Basic Info: " + userBasicInfo);


        // 3. 查找或创建本地用户
        SysUser user = userService.selectUserByFeishuUserId(userBasicInfo.getOpen_id());
        if (Objects.nonNull(user)) {
//            Long deptId = user.getDeptId();
//            SysDept sysDept = deptService.selectDeptById(deptId);
//
//            System.out.println("Local User: " + user);
//            user.setDept(sysDept);
            user = userService.selectUserById(user.getUserId());
            // 4. 将token返回给前端
            LoginUser loginUser = new LoginUser();
            loginUser.setUser(user);
            loginUser.setDeptId(user.getDeptId());
            loginUser.setUserId(user.getUserId());
            loginUser.setPermissions(permissionService.getMenuPermission(user));
            SysUser u = loginUser.getUser();
            System.out.println("登录用户信息：" + u);
            String token = tokenService.createToken(loginUser);
            System.out.println("Generated Token: " + token);
            Map<String, Object> claims = new HashMap<>();
            claims.put("token", token);
            return AjaxResult.success(claims);
        } else {
            SysUser sysUser = new SysUser();
            sysUser.setFeishuUnionId(userBasicInfo.getUnion_id());
            sysUser.setFeishuUserId(userBasicInfo.getOpen_id());
            sysUser.setUserName(userBasicInfo.getName());
            sysUser.setNickName(userBasicInfo.getEn_name());
            sysUser.setDeptId(103L);
            userService.insertUser(sysUser);
            return AjaxResult.success();
        }
    }





}
