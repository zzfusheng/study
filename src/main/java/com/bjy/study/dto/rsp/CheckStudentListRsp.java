package com.bjy.study.dto.rsp;

import java.util.Date;

import lombok.Data;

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
    private long checkStartLong;
    private Date checkEnd;
    private long checkEndLong;
    private String checkDate;
    private Integer conditionStart;// 1 正常入校  2 迟到   3 请假  4 旷课
    private Integer conditionEnd;// 1 正常出校  2 早退   3 请假  4 旷课
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getStudentNo() {
		return studentNo;
	}
	public void setStudentNo(String studentNo) {
		this.studentNo = studentNo;
	}
	public String getStudentNumber() {
		return studentNumber;
	}
	public void setStudentNumber(String studentNumber) {
		this.studentNumber = studentNumber;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getPinyin() {
		return pinyin;
	}
	public void setPinyin(String pinyin) {
		this.pinyin = pinyin;
	}
	public Long getGradeId() {
		return gradeId;
	}
	public void setGradeId(Long gradeId) {
		this.gradeId = gradeId;
	}
	public Long getClassId() {
		return classId;
	}
	public void setClassId(Long classId) {
		this.classId = classId;
	}
	public String getClassName() {
		return className;
	}
	public void setClassName(String className) {
		this.className = className;
	}
	public String getTelNumber() {
		return telNumber;
	}
	public void setTelNumber(String telNumber) {
		this.telNumber = telNumber;
	}
	public String getPic() {
		return pic;
	}
	public void setPic(String pic) {
		this.pic = pic;
	}
	public Date getCheckStart() {
		return checkStart;
	}
	public void setCheckStart(Date checkStart) {
		this.checkStart = checkStart;
	}
	public long getCheckStartLong() {
		return checkStart != null?checkStart.getTime():checkStartLong;
	}
	public void setCheckStartLong(long checkStartLong) {
		this.checkStartLong = checkStartLong;
	}
	public Date getCheckEnd() {
		return checkEnd;
	}
	public void setCheckEnd(Date checkEnd) {
		this.checkEnd = checkEnd;
	}
	public long getCheckEndLong() {
		return checkEnd != null ? checkEnd.getTime():checkEndLong;
	}
	public void setCheckEndLong(long checkEndLong) {
		this.checkEndLong = checkEndLong;
	}
	public String getCheckDate() {
		return checkDate;
	}
	public void setCheckDate(String checkDate) {
		this.checkDate = checkDate;
	}
	public Integer getConditionStart() {
		return conditionStart;
	}
	public void setConditionStart(Integer conditionStart) {
		this.conditionStart = conditionStart;
	}
	public Integer getConditionEnd() {
		return conditionEnd;
	}
	public void setConditionEnd(Integer conditionEnd) {
		this.conditionEnd = conditionEnd;
	}
    
    
}
