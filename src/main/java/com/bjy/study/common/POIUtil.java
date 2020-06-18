package com.bjy.study.common;

import com.bjy.study.util.ApiResultUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.util.List;

@Slf4j
public class POIUtil {

    private MultipartFile file;

    private Workbook wb;


    private Sheet sheet;

    private FormulaEvaluator formulaEvaluator;

    private List<Object> headerData; // 头部信息

    private List<List<Object>> bodyData;// 输入信息

    private List<Integer> requiredIndex;// 必填列

    private Boolean isValidate;// 头部信息是否正确

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }

    public Workbook getWb() {
        return wb;
    }

    public void setWb(Workbook wb) {
        this.wb = wb;
    }

    public Sheet getSheet() {
        return sheet;
    }

    public void setSheet(Sheet sheet) {
        this.sheet = sheet;
    }

    public FormulaEvaluator getFormulaEvaluator() {
        return formulaEvaluator;
    }

    public void setFormulaEvaluator(FormulaEvaluator formulaEvaluator) {
        this.formulaEvaluator = formulaEvaluator;
    }

    public void setHeaderData(List<Object> headerData) {
        this.headerData = headerData;
    }


    public void setBodyData(List<List<Object>> bodyData) {
        this.bodyData = bodyData;
    }

    public void setRequiredIndex(List<Integer> requiredIndex) {
        this.requiredIndex = requiredIndex;
    }

    public Boolean getValidate() {
        return isValidate;
    }

    public void setValidate(Boolean validate) {
        isValidate = validate;
    }



    /**
     * 必填标记
     */
    public final static String REQUIRED = "必填";

    /**
     * 必填项列
     */
    public final static int REQUIRED_ROW = 0;
    /**
     * 表头列
     */
    public final static int HEAD_ROW = 0;

    public String headers[];

    /**
     * 获取所有的头部信息
     *
     * @return
     */
    public String[] getHeaders() {
        return headers;
    }

    public POIUtil(MultipartFile file, String[] headers) {
        this.file = file;
        this.headers = headers;
        try {
            wb = ExcelUtil.getWorkbook(file);
            sheet = ExcelUtil.getSheet(wb, 0);
            formulaEvaluator = wb.getCreationHelper().createFormulaEvaluator();
            headerData = getHeaderData();
            bodyData = getBodyData();
            isValidate = validateHeader();
        } catch (Exception e) {
            e.printStackTrace();
            log.info("获取请求头失败");
        }
    }

    /**
     *
     * 获取头部信息
     *
     */
    public List<Object> getHeaderData() {
        return ExcelUtil.getRowDatas(sheet, HEAD_ROW, formulaEvaluator, null);
    }

    /**
     *
     * 获取输入信息
     *
     */
    public List<List<Object>> getBodyData() {
        int physicalNumberOfRows = sheet.getPhysicalNumberOfRows();
        List<List<Object>> objectList = Lists.newArrayList();
        for (int i = HEAD_ROW + 1; i < physicalNumberOfRows; i++) {
            List<Object> rowData = ExcelUtil.getRowDatas(sheet, i, headerData.size());
            if (CollectionUtils.isNotEmpty(rowData)) {
                //rowData.add(i);// 行号
                objectList.add(rowData);
            }
        }
        return objectList;
    }

    /**
     *
     * 获取必填列
     *
     */
    public List<Integer> getRequiredIndex() {
        List<Integer> indexList = Lists.newArrayList();
        List<Object> requiredColumnData = ExcelUtil.getRowDatas(sheet, REQUIRED_ROW, formulaEvaluator, null);
        int index = 0;
        for (Object object : requiredColumnData) {
            if (REQUIRED.equals(object)) {
                indexList.add(index);
            }
            index++;
        }
        return indexList;
    }

    /**
     *
     * 校验头部信息
     *
     */
    public boolean validateHeader() {
        if (CollectionUtils.isNotEmpty(headerData)) {
            String[] headers = getHeaders();
            if (headers != null && headerData.size() == headers.length) {
                for (int i = 0; i < headers.length; i++) {
                    if (!headers[i].equals(String.valueOf(headerData.get(i)))) {
                        return false;
                    }
                }
                return true;
            }
        }
        return false;
    }
}
