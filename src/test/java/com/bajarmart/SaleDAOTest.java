package com.bajarmart;

import com.bajarmart.dao.CustomerDAO;
import com.bajarmart.dao.ProductDAO;
import com.bajarmart.dao.SaleDAO;
import com.bajarmart.model.Customer;
import com.bajarmart.model.Product;
import com.bajarmart.model.Sale;
import com.bajarmart.model.SaleItem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test case to verify SaleDAO checkout transactions, auto stock deduction, and sales history.
 * Runs against the development database.
 */
public class SaleDAOTest {

    private static SaleDAO saleDAO;
    private static ProductDAO productDAO;
    private static CustomerDAO customerDAO;

    @BeforeAll
    public static void setUp() {
        saleDAO = new SaleDAO();
        productDAO = new ProductDAO();
        customerDAO = new CustomerDAO();
    }

    @Test
    public void testPOSCheckoutAndStockDeduction() {
        // 1. Create temporary test customer
        Customer cust = new Customer(0, "Test POS Customer", "9991112233", "poscust@test.com");
        int custId = customerDAO.insert(cust);
        assertTrue(custId > 0, "Test customer insertion should succeed");

        // 2. Create temporary test product with stock = 20
        String testBarcode = "POS9990001";
        Product prod = new Product(0, testBarcode, "Test POS Juice 1L", null, "JuiceBrand", 50.0, 80.0, 20, null, null, "Fresh juice");
        boolean prodInsert = productDAO.insert(prod);
        assertTrue(prodInsert, "Test product insertion should succeed");

        List<Product> allProds = productDAO.getAll();
        Product insertedProd = allProds.stream().filter(p -> testBarcode.equals(p.getBarcode())).findFirst().orElse(null);
        assertNotNull(insertedProd);
        int prodId = insertedProd.getId();
        assertEquals(20, insertedProd.getQuantity(), "Initial stock should be 20");

        // 3. Prepare Sale and SaleItem (Quantity = 4)
        int buyQty = 4;
        Sale sale = new Sale();
        sale.setCustomerId(custId);
        sale.setDiscount(10.0);
        sale.setGst(5.0); // 5% GST
        sale.setPaymentMode("Cash");

        double lineTotal = buyQty * insertedProd.getSellingPrice();
        double afterDiscount = lineTotal - sale.getDiscount();
        double totalAmt = afterDiscount + (afterDiscount * 0.05);
        sale.setTotalAmount(totalAmt);

        List<SaleItem> items = new ArrayList<>();
        SaleItem item = new SaleItem();
        item.setProductId(prodId);
        item.setQuantity(buyQty);
        item.setSellingPrice(insertedProd.getSellingPrice());
        items.add(item);

        // 4. Process Checkout Transaction
        boolean checkoutResult = saleDAO.processCheckout(sale, items);
        assertTrue(checkoutResult, "Checkout transaction should succeed");
        assertTrue(sale.getId() > 0, "Sale should get a generated ID");
        assertNotNull(sale.getInvoiceNumber(), "Invoice number should be generated");

        // 5. Verify Product Stock Auto-Deductions (20 - 4 = 16)
        Product stockAfterSale = productDAO.getById(prodId);
        assertNotNull(stockAfterSale);
        assertEquals(16, stockAfterSale.getQuantity(), "Product stock should be automatically reduced to 16");

        // 6. Verify Sale Retrieval by ID
        Sale fetchedSale = saleDAO.getSaleById(sale.getId());
        assertNotNull(fetchedSale, "Should retrieve sale by ID");
        assertEquals(sale.getInvoiceNumber(), fetchedSale.getInvoiceNumber());
        assertEquals("Test POS Customer", fetchedSale.getCustomerName());
        assertEquals(1, fetchedSale.getItems().size());
        assertEquals("Test POS Juice 1L", fetchedSale.getItems().get(0).getProductName());

        // 7. Cleanup test records
        productDAO.delete(prodId);
        customerDAO.delete(custId);
    }
}
