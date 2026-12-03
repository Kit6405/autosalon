package ua.ntu.autosalon.model;

import java.math.BigDecimal;

/** One line of an aggregated sales report (grouped by brand or by manager). */
public class SalesRow {
    private final String label;
    private final long count;
    private final BigDecimal total;

    public SalesRow(String label, long count, BigDecimal total) {
        this.label = label;
        this.count = count;
        this.total = total;
    }

    public String getLabel() { return label; }
    public long getCount() { return count; }
    public BigDecimal getTotal() { return total; }
}
