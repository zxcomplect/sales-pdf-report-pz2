package com.example.sales.adapter.report;

import com.example.sales.domain.ReportData;
import com.example.sales.domain.Sale;
import com.example.sales.port.ExcelReportGenerator;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
public class ApachePoiExcelReportGenerator implements ExcelReportGenerator {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Override
    public byte[] generate(ReportData reportData) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet salesSheet = workbook.createSheet("Продажі");
            Sheet summarySheet = workbook.createSheet("Підсумки");

            CellStyle headerStyle = headerStyle(workbook);
            fillSalesSheet(salesSheet, headerStyle, reportData);
            fillSummarySheet(summarySheet, headerStyle, reportData);

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (Exception error) {
            throw new ReportGenerationException("Не вдалося сформувати Excel-звіт", error);
        }
    }

    private void fillSalesSheet(Sheet sheet, CellStyle headerStyle, ReportData reportData) {
        int rowIndex = 0;
        Row title = sheet.createRow(rowIndex++);
        title.createCell(0).setCellValue("Звіт про продажі: " + reportData.from() + " - " + reportData.to());

        Row header = sheet.createRow(rowIndex++);
        String[] columns = {"ID", "Менеджер", "Товар", "Сума", "Дата", "Регіон"};
        for (int i = 0; i < columns.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
        }

        for (Sale sale : reportData.sales()) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(sale.id());
            row.createCell(1).setCellValue(sale.manager());
            row.createCell(2).setCellValue(sale.product());
            row.createCell(3).setCellValue(sale.amount().doubleValue());
            row.createCell(4).setCellValue(sale.date().format(DATE_FORMAT));
            row.createCell(5).setCellValue(sale.region());
        }

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void fillSummarySheet(Sheet sheet, CellStyle headerStyle, ReportData reportData) {
        int rowIndex = 0;
        Row totalRow = sheet.createRow(rowIndex++);
        totalRow.createCell(0).setCellValue("Загальна сума");
        totalRow.createCell(1).setCellValue(reportData.summary().totalAmount().doubleValue());
        rowIndex++;

        rowIndex = addMapTable(sheet, headerStyle, rowIndex, "Підсумки по регіонах", "Регіон", reportData.summary().totalByRegion());
        rowIndex++;
        addMapTable(sheet, headerStyle, rowIndex, "Топ менеджерів", "Менеджер", reportData.summary().totalByManager());

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private int addMapTable(Sheet sheet, CellStyle headerStyle, int rowIndex, String title, String firstColumn, Map<String, BigDecimal> values) {
        Row titleRow = sheet.createRow(rowIndex++);
        titleRow.createCell(0).setCellValue(title);

        Row header = sheet.createRow(rowIndex++);
        Cell first = header.createCell(0);
        first.setCellValue(firstColumn);
        first.setCellStyle(headerStyle);
        Cell second = header.createCell(1);
        second.setCellValue("Сума");
        second.setCellStyle(headerStyle);

        for (Map.Entry<String, BigDecimal> entry : values.entrySet()) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue().doubleValue());
        }
        return rowIndex;
    }

    private CellStyle headerStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        return style;
    }
}
