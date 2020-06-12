package com.bjy.study.service;

import com.bjy.study.dto.req.MessageReq;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.model.MessageBehavior;

import java.util.List;

public interface MessageBehaviorService {
    public void log(SendMessageReq req);

    public List<MessageBehavior> list(MessageReq req);
}
