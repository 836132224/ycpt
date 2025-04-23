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


    @GetMapping("/watchView")
    public String watchView(@RequestParam String mechanismId,
                            @RequestParam String activeType,
                            @RequestParam(value = "code", required = false) String code,
                            HttpServletRequest request) {
        try {
            // 如果有code参数，说明是从飞书免登跳转过来的
            if (code != null && !code.isEmpty()) {
                // 1. 获取飞书用户信息
                Long userId = SecurityUtils.getUserId();

                // 2. 根据飞书用户ID获取系统用户
                SysUser sysUser = sysUserService.selectUserById(userId);
                if (sysUser != null) {

                    request.getSession().setAttribute("currentUser", sysUser);
                }
            }
            // 4. 继续原有逻辑（不需要重定向，保持原有URL）
            // 这里应该是你原有的业务处理逻辑
            return "priceCalculation/watchView"; // 返回原有视图
        } catch (Exception e) {
            log.error("免登处理失败", e);
            return "redirect:/login"; // 失败时跳转到登录页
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
