package com.bjy.study.dto.rsp;

import java.util.Date;

import lombok.Data;

@Data
public class CheckStudentListRsp {

	private Long id;
    private String studentNo;
    private String studentNumber;
    private String name;
    private String pinyin;
    private Long gradeId;
    private Long classId;
    private String className;
    private String telNumber;
    private String pic;
    private Date checkStart;
    private Date checkEnd;
    private String checkDate;
    private Integer conditionStart;// 1 正常入校  2 迟到   3 请假  4 旷课
    private Integer conditionEnd;// 1 正常出校  2 早退   3 请假  4 旷课
}
