package com.bjy.study.util;

import com.bjy.study.common.SheetInfo;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFCell;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class ExcelExport {
    private SXSSFWorkbook workbook;
    private Map<String, SheetInfo> sheetRowsCols = new HashMap<String, SheetInfo>();
    private CellStyle dateTimeStyle;

    private CellStyle dateStyle;
    private Calendar calendar;
    private Map<String, Integer> sheetColumnWidth = new HashMap<String, Integer>();

    public ExcelExport() {
        this(500);
    }

    public ExcelExport(int cacheRow) {
        workbook = new SXSSFWorkbook(cacheRow);
        dateStyle = workbook.createCellStyle();
        dateTimeStyle = workbook.createCellStyle();
        CreationHelper helper = workbook.getCreationHelper();
        dateStyle.setDataFormat(helper.createDataFormat().getFormat("yyyy-MM-dd"));
        dateTimeStyle.setDataFormat(helper.createDataFormat().getFormat("yyyy-MM-dd HH:mm:ss"));
        calendar = Calendar.getInstance();
    }

    /**
     * 创建工作表
     *
     * @param sheetName 工作表名称
     * @return sheet
     */
    public Sheet createSheet(String sheetName) {
        return createSheet(sheetName, 5000);
    }

    /**
     * 创建工作表
     *
     * @param sheetName 工作表名称
     * @param columnWidth 列宽,所有列相同
     * @return sheet
     */
    public Sheet createSheet(String sheetName, int columnWidth) {
        if (sheetRowsCols.containsKey(sheetName))
            throw new RuntimeException("工作表" + sheetName + "已存在，不能重复创建");
        SheetInfo info = new SheetInfo();
        info.setColCount(0);
        info.setRowCount(0);
        sheetRowsCols.put(sheetName, info);
        sheetColumnWidth.put(sheetName, columnWidth);
        return workbook.createSheet(sheetName);
    }

    /**
     * 创建工作表
     *
     * @param sheetName 工作表名称
     * @param columnWidths 列宽
     * @return sheet
     */
    public Sheet createSheet(String sheetName, int[] columnWidths) {
        if (sheetRowsCols.containsKey(sheetName))
            throw new RuntimeException("工作表" + sheetName + "已存在，不能重复创建");
        SheetInfo info = new SheetInfo();
        info.setColCount(0);
        info.setRowCount(0);
        sheetRowsCols.put(sheetName, info);
        Sheet sheet = workbook.createSheet(sheetName);
        for (int i = 0; i < columnWidths.length; i++) {
            sheet.setColumnWidth(i, columnWidths[i]);
        }
        return sheet;
    }

    /**
     * 判断工作表名称存在
     *
     * @param sheetName 工作表名称
     * @return boolean
     */
    public boolean existsSheet(String sheetName) {
        return sheetRowsCols.containsKey(sheetName);
    }

    /**
     * 设置数据
     *
     * @param sheet 工作表
     * @param cells 行数据
     * @throws IOException 异常
     */
    public void setData(Sheet sheet, Object[] cells) throws IOException {

        SheetInfo info = sheetRowsCols.get(sheet.getSheetName());
        if (cells.length > info.getColCount())
            info.setColCount(cells.length);
        int rowIndex = info.getRowCount();

        Row row = sheet.createRow(rowIndex);
        Cell cell;
        Object obj;
        for (int i = 0; i < cells.length; i++) {
            obj = cells[i];
            cell = row.createCell(i);
            if (obj == null) {
                cell.setCellType(XSSFCell.CELL_TYPE_BLANK);
            }
            if (obj instanceof String) {
                cell.setCellType(XSSFCell.CELL_TYPE_STRING);
                cell.setCellValue((String) obj);
            } else if (obj instanceof Boolean) {
                cell.setCellType(XSSFCell.CELL_TYPE_BOOLEAN);
                cell.setCellValue((Boolean) obj);
            } else if (obj instanceof Number) {
                cell.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
                cell.setCellValue(((Number) obj).doubleValue());
            } else if (obj instanceof Date) {
                cell.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
                cell.setCellValue((Date) obj);
                CellStyle cellStyle = workbook.createCellStyle();
                CreationHelper helper = workbook.getCreationHelper();
                if (existHourMinuteSecond((Date) obj)) {
                    cellStyle.setDataFormat(helper.createDataFormat().getFormat("yyyy-MM-dd HH:mm:ss"));
                } else {
                    cellStyle.setDataFormat(helper.createDataFormat().getFormat("yyyy-MM-dd"));
                }
                cell.setCellStyle(cellStyle);
            } else if (obj instanceof Calendar) {
                cell.setCellType(XSSFCell.CELL_TYPE_NUMERIC);
                cell.setCellValue((Calendar) obj);
                cell.setCellStyle(existHourMinuteSecond((Calendar) obj) ? dateTimeStyle : dateStyle);
            } else {
                cell.setCellType(XSSFCell.CELL_TYPE_BLANK);
            }
        }
        info.addRowCount();
    }

    /**
     * 设置数据
     *
     * @param sheetName 工作表名称
     * @param cells 行数据
     * @throws IOException 异常
     */
    public void setData(String sheetName, Object[] cells) throws IOException {
        setData(workbook.getSheet(sheetName), cells);
    }

    /**
     * 输出excel文件
     *
     * @param file excel2007文件
     * @throws IOException 异常
     */
    public void write(File file) throws IOException {
        Sheet sheet;
        SheetInfo sheetInfo;
        String sheetName;
        for (Map.Entry<String, SheetInfo> entry : sheetRowsCols.entrySet()) {
            sheetName = entry.getKey();
            sheetInfo = entry.getValue();
            if (sheetColumnWidth.containsKey(sheetName)) {
                sheet = workbook.getSheet(sheetName);
                for (int i = 0; i < sheetInfo.getColCount(); i++) {
                    sheet.setColumnWidth(i, sheetColumnWidth.get(sheetName));
                }
            }
        }

        OutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(file);
            workbook.write(outputStream);
        } finally {
            IOUtils.closeQuietly(outputStream);
        }
    }

    private boolean existHourMinuteSecond(Date date) {
        calendar.setTime(date);
        return calendar.get(Calendar.HOUR_OF_DAY) != 0 || calendar.get(Calendar.MINUTE) != 0
                || calendar.get(Calendar.SECOND) != 0;
    }

    private boolean existHourMinuteSecond(Calendar calendar) {
        return calendar.get(Calendar.HOUR_OF_DAY) != 0 || calendar.get(Calendar.MINUTE) != 0
                || calendar.get(Calendar.SECOND) != 0;
    }

    public CellStyle createCellStyle() {
        return workbook.createCellStyle();
    }
}
