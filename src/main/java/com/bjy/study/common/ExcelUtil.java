package com.bjy.study.common;

import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExcelUtil {
    public static Workbook getWorkbook(MultipartFile file) throws Exception {
        return WorkbookFactory.create(file.getInputStream());
    }

    public static Workbook getWorkbook(String pathName) throws Exception {
        File file = new File(pathName);
        if (!file.exists()) {

        }
        return WorkbookFactory.create(new FileInputStream(file));
    }

    /**
     * 获取sheet
     *
     * @param wb
     * @param index
     * @return
     */
    public static Sheet getSheet(Workbook wb, int index) {
        return wb.getSheetAt(index);
    }

    /**
     * 获取sheet值
     *
     * @param cell
     * @return
     */
    public static Object getCellValue(Cell cell) {
        if (cell == null) {
            return StringUtils.EMPTY;
        }
        CellType cellType = cell.getCellTypeEnum();
        if (cellType == CellType.STRING) {
            return StringUtils.trim(MessyCodeFilter(cell.getStringCellValue()));
        } else if (cellType == CellType.NUMERIC) {
            if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                return org.apache.poi.ss.usermodel.DateUtil.getJavaDate(cell.getNumericCellValue());
            } else {
                return cell.getNumericCellValue();
            }
        } else if (cellType == CellType.FORMULA) {
            if (cell.getCachedFormulaResultTypeEnum() == CellType.NUMERIC) {
                return cell.getNumericCellValue();
            }
            if (cell.getCachedFormulaResultTypeEnum() == CellType.STRING) {
                return StringUtils.trim(MessyCodeFilter(cell.getStringCellValue()));
            }
            return StringUtils.EMPTY;
        } else if (cellType == CellType._NONE) {
            return StringUtils.trim(MessyCodeFilter(cell.getStringCellValue()));
        } else if (cellType == CellType.BLANK) {
            return StringUtils.EMPTY;
        } else if (cellType == CellType.BOOLEAN) {
            return cell.getBooleanCellValue();
        } else if (cellType == CellType.ERROR) {
            return StringUtils.EMPTY;
        } else {
            return StringUtils.EMPTY;
        }
    }

    public static String getStringValue(Cell cell) {
        Object o = getCellValue(cell);
        return String.valueOf(o);
    }

    public static double getDoubleValue(Cell cell) {
        Object o = getCellValue(cell);
        if (o instanceof String) {
            return 0;
        } else if (o.getClass().equals(double.class)) {
            return (double) o;
        } else {
            return 0;
        }
    }

    public static Date getDateValue(Cell cell) {
        Object o = getCellValue(cell);
        if (o instanceof Date) {
            return (Date) o;
        } else if (o.getClass().equals(double.class)) {
            return org.apache.poi.ss.usermodel.DateUtil.getJavaDate((double) o);
        } else {
            return null;
        }
    }

    /**
     * 获取表格
     *
     * @param cell
     * @param formulaEvaluator
     * @return
     */
    public static Object getCellValue(Cell cell, FormulaEvaluator formulaEvaluator) {
        if (cell == null) {
            return null;
        }
        CellType cellType = cell.getCellTypeEnum();
        if (cellType == CellType.STRING) {
            return StringUtils.trim(MessyCodeFilter(cell.getStringCellValue()));
        } else if (cellType == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        } else if (cellType == CellType.FORMULA) {
            return String.valueOf(formulaEvaluator.evaluate(cell).getNumberValue());
        } else if (cellType == CellType._NONE) {
            return StringUtils.trim(cell.getStringCellValue());
        } else if (cellType == CellType.BLANK) {
            return StringUtils.EMPTY;
        } else if (cellType == CellType.BOOLEAN) {
            return cell.getBooleanCellValue();
        } else if (cellType == CellType.ERROR) {
            return StringUtils.EMPTY;
        }
        return null;
    }

    /**
     * 获取行数据
     *
     * @param sheet
     * @param formulaEvaluator
     * @param columnSize
     * @return
     */
    public static List<Object> getRowDatas(Sheet sheet, int index, FormulaEvaluator formulaEvaluator,
                                           Integer columnSize) {
        List<Object> datas = Lists.newArrayList();
        Row row = sheet.getRow(index);
        boolean isEmpty = true;
        if (columnSize == null) {
            columnSize = (int) row.getLastCellNum();
        }
        for (int i = row.getFirstCellNum(); i < columnSize; i++) {
            Object o = getCellValue(row.getCell(i), formulaEvaluator);
            if (o != null && StringUtils.isNotBlank(String.valueOf(o).trim())) {
                isEmpty = false;
            }
            datas.add(o);
        }
        if (isEmpty) {
            return null;
        }
        return datas;
    }

    /**
     * 获取行数据
     *
     * @param sheet
     * @param columnSize
     * @return
     */
    public static List<Object> getRowDatas(Sheet sheet, int index, Integer columnSize) {
        List<Object> datas = Lists.newArrayList();
        Row row = sheet.getRow(index);
        if (row == null) {
            return null;
        }
        boolean isEmpty = true;
        if (columnSize == null) {
            columnSize = (int) row.getLastCellNum();
        }
        for (int i = 0; i < columnSize; i++) {
            Object o = getCellValue(row.getCell(i));
            if (o != null && StringUtils.isNotBlank(String.valueOf(o).trim())) {
                isEmpty = false;
            }
            datas.add(o);
        }
        if (isEmpty) {
            return null;
        }
        return datas;
    }

    /**
     * 关闭wookbook
     *
     * @param wb
     */
    public static void close(Workbook wb) {
        if (wb != null) {
            try {
                wb.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void addStringCellToTail(Row row, Integer tailIndex, String value) {
        if (tailIndex == null) {
            tailIndex = (int) row.getLastCellNum();
        }
        Cell cell = row.createCell(tailIndex + 1, CellType.STRING);
        cell.setCellValue(value);
    }

    /**
     * 保留指定列
     *
     * @param sheet
     * @param columnNum
     * @param fromIndex
     * @param remainIndexs
     * @param remainComments
     *            保留行注释
     */
    public static void retain(Sheet sheet, int columnNum, int fromIndex, List<Integer> remainIndexs,
                              List<String> remainComments) {
        int rowNum = sheet.getLastRowNum();
        for (int i = rowNum; i > fromIndex; i--) {
            if (!remainIndexs.contains(i)) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    sheet.removeRow(row);
                }
                if (i < rowNum) {
                    sheet.shiftRows(i + 1, rowNum, -1);
                }
            } else {
                if (CollectionUtils.isNotEmpty(remainComments)) {
                    addStringCellToTail(sheet.getRow(i), columnNum, remainComments.remove(remainComments.size() - 1));
                }
            }
        }
    }

    // 非有效数字、字母、字符过滤
    private static String MessyCodeFilter(String strCont) {
        try {
            Pattern p = Pattern.compile("\\s*|\t*|\r*|\n*");
            Matcher m = p.matcher(strCont);
            String after = m.replaceAll("");
            // String temp = after.replaceAll("\\p{P}", "");
            // char[] ch = temp.trim().toCharArray();

            char[] ch = after.trim().toCharArray();

            int length = (ch != null) ? ch.length : 0;
            for (int i = 0; i < length; i++) {
                char c = ch[i];
                if (!Character.isLetterOrDigit(c)) {
                    String str = "" + ch[i];
                    // if (!str.matches("[\u4e00-\u9fa5]+")) {
                    if (!str.matches("[-0-9a-zA-Z\\u4e00-\\u9fa5|,|，|.|·|(|（|)|）|/|\\\\|、|'|`]+")) {
                        // ch[i]='\0';//该为置空，也可以用位移
                        ch[i] = ' ';// 用空格
                    }
                }
            }
            return new String(ch).replace(" ", "").trim();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return strCont.trim();
    }

}
