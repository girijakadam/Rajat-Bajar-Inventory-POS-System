package com.bajarmart.controller;

import com.bajarmart.dao.CustomerDAO;
import com.bajarmart.dao.ReportDAO;
import com.bajarmart.dao.ReportDAO.DailyTrend;
import com.bajarmart.dao.ReportDAO.PaymentBreakdown;
import com.bajarmart.dao.ReportDAO.ReportSummary;
import com.bajarmart.dao.ReportDAO.TopProduct;
import com.bajarmart.model.Customer;
import com.bajarmart.model.Sale;
import com.bajarmart.model.SaleItem;
import com.bajarmart.util.ExcelExportUtil;
import com.bajarmart.util.PdfExportUtil;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Controller handling request routing for Sales Analytics Reports and file exports (PDF & Excel).
 * 
 * 
 * @author Bajar Mart Team
 */
@WebServlet(name = "ReportServlet", urlPatterns = {"/reports", "/reports/export"})
public class ReportServlet extends HttpServlet {  

    private static final long serialVersionUID = 1L;
    private final ReportDAO reportDAO = new ReportDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        jakarta.servlet.http.HttpSession session = request.getSession(false);
        com.bajarmart.model.Admin currentAdmin = (session != null) ? (com.bajarmart.model.Admin) session.getAttribute("admin") : null;
        if (currentAdmin == null || !currentAdmin.isSuperAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Super Administrator privileges required.");
            return;
        }

        String path = request.getServletPath();
        boolean isExportRequest = "/reports/export".equals(path) || "export".equalsIgnoreCase(request.getParameter("action"));

                
        // Extract filter parameters
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");
        String paymentMode = request.getParameter("paymentMode");
        String customerIdStr = request.getParameter("customerId");

        Integer customerId = null;
        if (customerIdStr != null && !customerIdStr.trim().isEmpty()) {
            try {
                int cid = Integer.parseInt(customerIdStr.trim());
                if (cid > 0) customerId = cid;
            } catch (NumberFormatException ignored) {}
        }
            

        // Set default date range (Current Month) if both dates are empty
        if ((startDate == null || startDate.trim().isEmpty()) && (endDate == null || endDate.trim().isEmpty())) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Calendar cal = Calendar.getInstance();
            endDate = sdf.format(cal.getTime());
            

            startDate = sdf.format(cal.getTime());
        }

        // Retrieve data models
        List<Sale> sales = reportDAO.getFilteredSales(startDate, endDate, paymentMode, customerId);
        ReportSummary summary = reportDAO.getReportSummary(startDate, endDate, paymentMode, customerId);
        List<TopProduct> topProducts = reportDAO.getTopSellingProducts(startDate, endDate, 5);
        List<DailyTrend> dailyTrends = reportDAO.getDailySalesTrend(startDate, endDate);
        List<PaymentBreakdown> paymentBreakdown = reportDAO.getPaymentModeBreakdown(startDate, endDate);

        // Handle File Export Requests (PDF / Excel)
        if (isExportRequest) {
            String format = request.getParameter("format");
            if ("excel".equalsIgnoreCase(format) || "xlsx".equalsIgnoreCase(format)) {
                response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                response.setHeader("Content-Disposition",
                        "attachment; filename=\"RajatBajar_SalesReport_" + System.currentTimeMillis() + ".xlsx\"");
                try (OutputStream out = response.getOutputStream()) {
                    ExcelExportUtil.exportSalesToExcel(sales, summary, topProducts, startDate, endDate, out);
                }
            } else { // Default PDF
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition",
                        "attachment; filename=\"RajatBajar_SalesReport_" + System.currentTimeMillis() + ".pdf\"");
                try (OutputStream out = response.getOutputStream()) {
                    PdfExportUtil.exportSalesToPdf(sales, summary, topProducts, startDate, endDate, out);
                }
            }
            return;
        }

        // Fetch customer list for filter selection dropdown
        List<Customer> customers = customerDAO.getAll();

        // Pass objects and JSON strings for Chart.js rendering to request
        request.setAttribute("sales", sales);
        request.setAttribute("summary", summary);
        request.setAttribute("topProducts", topProducts);
        request.setAttribute("customers", customers);

        // Map sale items by sale ID for modal breakdown lookup
        java.util.Map<Integer, List<SaleItem>> saleItemsMap = new java.util.HashMap<>();
        for (Sale s : sales) {
            saleItemsMap.put(s.getId(), s.getItems());
        }
        request.setAttribute("salesItemsJson", gson.toJson(saleItemsMap));

        request.setAttribute("dailyTrendsJson", gson.toJson(dailyTrends));
        request.setAttribute("paymentBreakdownJson", gson.toJson(paymentBreakdown));
        request.setAttribute("topProductsJson", gson.toJson(topProducts));

        request.setAttribute("startDate", startDate);
        request.setAttribute("endDate", endDate);
        request.setAttribute("selectedPaymentMode", (paymentMode != null) ? paymentMode.trim() : "ALL");
        request.setAttribute("selectedCustomerId", customerId);

        request.setAttribute("activePage", "reports");

        request.getRequestDispatcher("/WEB-INF/views/reports.jsp").forward(request, response);
    }
}
