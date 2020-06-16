package com.bjy.study.service;

import com.bjy.study.dto.req.MessageReq;
import com.bjy.study.dto.req.SendExamMessageReq;
import com.bjy.study.model.MessageExam;

import java.util.List;

public interface MessageExamService {
    void log(SendExamMessageReq req);

    List<MessageExam> list(MessageReq req);
}
