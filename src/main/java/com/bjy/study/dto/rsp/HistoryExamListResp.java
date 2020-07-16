package com.bjy.study.dto.rsp;

import java.io.Serializable;
import java.util.List;

public class HistoryExamListResp implements Serializable {
    public List<IdAndNameDto> getNameDtoList() {
        return nameDtoList;
    }

    public void setNameDtoList(List<IdAndNameDto> nameDtoList) {
        this.nameDtoList = nameDtoList;
    }

    public List<String> getSelfList() {
        return selfList;
    }

    public void setSelfList(List<String> selfList) {
        this.selfList = selfList;
    }

    public List<String> getMaxClassList() {
        return maxClassList;
    }

    public void setMaxClassList(List<String> maxClassList) {
        this.maxClassList = maxClassList;
    }

    public List<String> getMaxGradeList() {
        return maxGradeList;
    }

    public void setMaxGradeList(List<String> maxGradeList) {
        this.maxGradeList = maxGradeList;
    }

    public List<String> getAvgGradeList() {
        return avgGradeList;
    }

    public void setAvgGradeList(List<String> avgGradeList) {
        this.avgGradeList = avgGradeList;
    }

    public List<String> getRankClassList() {
        return rankClassList;
    }

    public void setRankClassList(List<String> rankClassList) {
        this.rankClassList = rankClassList;
    }

    public List<String> getRankGradeList() {
        return rankGradeList;
    }

    public void setRankGradeList(List<String> rankGradeList) {
        this.rankGradeList = rankGradeList;
    }

    private List<IdAndNameDto> nameDtoList;

    private List<String> selfList;

    private List<String> maxClassList;

    private List<String> maxGradeList;

    private List<String> avgGradeList;

    private List<String> rankClassList;


    private List<String> rankGradeList;

    public List<String> getNameList() {
        return nameList;
    }

    public void setNameList(List<String> nameList) {
        this.nameList = nameList;
    }

    private  List<String> nameList;

}
