package com.ruoyi.feishu.domain.messageEntity;


import com.ruoyi.feishu.enums.FeishuMsgType;

/**
 * 飞书基础消息类
 */
public abstract class BaseFeishuMessage {
    protected FeishuMsgType msg_type;
    protected String receive_id; // 可以是open_id, user_id 或 union_id

    public BaseFeishuMessage(FeishuMsgType msg_type, String receive_id) {
        this.msg_type = msg_type;
        this.receive_id = receive_id;
    }

    // getters
    public FeishuMsgType getMsg_type() {
        return msg_type;
    }

    public String getReceive_id() {
        return receive_id;
    }

    public abstract Object getContent();
}