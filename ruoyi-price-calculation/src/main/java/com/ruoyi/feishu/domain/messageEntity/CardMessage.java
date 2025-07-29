package com.ruoyi.feishu.domain.messageEntity;

import com.ruoyi.feishu.enums.FeishuMsgType;

import java.util.Arrays;
import java.util.List;

public class CardMessage extends BaseFeishuMessage {
    private CardConfig config;
    private CardHeader header;
    private List<CardElement> elements;

    public CardMessage(String receive_id, CardConfig config, CardHeader header, List<CardElement> elements) {
        super(FeishuMsgType.CARD, receive_id);
        this.config = config;
        this.header = header;
        this.elements = elements;
    }

    @Override
    public Object getContent() {
        return new Card(config, header, elements);
    }

    public static class CardConfig {
        private boolean wide_screen_mode;
        private boolean enable_forward;

        public CardConfig(boolean wide_screen_mode, boolean enable_forward) {
            this.wide_screen_mode = wide_screen_mode;
            this.enable_forward = enable_forward;
        }
    }

    public static class CardHeader {
        private String title;
        private String template;

        public CardHeader(String title, String template) {
            this.title = title;
            this.template = template;
        }
    }

    public static class CardElement {
        private String tag;
        private Object content;

        public static CardElement textElement(String text) {
            CardElement element = new CardElement();
            element.tag = "div";
            element.content = new TextContent(text);
            return element;
        }

        public static CardElement buttonElement(String text, String url) {
            CardElement element = new CardElement();
            element.tag = "action";
            element.content = new ActionContent(text, url);
            return element;
        }

        private static class TextContent {
            private String tag = "lark_md";
            private String content;

            public TextContent(String content) {
                this.content = content;
            }
        }

        private static class ActionContent {
            private List<Button> actions;

            public ActionContent(String text, String url) {
                this.actions = Arrays.asList(new Button(text, url)); // 修改这里
            }

            private static class Button {
                private String tag = "button";
                private Text text;
                private String url;
                private String type = "default";

                public Button(String text, String url) {
                    this.text = new Text(text);
                    this.url = url;
                }

                private static class Text {
                    private String tag = "plain_text";
                    private String content;

                    public Text(String content) {
                        this.content = content;
                    }
                }
            }
        }

    }

    private static class Card {
        private CardConfig config;
        private CardHeader header;
        private List<CardElement> elements;

        public Card(CardConfig config, CardHeader header, List<CardElement> elements) {
            this.config = config;
            this.header = header;
            this.elements = elements;
        }
    }
}