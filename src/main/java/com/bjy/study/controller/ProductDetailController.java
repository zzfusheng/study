package com.bjy.study.controller;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.ProductDetailReq;
import com.bjy.study.dto.rsp.ProductDetailResp;
import com.bjy.study.model.ProductDetail;
import com.bjy.study.service.ProductDetailService;
import com.bjy.study.util.ApiResultUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;


import lombok.extern.slf4j.Slf4j;
/**
 * 账单明细 控制层
 * @author zm
 *
 */
@Controller
@RequestMapping("/productDetail")
@Slf4j
public class ProductDetailController {
    @Autowired
    private ProductDetailService productDetailService;


    @ResponseBody
    @RequestMapping("list.json")
    public ApiResult list(@RequestBody ProductDetailReq req) {
        List<ProductDetailResp> detailList =productDetailService.queryList(req);
        return ApiResultUtils.SUCCESS(detailList,req.getPageDto());
    }


}
