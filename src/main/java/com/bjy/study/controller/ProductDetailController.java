package com.bjy.study.controller;

import java.io.File;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.ExcelExport;
import com.bjy.study.common.FileDownLoad;
import com.bjy.study.dto.req.ProductDetailReq;
import com.bjy.study.dto.rsp.ProductDetailResp;
import com.bjy.study.dto.rsp.ProductTotalResp;
import com.bjy.study.model.ProductDetail;
import com.bjy.study.service.ProductDetailService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.JsonUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Sheet;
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
        ProductTotalResp resp =productDetailService.queryList(req);
        return ApiResultUtils.SUCCESS(resp,req.getPageDto());
    }

    @RequestMapping("export.json")
    public ApiResult export(@RequestBody ProductDetailReq req,HttpServletRequest request, HttpServletResponse response) {
//        String json = request.getParameter("param");
//        ProductDetailResp params = JsonUtil.fromJson(json, ProductDetailResp.class);
        try {
            File file = new File(("/tmp/" + UUID.randomUUID() + ".xlsx"));
            ExcelExport export = new ExcelExport(1000);
            Object[] data = new Object[11];
            Sheet sheet = export.createSheet("sheet0");
            data[0] = "姓名";
            data[1] = "联系方式";
            data[2] = "学校";
            data[3] = "年级";
            data[4] = "班级";
            data[5] = "账单名称";
            data[6] = "缴费周期";
            data[7]="支付时间";
            data[8]="状态";
            data[9]="应缴金额";

            export.setData(sheet, data);

            List<ProductDetailResp> list = null;
                list = productDetailService.queryExportList(req);
            if (CollectionUtils.isNotEmpty(list)) {
                for (ProductDetailResp dto : list) {
                    data[0] = dto.getStudentName();
                    data[1] = dto.getTel();
                    data[2] = dto.getSchoolName();
                    data[3] = dto.getGradeName();
                    data[4] = dto.getClassName();
                    data[5] = dto.getProductName();
                    data[6] = dto.getPayPeriod();

                    SimpleDateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd");
                    data[7] = sdf.format(dto.getStartTime())+"至"+sdf.format(dto.getEndTime());
                    data[8]=dto.getStateName();
                    BigDecimal b   =   new   BigDecimal(dto.getFee());
                    b=b.divide(new BigDecimal(100),2,BigDecimal.ROUND_HALF_UP);

                    data[9]=b;
                    export.setData(sheet, data);
                }
            }
            export.write(file);
            FileDownLoad fileDownLoad = new FileDownLoad(response);
            fileDownLoad.write(file, "账单明细");
            response.flushBuffer();
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            log.error("账单明细导出异常", e);
            return ApiResultUtils.ERROR(-1,"账单明细导出异常",null);
        }
        return  ApiResultUtils.SUCCESS();
    }


}
