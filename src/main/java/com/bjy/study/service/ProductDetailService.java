package com.bjy.study.service;

import com.bjy.study.dto.req.ProductDetailReq;
import com.bjy.study.dto.rsp.ProductDetailResp;
import com.bjy.study.dto.rsp.ProductTotalResp;

import java.util.List;

public interface ProductDetailService {
    ProductTotalResp queryList(ProductDetailReq req);

    List<ProductDetailResp> queryMobileList(ProductDetailReq req);

    List<ProductDetailResp> queryExportList(ProductDetailReq req);
}
