package com.ruoyi.service;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.domain.UserBasicInfo;

import java.util.Map;

/**
 * author: lq
 * create: 2025-03-27 10:51
 * description：飞书权限校验业务接口
 */
public interface FeishuAuthService {

    /**
     * 根据授权码获取accessToken
     * @param code
     * @return
     */
    public String getAccessToken(String code);

    /**
     * 根据accessToken获取用户基本信息
     * @param accessToken
     * @return
     */
    public UserBasicInfo getUserBasicInfo(String accessToken);

    /**
     * 根据accessToken获取用户信息
     * @param accessToken
     * @return
     */
    public Map<String, Object> getUserInfo(String accessToken,String userId);
}
