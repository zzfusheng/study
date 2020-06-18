package com.bjy.study.dto.rsp;

import java.io.Serializable;
import java.util.List;

public class ProcDto implements Serializable {
    private int failNumber;

    public int getFailNumber() {
        return failNumber;
    }

    public void setFailNumber(int failNumber) {
        this.failNumber = failNumber;
    }

    public int getSuccessNumber() {
        return successNumber;
    }

    public void setSuccessNumber(int successNumber) {
        this.successNumber = successNumber;
    }

    public List<Object> getFailList() {
        return failList;
    }

    public void setFailList(List<Object> failList) {
        this.failList = failList;
    }

    private int successNumber;

    private List<Object> failList;

    public List<String> getHeaderList() {
        return headerList;
    }

    public void setHeaderList(List<String> headerList) {
        this.headerList = headerList;
    }

    //考试导入表头
    private  List<String> headerList;
 }
