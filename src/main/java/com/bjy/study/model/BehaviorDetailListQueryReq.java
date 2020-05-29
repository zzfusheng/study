package com.bjy.study.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * behaviorDetail 列表请求类
 */
public class BehaviorDetailListQueryReq {

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    private String name;//考核项名称

	

    public void validate() {
    	
    }
}
