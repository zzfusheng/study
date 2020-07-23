package com.bjy.study.dto.rsp;

import com.bjy.study.model.BehaviorInfo;

public class BehaviorInfoResp extends BehaviorInfo {
    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    private String pic;
}
