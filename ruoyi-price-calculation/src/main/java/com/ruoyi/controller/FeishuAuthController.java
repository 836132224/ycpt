package com.ruoyi.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.config.FeishuConfig;
import com.ruoyi.domain.UserBasicInfo;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.service.FeishuAuthService;
import com.ruoyi.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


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
            System.out.println("Local User: " + user);
            // 4. 将token返回给前端
            LoginUser loginUser = new LoginUser();
            loginUser.setUser(user);
            loginUser.setDeptId(user.getDeptId());
            loginUser.setUserId(user.getUserId());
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

//    /**
//     * 飞书回调接口
//     */
//    @GetMapping("/callback")
//    public void callback(@RequestParam String code,
//                         HttpServletResponse response) {
//        try {
//            // 1. 通过code获取access_token
//            String accessToken = feishuAuthService.getAccessToken(code);
//            System.out.println("Access Token: " + accessToken);
//
//            // 2. 获取用户信息
//            UserBasicInfo userBasicInfo = feishuAuthService.getUserBasicInfo(accessToken);
//            System.out.println("User Basic Info: " + userBasicInfo);
//
//            // 3. 查找或创建本地用户
//            SysUser user = userService.selectUserByFeishuUnionId(userBasicInfo.getUnion_id());
//            if (Objects.nonNull(user)) {
//                System.out.println("Local User: " + user);
//                // 4. 若依系统登录
//                LoginUser loginUser = new LoginUser();
//                loginUser.setUser(user);
//                loginUser.setDeptId(user.getDeptId());
//                loginUser.setUserId(user.getUserId());
//                String token = tokenService.createToken(loginUser);
//                System.out.println("Generated Token: " + token);
//
//                // 6. 重定向到index页面
//                String url = "http://172.16.13.142:81/index";
//                response.sendRedirect(url);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//            // 处理异常，例如重定向到错误页面
//            try {
//                response.sendRedirect("http://172.16.13.142:81/error");
//            } catch (IOException ex) {
//                ex.printStackTrace();
//            }
//        }
//    }


//    private SysUser registerFeishuUser(UserBasicInfo userBasicInfo) {
//        // 自动注册逻辑
//        SysUser user = new SysUser();
//        user.setFeishuUnionId(userBasicInfo.getUnion_id());
//        user.setFeishuUserId(userBasicInfo.getOpen_id());
//        user.setUserName(userBasicInfo.getName());
//        user.setNickName(userBasicInfo.getEn_name());
////        user.setAvatar(userBasicInfo.getAvatar_url());
//        userService.insertUser(user);
//        return user;
//    }


}
