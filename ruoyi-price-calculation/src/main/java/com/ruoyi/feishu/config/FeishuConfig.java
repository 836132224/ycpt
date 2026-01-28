package com.ruoyi.feishu.config;

import com.lark.oapi.Client;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * 飞书相关参数配置类
 */
@Component
@ConfigurationProperties(prefix = "app")
public class FeishuConfig {

    private String appId;
    private String appSecret;
    private String approvalCode;

    private String approvalCodeNew;

    private String approvalCodeXX;

    private String approvalCodeNewCB;

    private String testUrl;
    private String prodUrl;

    private String xxtestUrl;
    private String xxprodUrl;

    private String prefixUrl;

    private String redirectUrl = "https://yc.xajuzi.com/oauth/callback";
    private String authUrl = "https://open.feishu.cn/open-apis/authen/v1/access_token";
    private String userInfoUrl = "https://open.feishu.cn/open-apis/contact/v1/user/batch_get_id";

    private String approvalDetail = "https://yc.xajuzi.com/priceCalculation/liveBroadcast";

    private String approvalApi = "https://open.feishu.cn/open-apis/approval/v4";


    public String getPrefixUrl() {
        return prefixUrl;
    }

    public void setPrefixUrl(String prefixUrl) {
        this.prefixUrl = prefixUrl;
    }

    public String getApprovalCodeNewCB() {
        return approvalCodeNewCB;
    }

    public void setApprovalCodeNewCB(String approvalCodeNewCB) {
        this.approvalCodeNewCB = approvalCodeNewCB;
    }

    public String getXxtestUrl() {
        return xxtestUrl;
    }

    public void setXxtestUrl(String xxtestUrl) {
        this.xxtestUrl = xxtestUrl;
    }

    public String getXxprodUrl() {
        return xxprodUrl;
    }

    public void setXxprodUrl(String xxprodUrl) {
        this.xxprodUrl = xxprodUrl;
    }

    public String getApprovalCodeXX() {
        return approvalCodeXX;
    }

    public void setApprovalCodeXX(String approvalCodeXX) {
        this.approvalCodeXX = approvalCodeXX;
    }

    public String getTestUrl() {
        return testUrl;
    }

    public void setTestUrl(String testUrl) {
        this.testUrl = testUrl;
    }

    public String getProdUrl() {
        return prodUrl;
    }

    public void setProdUrl(String prodUrl) {
        this.prodUrl = prodUrl;
    }

    public String getApprovalCodeNew() {
        return approvalCodeNew;
    }

    public void setApprovalCodeNew(String approvalCodeNew) {
        this.approvalCodeNew = approvalCodeNew;
    }

    public String getApprovalApi() {
        return approvalApi;
    }

    public void setApprovalApi(String approvalApi) {
        this.approvalApi = approvalApi;
    }

    public String getApprovalDetail() {
        return approvalDetail;
    }

    public void setApprovalDetail(String approvalDetail) {
        this.approvalDetail = approvalDetail;
    }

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

    public String getApprovalCode() {
        return approvalCode;
    }

    public void setApprovalCode(String approvalCode) {
        this.approvalCode = approvalCode;
    }

    public void setAuthUrl(String authUrl) {
        this.authUrl = authUrl;
    }

    public void setUserInfoUrl(String userInfoUrl) {
        this.userInfoUrl = userInfoUrl;
    }


    @Bean
    public Client feishuClient() {
        return Client.newBuilder(appId, appSecret)
                .build();
    }
}
