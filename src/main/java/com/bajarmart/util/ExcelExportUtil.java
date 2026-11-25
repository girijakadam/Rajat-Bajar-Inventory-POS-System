package com.bajarmart.util;

import com.bajarmart.dao.ReportDAO.ReportSummary;
import com.bajarmart.dao.ReportDAO.TopProduct;
import com.bajarmart.model.Sale;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Utility class for exporting Sales Reports to Microsoft Excel (.xlsx) using Apache POI.
 * 
 * @author Bajar Mart Team
 */
public class ExcelExportUtil {

    public static void exportSalesToExcel(List<Sale> sales, ReportSummary summary, List<TopProduct> topProducts,
                                         String startDate, String endDate, OutputStream out) throws IOException {

        try (Workbook workbook = new XSSFWorkbook()) {
            
            // -------------------------------------------------------------
            // Cell Styles Setup
            // -------------------------------------------------------------
            Font titleFont = workbook.createFont();
            titleFont.setFontName("Calibri");
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setBold(true);
            titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());

            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);

            Font headerFont = workbook.createFont();
            headerFont.setFontName("Calibri");
            headerFont.setFontHeightInPoints((short) 11);
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.INDIGO.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle numStyle = workbook.createCellStyle();
            numStyle.cloneStyleFrom(dataStyle);
            numStyle.setAlignment(HorizontalAlignment.RIGHT);

            CellStyle summaryLabelStyle = workbook.createCellStyle();
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            summaryLabelStyle.setFont(boldFont);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

            // -------------------------------------------------------------
            // SHEET 1: Sales Transactions Log
            // -------------------------------------------------------------
            Sheet sheet1 = workbook.createSheet("Sales Transactions");
            int rowIdx = 0;

            // Report Title Row
            Row titleRow = sheet1.createRow(rowIdx++);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("RAJAT BAJAR - SUPERMARKET SALES REPORT");
            titleCell.setCellStyle(titleStyle);

            // Sub-header Info Row
            Row subRow = sheet1.createRow(rowIdx++);
            String dateRangeStr = "Date Range: " + 
                (startDate != null && !startDate.isEmpty() ? startDate : "All Time") + 
                " to " + 
                (endDate != null && !endDate.isEmpty() ? endDate : "Today") +
                " | Exported On: " + sdf.format(new Date());
            subRow.createCell(0).setCellValue(dateRangeStr);

            rowIdx++; // Blank space

            // KPI Summary Cards Section
            Row kpiHeaderRow = sheet1.createRow(rowIdx++);
            Cell kpiHeaderCell = kpiHeaderRow.createCell(0);
            kpiHeaderCell.setCellValue("EXECUTIVE SUMMARY METRICS");
            kpiHeaderCell.setCellStyle(summaryLabelStyle);

            Row kpiRow1 = sheet1.createRow(rowIdx++);
            kpiRow1.createCell(0).setCellValue("Total Orders:");
            kpiRow1.createCell(1).setCellValue(summary.getTotalOrders());

            kpiRow1.createCell(3).setCellValue("Total Revenue (INR):");
            kpiRow1.createCell(4).setCellValue(summary.getTotalRevenue());

            Row kpiRow2 = sheet1.createRow(rowIdx++);
            kpiRow2.createCell(0).setCellValue("Avg Order Value (INR):");
            kpiRow2.createCell(1).setCellValue(summary.getAvgOrderValue());

            kpiRow2.createCell(3).setCellValue("Total GST Collected (INR):");
            kpiRow2.createCell(4).setCellValue(summary.getTotalGst());

            rowIdx += 2; // Blank space

            // Table Headers
            String[] headers = {
                "Invoice #", "Sale Date & Time", "Customer Name", "Customer Mobile", 
                "Payment Mode", "Items Qty", "Discount (INR)", "GST (INR)", "Total Amount (INR)", "Cashier"
            };

            Row tableHeaderRow = sheet1.createRow(rowIdx++);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = tableHeaderRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Table Rows
            if (sales != null && !sales.isEmpty()) {
                for (Sale s : sales) {
                    Row row = sheet1.createRow(rowIdx++);

                    Cell c0 = row.createCell(0); c0.setCellValue(s.getInvoiceNumber()); c0.setCellStyle(dataStyle);
                    Cell c1 = row.createCell(1); c1.setCellValue(s.getSaleDate() != null ? sdf.format(s.getSaleDate()) : "-"); c1.setCellStyle(dataStyle);
                    Cell c2 = row.createCell(2); c2.setCellValue(s.getCustomerName() != null ? s.getCustomerName() : "Walk-in Customer"); c2.setCellStyle(dataStyle);
                    Cell c3 = row.createCell(3); c3.setCellValue(s.getCustomerMobile() != null ? s.getCustomerMobile() : "-"); c3.setCellStyle(dataStyle);
                    Cell c4 = row.createCell(4); c4.setCellValue(s.getPaymentMode()); c4.setCellStyle(dataStyle);
                    
                    int totalQty = (s.getItems() != null) ? s.getItems().stream().mapToInt(item -> item.getQuantity()).sum() : 0;
                    Cell c5 = row.createCell(5); c5.setCellValue(totalQty); c5.setCellStyle(numStyle);
                    
                    Cell c6 = row.createCell(6); c6.setCellValue(s.getDiscount()); c6.setCellStyle(numStyle);
                    Cell c7 = row.createCell(7); c7.setCellValue(s.getGst()); c7.setCellStyle(numStyle);
                    Cell c8 = row.createCell(8); c8.setCellValue(s.getTotalAmount()); c8.setCellStyle(numStyle);
                    Cell c9 = row.createCell(9); c9.setCellValue(s.getCashierName() != null ? s.getCashierName() : "System"); c9.setCellStyle(dataStyle);
                }
            }

            // Auto-fit columns
            for (int i = 0; i < headers.length; i++) {
                sheet1.autoSizeColumn(i);
            }

            // -------------------------------------------------------------
            // SHEET 2: Top Selling Products
            // -------------------------------------------------------------
            Sheet sheet2 = workbook.createSheet("Top Selling Products");
            int rowIdx2 = 0;

            Row topTitleRow = sheet2.createRow(rowIdx2++);
            Cell topTitleCell = topTitleRow.createCell(0);
            topTitleCell.setCellValue("TOP SELLING PRODUCTS SUMMARY");
            topTitleCell.setCellStyle(titleStyle);

            rowIdx2++; // Blank line

            String[] topHeaders = {"Product ID", "Product Name", "Barcode", "Total Quantity Sold", "Total Revenue (INR)"};
            Row topHeaderRow = sheet2.createRow(rowIdx2++);
            for (int i = 0; i < topHeaders.length; i++) {
                Cell cell = topHeaderRow.createCell(i);
                cell.setCellValue(topHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            if (topProducts != null && !topProducts.isEmpty()) {
                for (TopProduct tp : topProducts) {
                    Row row = sheet2.createRow(rowIdx2++);
                    Cell c0 = row.createCell(0); c0.setCellValue(tp.getProductId()); c0.setCellStyle(dataStyle);
                    Cell c1 = row.createCell(1); c1.setCellValue(tp.getProductName() != null ? tp.getProductName() : "N/A"); c1.setCellStyle(dataStyle);
                    Cell c2 = row.createCell(2); c2.setCellValue(tp.getBarcode() != null ? tp.getBarcode() : "-"); c2.setCellStyle(dataStyle);
                    Cell c3 = row.createCell(3); c3.setCellValue(tp.getTotalQuantitySold()); c3.setCellStyle(numStyle);
                    Cell c4 = row.createCell(4); c4.setCellValue(tp.getTotalRevenue()); c4.setCellStyle(numStyle);
                }
            }

            for (int i = 0; i < topHeaders.length; i++) {
                sheet2.autoSizeColumn(i);
            }

            // Write workbook to output stream
            workbook.write(out);
        }
    }
}
