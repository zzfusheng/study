package com.bjy.study.dto.req;

import com.bjy.study.model.Parent;
import com.bjy.study.model.StudentInfo;

import java.util.List;

public class StudentInfoDto extends StudentInfo {
    //城市名称
    private  String cityName;


    private String className;

    private String gradeName;

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getGradeName() {
        return gradeName;
    }

    public void setGradeName(String gradeName) {
        this.gradeName = gradeName;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }



    public List<Parent> getParents() {
        return parents;
    }

    public void setParents(List<Parent> parents) {
        this.parents = parents;
    }

    private List<Parent> parents;

    public Long[] getCitys() {
        return citys;
    }

    public void setCitys(Long[] citys) {
        this.citys = citys;
    }

    private Long[] citys;
}
