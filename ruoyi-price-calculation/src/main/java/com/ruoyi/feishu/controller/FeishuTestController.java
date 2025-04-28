package com.ruoyi.feishu.controller;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.feishu.domain.UserBasicInfo;
import com.ruoyi.feishu.service.FeishuAuthService;
import com.ruoyi.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;

import static com.ruoyi.framework.datasource.DynamicDataSourceContextHolder.log;

public class FeishuTestController {

    @Autowired
    private FeishuAuthService feishuAuthService;

    @Autowired
    private ISysUserService userService;

    @GetMapping("/priceCalculation/watchView")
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
}
