package com.example.invoice.model;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.List;
import java.util.Date;
import java.util.Map;

public class main {
    public static void main(String[] args) {
        InvoiceService svc = new InvoiceService();
        List<Invoice> invoices = List.of(
                new Invoice(
                        1,
                        1001,
                        today(),
                        addDays(today(), 7),
                        new BigDecimal("1200.00"),
                        new BigDecimal("200.00"),
                        false
                ),
                // חשבונית 2: 800 ש"ח, שולם 800 => חוב 0
                new Invoice(
                        2,
                        1002,
                        today(),
                        addDays(today(), 14),
                        new BigDecimal("800.00"),
                        new BigDecimal("800.00"),
                        true
                ),
                // חשבונית 3: 500 ש"ח, paidAmount=null => נספר כ-0 => חוב 500
                new Invoice(
                        3,
                        null,
                        today(),
                        addDays(today(), -5),
                        new BigDecimal("500.00"),
                        null,
                        false
                )
        );
        //1
        //*
        BigDecimal totalDebt = svc.totalOpenDebt(invoices);
        System.out.println("סכום החוב הפתוח לכל החשבוניות: " + totalDebt);
        //**
        List<Invoice> withDebt = svc.invoicesWithDebt(invoices);
        System.out.println("חשבוניות עם חוב: " +
                withDebt.stream().map(Invoice::getInvoiceId).toList());
        //***
        BigDecimal percent = svc.debtPercent(invoices);
        System.out.println("אחוז החוב מתוך הסכום הכולל: " + percent + "%");
        //3
        //*
        Date today = new Date();
        List<Invoice> late = svc.overdueAndUnpaid(invoices, today);
        System.out.println("רשימת חשבוניות באיחור ושלא שולמו במלואן " +
                late.stream().map(Invoice::getInvoiceId).toList());
        //**
        svc.populateDaysLate(invoices, today);
        for (Invoice i : invoices) {
            System.out.println("invoice " + i.getInvoiceId() + " -> daysLate=" + i.getDaysLate());
        }
        //4
        //*
        Map<Integer, BigDecimal> byCustomer = svc.debtByCustomer(invoices);
        System.out.println("--- חוב לפי לקוח (לפני מיון) ---");
        for (Map.Entry<Integer, BigDecimal> e : byCustomer.entrySet()) {
            System.out.println("customer=" + e.getKey() + " -> " + e.getValue());
        }
        //**
        Map<Integer, BigDecimal> sorted = svc.sortByDebtDesc(byCustomer);
        System.out.println("--- חוב לפי לקוח (ממויין מהגבוה לנמוך) ---");
        for (Map.Entry<Integer, BigDecimal> e : sorted.entrySet()) {
            System.out.println("customer=" + e.getKey() + " -> " + e.getValue());
        }
    }
    private static Date addDays(Date today, int i) {
        Calendar c=Calendar.getInstance();
        c.setTime(today);
        c.add(Calendar.DAY_OF_MONTH,i);
       return c.getTime();
    }

    private static Date today() {
        return new Date();
    }
}
