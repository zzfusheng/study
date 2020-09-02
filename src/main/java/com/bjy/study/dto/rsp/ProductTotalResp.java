package com.bjy.study.dto.rsp;

import java.io.Serializable;
import java.util.List;

public class ProductTotalResp implements Serializable {
    public int getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(int totalFee) {
        this.totalFee = totalFee;
    }

    public int getRealityFee() {
        return realityFee;
    }

    public void setRealityFee(int realityFee) {
        this.realityFee = realityFee;
    }

    public List<ProductDetailResp> getRespList() {
        return respList;
    }

    public void setRespList(List<ProductDetailResp> respList) {
        this.respList = respList;
    }

    private int totalFee;

    private  int realityFee;

    private List<ProductDetailResp> respList;
}
