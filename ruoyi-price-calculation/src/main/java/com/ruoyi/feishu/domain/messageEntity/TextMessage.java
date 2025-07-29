package com.ruoyi.feishu.domain.messageEntity;

import com.ruoyi.feishu.enums.FeishuMsgType;

/**
 * 文本消息
 */
public class TextMessage extends BaseFeishuMessage {
    private String text;

    public TextMessage(String receive_id, String text) {
        super(FeishuMsgType.TEXT, receive_id);
        this.text = text;
    }

    @Override
    public Object getContent() {
        return new Content(text);
    }

    private static class Content {
        private String text;

        public Content(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }
}