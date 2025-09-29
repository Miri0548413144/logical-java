package com.example.invoice.model;

import com.example.invoice.model.Invoice;
import com.example.invoice.model.InvoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class InvoiceServiceTest {

    private InvoiceService invoiceService;

    @BeforeEach
    public void setUp() {
        invoiceService = new InvoiceService();
    }

    // טסט 1: בדיקה של חוב פתוח
    @Test
    public void testOpenDebt() {
        Invoice invoice = new Invoice(1, 1001, new java.util.Date(), new java.util.Date(),
                new BigDecimal("1200.00"), new BigDecimal("200.00"), false);
        BigDecimal debt = invoiceService.openDebt(invoice);
        assertEquals(new BigDecimal("1000.00"), debt, "חוב פתוח לא חושב כראוי");
    }

    // טסט 2: בדיקה של סכום החוב הפתוח לכל החשבוניות
    @Test
    public void testTotalOpenDebt() {
        Invoice invoice1 = new Invoice(1, 1001, new java.util.Date(), new java.util.Date(),
                new BigDecimal("1200.00"), new BigDecimal("200.00"), false);
        Invoice invoice2 = new Invoice(2, 1002, new java.util.Date(), new java.util.Date(),
                new BigDecimal("800.00"), new BigDecimal("800.00"), true);

        List<Invoice> invoices = List.of(invoice1, invoice2);

        BigDecimal totalDebt = invoiceService.totalOpenDebt(invoices);
        assertEquals(new BigDecimal("1000.00"), totalDebt, "סכום חוב לא חושב כראוי");
    }

    // טסט 3: בדיקה של רשימת חשבוניות עם חוב
    @Test
    public void testInvoicesWithDebt() {
        Invoice invoice1 = new Invoice(1, 1001, new java.util.Date(), new java.util.Date(),
                new BigDecimal("1200.00"), new BigDecimal("200.00"), false);
        Invoice invoice2 = new Invoice(2, 1002, new java.util.Date(), new java.util.Date(),
                new BigDecimal("800.00"), new BigDecimal("800.00"), true);
        List<Invoice> invoices = List.of(invoice1, invoice2);

        List<Invoice> invoicesWithDebt = invoiceService.invoicesWithDebt(invoices);

        assertEquals(1, invoicesWithDebt.size(), "החזרת יותר מדי חשבוניות עם חוב");
        assertTrue(invoicesWithDebt.contains(invoice1), "חשבונית עם חוב לא נמצאה");
    }

    // טסט 4: בדיקה של אחוז החוב מכלל הסכום
    @Test
    public void testDebtPercent() {
        Invoice invoice1 = new Invoice(1, 1001, new java.util.Date(), new java.util.Date(),
                new BigDecimal("1200.00"), new BigDecimal("200.00"), false);
        Invoice invoice2 = new Invoice(2, 1002, new java.util.Date(), new java.util.Date(),
                new BigDecimal("800.00"), new BigDecimal("800.00"), true);

        List<Invoice> invoices = List.of(invoice1, invoice2);
        BigDecimal percent = invoiceService.debtPercent(invoices);

        assertEquals(new BigDecimal("50.00"), percent, "אחוז חוב לא נכון");
    }

    // טסט 5: בדיקה של חשבוניות באיחור שלא שולמו במלואן
    @Test
    public void testOverdueAndUnpaid() {
        // חשבונית 1 עם dueDate באיחור (5 ימים לפני היום)
        Invoice invoice1 = new Invoice(1, 1001, new java.util.Date(), addDays(new java.util.Date(), -5),
                new BigDecimal("1200.00"), new BigDecimal("200.00"), false);
        Invoice invoice2 = new Invoice(2, 1002, new java.util.Date(), new java.util.Date(),
                new BigDecimal("800.00"), new BigDecimal("800.00"), true);

        List<Invoice> invoices = List.of(invoice1, invoice2);

        Date today = new java.util.Date();
        List<Invoice> overdueInvoices = invoiceService.overdueAndUnpaid(invoices, today);

        assertEquals(1, overdueInvoices.size(), "לא נמצאה חשבונית באיחור");
        assertTrue(overdueInvoices.contains(invoice1), "חשבונית לא נמצאה למרות שהיא באיחור");
    }

    // טסט 6: בדיקה של מילוי ימי האיחור לכל החשבוניות
    @Test
    public void testPopulateDaysLate() {
        Invoice invoice1 = new Invoice(1, 1001, new java.util.Date(), new java.util.Date(),
                new BigDecimal("1200.00"), new BigDecimal("200.00"), false);
        Invoice invoice2 = new Invoice(2, 1002, new java.util.Date(), new java.util.Date(),
                new BigDecimal("800.00"), new BigDecimal("800.00"), true);

        List<Invoice> invoices = List.of(invoice1, invoice2);
        Date today = new java.util.Date();

        invoiceService.populateDaysLate(invoices, today);

        assertTrue(invoices.get(0).getDaysLate() >= 0, "החישוב לא נכון של ימי איחור");
        assertEquals(0, invoices.get(1).getDaysLate(), "חשבונית ששולמה לא אוחזת ימי איחור");
    }

    // טסט 7: בדיקה של חוב לפי לקוח
    @Test
    public void testDebtByCustomer() {
        Invoice invoice1 = new Invoice(1, 1001, new java.util.Date(), new java.util.Date(),
                new BigDecimal("1200.00"), new BigDecimal("200.00"), false);
        Invoice invoice2 = new Invoice(2, 1002, new java.util.Date(), new java.util.Date(),
                new BigDecimal("800.00"), new BigDecimal("800.00"), true);

        List<Invoice> invoices = List.of(invoice1, invoice2);

        Map<Integer, BigDecimal> debtByCustomer = invoiceService.debtByCustomer(invoices);

        assertEquals(new BigDecimal("1000.00"), debtByCustomer.get(1001), "חוב לא נכון ללקוח 1001");
        assertEquals(new BigDecimal("0.00"), debtByCustomer.get(1002), "חוב לא נכון ללקוח 1002");
    }

    // טסט 8: בדיקה של מיון חוב לפי לקוח
    @Test
    public void testSortByDebtDesc() {
        Invoice invoice1 = new Invoice(1, 1001, new java.util.Date(), new java.util.Date(),
                new BigDecimal("1200.00"), new BigDecimal("200.00"), false);
        Invoice invoice2 = new Invoice(2, 1002, new java.util.Date(), new java.util.Date(),
                new BigDecimal("800.00"), new BigDecimal("800.00"), true);

        List<Invoice> invoices = List.of(invoice1, invoice2);
        Map<Integer, BigDecimal> debtByCustomer = invoiceService.debtByCustomer(invoices);

        Map<Integer, BigDecimal> sortedDebt = invoiceService.sortByDebtDesc(debtByCustomer);

        assertEquals(new BigDecimal("1000.00"), sortedDebt.get(1001), "חוב לא ממוין כראוי");
        assertEquals(new BigDecimal("0.00"), sortedDebt.get(1002), "חוב לא ממוין כראוי");
    }
    private static Date addDays(Date today, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(today);
        calendar.add(Calendar.DAY_OF_MONTH, days); // הוספת ימים (שליליים אם רוצים לגרוע ימים)
        return calendar.getTime();
    }

}
