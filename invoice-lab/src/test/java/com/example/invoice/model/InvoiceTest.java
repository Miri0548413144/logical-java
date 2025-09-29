package com.example.invoice.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;  // ייבוא של assertTrue, assertFalse, assertEquals

import java.math.BigDecimal;
import java.util.Date;

public class InvoiceTest {

    @Test
    public void testEqualsAndHashCode() {
        // יצירת 3 חשבוניות
        Invoice invoice1 = new Invoice(1, 1001, new Date(), new Date(),
                new BigDecimal("1000.00"), new BigDecimal("500.00"), false);
        Invoice invoice2 = new Invoice(1, 1001, new Date(), new Date(),
                new BigDecimal("1000.00"), new BigDecimal("500.00"), false);
        Invoice invoice3 = new Invoice(2, 1001, new Date(), new Date(),
                new BigDecimal("1000.00"), new BigDecimal("500.00"), false);

        // בדיקות
        assertTrue(invoice1.equals(invoice2), "חשבוניות עם אותו invoiceId צריכות להיות שוות");
        assertFalse(invoice1.equals(invoice3), "חשבוניות עם invoiceId שונה לא צריכות להיות שוות");
        assertEquals(invoice1.hashCode(), invoice2.hashCode(), "hashCode לא תואם ל-equals");
    }
}
