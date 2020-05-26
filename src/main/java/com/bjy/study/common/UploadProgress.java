package com.bjy.study.common;

import java.io.Serializable;

public class UploadProgress implements Serializable {
    private String taskId; // 任务id

    private int status; // 任务状态

    private int totalRows; // 总数据量

    private int dealRows; // 已处理数据量

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getTotalRows() {
        return totalRows;
    }

    public void setTotalRows(int totalRows) {
        this.totalRows = totalRows;
    }

    public int getDealRows() {
        return dealRows;
    }

    public void setDealRows(int dealRows) {
        this.dealRows = dealRows;
    }

    public int getSuccess() {
        return success;
    }

    public void setSuccess(int success) {
        this.success = success;
    }

    public int getFailed() {
        return failed;
    }

    public void setFailed(int failed) {
        this.failed = failed;
    }

    public String getErrorUrl() {
        return errorUrl;
    }

    public void setErrorUrl(String errorUrl) {
        this.errorUrl = errorUrl;
    }

    private int success; // 成功数量

    private int failed; // 失败数量

    private String errorUrl;// 错误文件地址
}
