package com.ruoyi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class FeishuConfig {

    private String appId;
    private String appSecret;

    private String redirectUrl = "http://internalai1.xajuzi.com/oauth/callback";
    private String authUrl = "https://open.feishu.cn/open-apis/authen/v1/access_token";
    private String userInfoUrl = "https://open.feishu.cn/open-apis/contact/v1/user/batch_get_id";

    // Getter 和 Setter 方法
    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }

    public String getAuthUrl() {
        return authUrl;
    }

    public String getUserInfoUrl() {
        return userInfoUrl;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }
}
