package com.bjy.study.service;

import com.bjy.study.dto.req.ProductDetailReq;
import com.bjy.study.dto.rsp.ProductDetailResp;
import com.bjy.study.model.ProductDetail;

import java.util.List;

public interface ProductDetailService {
    List<ProductDetailResp> queryList(ProductDetailReq req);

    List<ProductDetailResp> queryMobileList(ProductDetailReq req);
}
