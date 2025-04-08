package com.ruoyi.feishu.domain.messageEntity;
import com.ruoyi.feishu.enums.FeishuMsgType;

import java.util.List;

/**
 * 富文本消息
 */
public class PostMessage extends BaseFeishuMessage {
    private String title;
    private List<List<PostContentItem>> content;

    public PostMessage(String receive_id, String title, List<List<PostContentItem>> content) {
        super(FeishuMsgType.POST, receive_id);
        this.title = title;
        this.content = content;
    }

    @Override
    public Object getContent() {
        return new Content(title, content);
    }

    public static class PostContentItem {
        private String tag;
        private String text;
        private String href;
        private String user_id;
        private String image_key;

        // 根据tag类型的不同构造函数
        public static PostContentItem textItem(String text) {
            PostContentItem item = new PostContentItem();
            item.tag = "text";
            item.text = text;
            return item;
        }

        public static PostContentItem linkItem(String text, String href) {
            PostContentItem item = new PostContentItem();
            item.tag = "a";
            item.text = text;
            item.href = href;
            return item;
        }

        public static PostContentItem atItem(String user_id) {
            PostContentItem item = new PostContentItem();
            item.tag = "at";
            item.user_id = user_id;
            return item;
        }

        public static PostContentItem imageItem(String image_key) {
            PostContentItem item = new PostContentItem();
            item.tag = "img";
            item.image_key = image_key;
            return item;
        }

        // getters
        public String getTag() {
            return tag;
        }

        public String getText() {
            return text;
        }

        public String getHref() {
            return href;
        }

        public String getUser_id() {
            return user_id;
        }

        public String getImage_key() {
            return image_key;
        }
    }

    private static class Content {
        private Post post;

        public Content(String title, List<List<PostContentItem>> content) {
            this.post = new Post();
            this.post.zh_cn = new ZhCn();
            this.post.zh_cn.title = title;
            this.post.zh_cn.content = content;
        }

        private static class Post {
            private ZhCn zh_cn;
        }

        private static class ZhCn {
            private String title;
            private List<List<PostContentItem>> content;
        }
    }
}