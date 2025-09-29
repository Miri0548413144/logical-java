package com.example.invoice.model;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

public class Invoice {
    private int invoiceId;
    private Integer customerId;
    private Date invoiceDate;
    private Date dueDate;
    private BigDecimal amount;
    private BigDecimal paidAmount;
    private boolean paid;
    private long daysLate;
    public Invoice(int invoiceId, Integer customerId, Date invoiceDate, Date dueDate,
                   BigDecimal amount, BigDecimal paidAmount, boolean paid) {
        this.invoiceId = invoiceId;
        this.customerId = customerId;
        this.invoiceDate = invoiceDate;
        this.dueDate = dueDate;
        this.amount = amount;
        this.paidAmount = paidAmount;
        this.paid = paid;
    }

    public int getInvoiceId() { return invoiceId; }
    public Integer getCustomerId() { return customerId; }
    public Date getInvoiceDate() { return invoiceDate; }
    public Date getDueDate() { return dueDate; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
    public long getDaysLate() { return daysLate; }
    public void setDaysLate(long daysLate) { this.daysLate = daysLate; }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Invoice)) return false;
        Invoice invoice = (Invoice) o;
        return invoiceId == invoice.invoiceId;
    }

    @Override
    public int hashCode() { return Objects.hash(invoiceId); }
}
