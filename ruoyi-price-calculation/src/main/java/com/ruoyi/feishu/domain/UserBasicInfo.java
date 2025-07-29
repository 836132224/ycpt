package com.ruoyi.feishu.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: liqi
 * @date: 2025/03/27 11:46
 * @description:飞书用户信息实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserBasicInfo {

    private String open_id;

    private String union_id;

    private String avatar_big;

    private String avatar_middle;

    private String avatar_thumb;

    private String avatar_url;

    private String en_name;

    private String name;

    private String tenant_key;

}



