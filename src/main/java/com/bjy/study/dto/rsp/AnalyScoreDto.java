package com.bjy.study.dto.rsp;


import java.io.Serializable;
import java.util.List;

public class AnalyScoreDto implements Serializable {
    public List<String> getHeadList() {
        return headList;
    }

    public void setHeadList(List<String> headList) {
        this.headList = headList;
    }

    public List<String> getSelfScoreList() {
        return selfScoreList;
    }

    public void setSelfScoreList(List<String> selfScoreList) {
        this.selfScoreList = selfScoreList;
    }

    public List<String> getRankGradeList() {
        return rankGradeList;
    }

    public void setRankGradeList(List<String> rankGradeList) {
        this.rankGradeList = rankGradeList;
    }

    public List<String> getRankClassList() {
        return rankClassList;
    }

    public void setRankClassList(List<String> rankClassList) {
        this.rankClassList = rankClassList;
    }

    public List<String> getAvgGradeList() {
        return avgGradeList;
    }

    public void setAvgGradeList(List<String> avgGradeList) {
        this.avgGradeList = avgGradeList;
    }

    public List<String> getAvgClassList() {
        return avgClassList;
    }

    public void setAvgClassList(List<String> avgClassList) {
        this.avgClassList = avgClassList;
    }

    public List<String> getHighGradeList() {
        return highGradeList;
    }

    public void setHighGradeList(List<String> highGradeList) {
        this.highGradeList = highGradeList;
    }

    public List<String> getHighClassList() {
        return highClassList;
    }

    public void setHighClassList(List<String> highClassList) {
        this.highClassList = highClassList;
    }

    private List<String> headList;

    private List<String> selfScoreList;

    private  List<String> rankGradeList;

    private List<String> rankClassList;

    private List<String> avgGradeList;


    private List<String> avgClassList;


    private  List<String> highGradeList;

    private  List<String> highClassList;
}
