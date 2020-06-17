package com.bjy.study.dto.rsp;

public class ExamMessage {
    private  Long examId;
    private  String examName;
    private String msg;

    private Long studentId;
    private String studentName;
    private String studentNumer;
    private Long classId;

    private String className;

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getGradeName() {
        return gradeName;
    }

    public void setGradeName(String gradeName) {
        this.gradeName = gradeName;
    }

    private String gradeName;

    private Long gradeId;

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }



    public String getStudentNumer() {
        return studentNumer;
    }

    public void setStudentNumer(String studentNumer) {
        this.studentNumer = studentNumer;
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



    public Long getGradeId() {
        return gradeId;
    }

    public void setGradeId(Long gradeId) {
        this.gradeId = gradeId;
    }

    public String getTelNUmber() {
        return telNUmber;
    }

    public void setTelNUmber(String telNUmber) {
        this.telNUmber = telNUmber;
    }

    private String telNUmber;


}
