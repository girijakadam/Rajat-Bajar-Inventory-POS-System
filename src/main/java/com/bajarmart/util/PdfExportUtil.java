package com.bajarmart.util;

import com.bajarmart.dao.ReportDAO.ReportSummary;
import com.bajarmart.dao.ReportDAO.TopProduct;
import com.bajarmart.model.Sale;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Utility class for exporting Sales Reports to PDF documents using OpenPDF.
 * 
 * @author Bajar Mart Team
 */
public class PdfExportUtil {

    public static void exportSalesToPdf(List<Sale> sales, ReportSummary summary, List<TopProduct> topProducts,
                                       String startDate, String endDate, OutputStream out) throws IOException {

        Document document = new Document(PageSize.A4.rotate(), 20, 20, 20, 20); // Landscape orientation

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Fonts setup
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLACK);
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(79, 70, 229));
            Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);
            Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
            Font boldDataFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.BLACK);

            // Document Header
            Paragraph title = new Paragraph("RAJAT BAJAR SUPERMARKET", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph("Sales Performance & Financial Report", subtitleFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(4);
            document.add(subtitle);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            String dateRange = "Report Period: " + 
                (startDate != null && !startDate.isEmpty() ? startDate : "All Time") + " to " + 
                (endDate != null && !endDate.isEmpty() ? endDate : "Today") + 
                " | Generated on: " + sdf.format(new Date());

            Paragraph meta = new Paragraph(dateRange, metaFont);
            meta.setAlignment(Element.ALIGN_CENTER);
            meta.setSpacingAfter(15);
            document.add(meta);

            // -----------------------------------------------------------------
            // KPI Summary Metrics Table
            // -----------------------------------------------------------------
            Paragraph kpiTitle = new Paragraph("Executive Summary Metrics", sectionFont);
            kpiTitle.setSpacingAfter(6);
            document.add(kpiTitle);

            PdfPTable kpiTable = new PdfPTable(5);
            kpiTable.setWidthPercentage(100);
            kpiTable.setSpacingAfter(15);

            String[] kpiHeaders = {"Total Revenue", "Total Orders", "Avg Order Value", "Total Discount", "Total GST"};
            for (String kh : kpiHeaders) {
                PdfPCell c = new PdfPCell(new Phrase(kh, tableHeaderFont));
                c.setBackgroundColor(new Color(79, 70, 229));
                c.setHorizontalAlignment(Element.ALIGN_CENTER);
                c.setPadding(6);
                kpiTable.addCell(c);
            }

            kpiTable.addCell(createCell(String.format("INR %.2f", summary.getTotalRevenue()), boldDataFont, Element.ALIGN_CENTER));
            kpiTable.addCell(createCell(String.valueOf(summary.getTotalOrders()), boldDataFont, Element.ALIGN_CENTER));
            kpiTable.addCell(createCell(String.format("INR %.2f", summary.getAvgOrderValue()), boldDataFont, Element.ALIGN_CENTER));
            kpiTable.addCell(createCell(String.format("INR %.2f", summary.getTotalDiscount()), boldDataFont, Element.ALIGN_CENTER));
            kpiTable.addCell(createCell(String.format("INR %.2f", summary.getTotalGst()), boldDataFont, Element.ALIGN_CENTER));

            document.add(kpiTable);

            // -----------------------------------------------------------------
            // Top Selling Products Section
            // -----------------------------------------------------------------
            if (topProducts != null && !topProducts.isEmpty()) {
                Paragraph topTitle = new Paragraph("Top Selling Products Overview", sectionFont);
                topTitle.setSpacingAfter(6);
                document.add(topTitle);

                PdfPTable topTable = new PdfPTable(4);
                topTable.setWidthPercentage(100);
                topTable.setWidths(new float[]{35f, 25f, 20f, 20f});
                topTable.setSpacingAfter(15);

                String[] tHeaders = {"Product Name", "Barcode", "Qty Sold", "Total Sales (INR)"};
                for (String th : tHeaders) {
                    PdfPCell c = new PdfPCell(new Phrase(th, tableHeaderFont));
                    c.setBackgroundColor(new Color(100, 116, 139));
                    c.setHorizontalAlignment(Element.ALIGN_CENTER);
                    c.setPadding(5);
                    topTable.addCell(c);
                }

                for (TopProduct tp : topProducts) {
                    topTable.addCell(createCell(tp.getProductName() != null ? tp.getProductName() : "N/A", dataFont, Element.ALIGN_LEFT));
                    topTable.addCell(createCell(tp.getBarcode() != null ? tp.getBarcode() : "-", dataFont, Element.ALIGN_CENTER));
                    topTable.addCell(createCell(String.valueOf(tp.getTotalQuantitySold()), dataFont, Element.ALIGN_RIGHT));
                    topTable.addCell(createCell(String.format("%.2f", tp.getTotalRevenue()), dataFont, Element.ALIGN_RIGHT));
                }
                document.add(topTable);
            }

            // -----------------------------------------------------------------
            // Itemized Sales Transactions Log Table
            // -----------------------------------------------------------------
            Paragraph logTitle = new Paragraph("Sales Transactions Log", sectionFont);
            logTitle.setSpacingAfter(6);
            document.add(logTitle);

            PdfPTable mainTable = new PdfPTable(9);
            mainTable.setWidthPercentage(100);
            mainTable.setWidths(new float[]{13f, 15f, 18f, 10f, 8f, 9f, 9f, 10f, 10f});

            String[] tableHeaders = {
                "Invoice #", "Date & Time", "Customer Name", "Payment", 
                "Qty", "Discount", "GST", "Total Amount", "Cashier"
            };

            for (String th : tableHeaders) {
                PdfPCell cell = new PdfPCell(new Phrase(th, tableHeaderFont));
                cell.setBackgroundColor(new Color(15, 23, 42)); // Dark slate header
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);
                mainTable.addCell(cell);
            }

            if (sales != null && !sales.isEmpty()) {
                boolean alternate = false;
                for (Sale s : sales) {
                    Color bgColor = alternate ? new Color(248, 250, 252) : Color.WHITE;
                    alternate = !alternate;

                    int totalQty = (s.getItems() != null) ? s.getItems().stream().mapToInt(item -> item.getQuantity()).sum() : 0;

                    mainTable.addCell(createStyledCell(s.getInvoiceNumber(), boldDataFont, Element.ALIGN_LEFT, bgColor));
                    mainTable.addCell(createStyledCell(s.getSaleDate() != null ? sdf.format(s.getSaleDate()) : "-", dataFont, Element.ALIGN_CENTER, bgColor));
                    mainTable.addCell(createStyledCell(s.getCustomerName() != null ? s.getCustomerName() : "Walk-in", dataFont, Element.ALIGN_LEFT, bgColor));
                    mainTable.addCell(createStyledCell(s.getPaymentMode(), dataFont, Element.ALIGN_CENTER, bgColor));
                    mainTable.addCell(createStyledCell(String.valueOf(totalQty), dataFont, Element.ALIGN_RIGHT, bgColor));
                    mainTable.addCell(createStyledCell(String.format("%.2f", s.getDiscount()), dataFont, Element.ALIGN_RIGHT, bgColor));
                    mainTable.addCell(createStyledCell(String.format("%.2f", s.getGst()), dataFont, Element.ALIGN_RIGHT, bgColor));
                    mainTable.addCell(createStyledCell(String.format("%.2f", s.getTotalAmount()), boldDataFont, Element.ALIGN_RIGHT, bgColor));
                    mainTable.addCell(createStyledCell(s.getCashierName() != null ? s.getCashierName() : "Admin", dataFont, Element.ALIGN_LEFT, bgColor));
                }
            } else {
                PdfPCell emptyCell = new PdfPCell(new Phrase("No sales transactions found for the selected period.", dataFont));
                emptyCell.setColspan(9);
                emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                emptyCell.setPadding(10);
                mainTable.addCell(emptyCell);
            }

            document.add(mainTable);

        } catch (DocumentException e) {
            throw new IOException("Error generating PDF report: " + e.getMessage(), e);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
    }

    private static PdfPCell createCell(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(alignment);
        cell.setPadding(4);
        return cell;
    }

    private static PdfPCell createStyledCell(String text, Font font, int alignment, Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(alignment);
        cell.setBackgroundColor(bgColor);
        cell.setPadding(4);
        return cell;
    }
}
