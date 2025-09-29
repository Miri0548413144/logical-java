package com.example.invoice.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class InvoiceService {
    //1
    //*
    public BigDecimal openDebt(Invoice inv){
        BigDecimal amount =inv.getAmount() == null ? BigDecimal.ZERO : inv.getAmount().setScale(2, RoundingMode.HALF_UP);
        BigDecimal paid   = inv.getPaidAmount() == null ? BigDecimal.ZERO : inv.getPaidAmount().setScale(2, RoundingMode.HALF_UP);
        return amount.subtract(paid).setScale(2,RoundingMode.HALF_UP);
    }
    public BigDecimal totalOpenDebt(List<Invoice> invoices) {
        if (invoices == null || invoices.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal sum = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (Invoice i : invoices) {
            sum = sum.add(openDebt(i));
        }
        return sum.setScale(2, RoundingMode.HALF_UP);
    }
    //**
    public List<Invoice> invoicesWithDebt(List<Invoice> invoices) {
        if (invoices == null || invoices.isEmpty()) return List.of();
        List<Invoice> result = new java.util.ArrayList<>();
        for (Invoice i : invoices) {
            if (openDebt(i).compareTo(BigDecimal.ZERO) > 0) {
                result.add(i);
            }
        }
        return result;
    }
    //***
    public BigDecimal debtPercent(List<Invoice> invoices) {
        BigDecimal totalAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (Invoice i : invoices) {
            BigDecimal a = (i.getAmount() == null)
                    ? BigDecimal.ZERO
                    : i.getAmount().setScale(2, RoundingMode.HALF_UP);
            totalAmount = totalAmount.add(a);
        }
        if (totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal totalDebt = totalOpenDebt(invoices);
        BigDecimal ratio = totalDebt.divide(totalAmount, 4, RoundingMode.HALF_UP);
        return ratio.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
    }
    //3
    //*
    public List<Invoice> overdueAndUnpaid(List<Invoice> invoices, Date today) {
        if (invoices == null || invoices.isEmpty()) return List.of();
        List<Invoice> out = new ArrayList<>();
        for (Invoice i : invoices) {
            boolean overdue = (i.getDueDate() != null) && i.getDueDate().before(today);
            boolean notFullyPaid = openDebt(i).compareTo(BigDecimal.ZERO) > 0;
            if (overdue && notFullyPaid) out.add(i);
        }
        return out;
    }
    //**
    private static LocalDate toLocalDate(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
    public long daysLate(Invoice inv, Date today) {
        if (inv.getDueDate() == null) return 0;
        LocalDate due = toLocalDate(inv.getDueDate());
        LocalDate t   = toLocalDate(today);
        long diff = java.time.temporal.ChronoUnit.DAYS.between(due, t);
        return Math.max(diff, 0);
    }
    public void populateDaysLate(java.util.List<Invoice> invoices, Date today) {
        if (invoices == null) return;
        for (Invoice i : invoices) {
            i.setDaysLate(daysLate(i, today));
        }
    }
    //4
    //*
    public Map<Integer, BigDecimal> debtByCustomer(List<Invoice> invoices) {
        Map<Integer, BigDecimal> acc = new HashMap<>();
        if (invoices == null) return acc;

        for (Invoice i : invoices) {
            Integer key = i.getCustomerId();
            BigDecimal debt = openDebt(i);
            acc.merge(key, debt, BigDecimal::add);
        }
        acc.replaceAll((k, v) -> v.setScale(2, RoundingMode.HALF_UP));
        return acc;
    }
    //**
    public Map<Integer, BigDecimal> sortByDebtDesc(Map<Integer, BigDecimal> debtMap) {
        List<Map.Entry<Integer, BigDecimal>> entries = new ArrayList<>(debtMap.entrySet());
        Collections.sort(entries, (e1, e2) -> e2.getValue().compareTo(e1.getValue()));
        Map<Integer, BigDecimal> sorted = new LinkedHashMap<>();
        for (Map.Entry<Integer, BigDecimal> e : entries) {
            sorted.put(e.getKey(), e.getValue());
        }
        return sorted;
    }

}

