package com.bjy.study.common;

public class SheetInfo {
    public int getSheetIndex() {
        return sheetIndex;
    }

    public void setSheetIndex(int sheetIndex) {
        this.sheetIndex = sheetIndex;
    }

    public String getSheetName() {
        return sheetName;
    }

    public void setSheetName(String sheetName) {
        this.sheetName = sheetName;
    }

    public int getRowCount() {
        return rowCount;
    }

    public void setRowCount(int rowCount) {
        this.rowCount = rowCount;
    }

    public int getColCount() {
        return colCount;
    }

    public void setColCount(int colCount) {
        this.colCount = colCount;
    }

    /**
     * sheet页索引
     */
    private int sheetIndex;

    /**
     * sheet页名称
     */
    private String sheetName;

    /**
     * 行数
     */
    private int rowCount = 0;

    /**
     * 列数
     */
    private int colCount = 0;

    public void addRowCount() {
        this.rowCount++;
    }
}
