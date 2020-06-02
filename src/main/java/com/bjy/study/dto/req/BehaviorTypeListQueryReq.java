package com.bjy.study.dto.req;



/**
 * behaviorType 列表请求类
 */

public class BehaviorTypeListQueryReq {

    public Long getSchoolId() {
        return schoolId;
    }

    public void setSchoolId(Long schoolId) {
        this.schoolId = schoolId;
    }

    private Long schoolId;

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    private String typeName;//考核名称

	

    public void validate() {
    	
    }
}
