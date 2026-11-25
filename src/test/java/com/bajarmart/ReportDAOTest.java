package com.bajarmart;

import com.bajarmart.dao.ReportDAO;
import com.bajarmart.dao.ReportDAO.DailyTrend;
import com.bajarmart.dao.ReportDAO.PaymentBreakdown;
import com.bajarmart.dao.ReportDAO.ReportSummary;
import com.bajarmart.dao.ReportDAO.TopProduct;
import com.bajarmart.model.Sale;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test case to verify ReportDAO reporting aggregations and data retrieval.
 * 
 * @author Rajat Bajar Team
 */
public class ReportDAOTest {

    private static ReportDAO reportDAO;

    @BeforeAll
    public static void setUp() {
        reportDAO = new ReportDAO();
    }

    @Test
    public void testReportSummaryAndDataQueries() {
        ReportSummary summary = reportDAO.getReportSummary(null, null, "ALL", null);
        assertNotNull(summary, "Report summary should not be null");
        assertTrue(summary.getTotalOrders() >= 0, "Total orders should be non-negative");

        List<Sale> sales = reportDAO.getFilteredSales(null, null, "ALL", null);
        assertNotNull(sales, "Filtered sales list should not be null");

        List<TopProduct> topProducts = reportDAO.getTopSellingProducts(null, null, 5);
        assertNotNull(topProducts, "Top selling products list should not be null");

        List<DailyTrend> dailyTrends = reportDAO.getDailySalesTrend(null, null);
        assertNotNull(dailyTrends, "Daily sales trends list should not be null");

        List<PaymentBreakdown> paymentBreakdowns = reportDAO.getPaymentModeBreakdown(null, null);
        assertNotNull(paymentBreakdowns, "Payment breakdown list should not be null");
    }
}
