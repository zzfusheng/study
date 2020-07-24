package com.bjy.study.dto;

import java.util.Map;

import lombok.Data;

@Data
public class WxMessageDto {

	/**
     * 消息接收人 openId
     */
    String touser;

    /**
     * 消息目标表示
     */
    String template_id;

    /**
     * 模板跳转链接（海外帐号没有跳转能力）
     */
    String url;

    /**
     * 消息内容参数
     */
    Map<String,TemplateData> data;
}
