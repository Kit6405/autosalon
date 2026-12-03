package ua.ntu.autosalon.model;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/** Sales report for a period: totals, breakdowns and the list of deals. */
public class SalesReport {
    private Date from;
    private Date to;
    private long dealCount;
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private BigDecimal averageAmount = BigDecimal.ZERO;
    private List<SalesRow> byBrand = List.of();
    private List<SalesRow> byManager = List.of();
    private List<Deal> deals = List.of();

    public Date getFrom() { return from; }
    public void setFrom(Date from) { this.from = from; }
    public Date getTo() { return to; }
    public void setTo(Date to) { this.to = to; }
    public long getDealCount() { return dealCount; }
    public void setDealCount(long dealCount) { this.dealCount = dealCount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public BigDecimal getAverageAmount() { return averageAmount; }
    public void setAverageAmount(BigDecimal averageAmount) { this.averageAmount = averageAmount; }
    public List<SalesRow> getByBrand() { return byBrand; }
    public void setByBrand(List<SalesRow> byBrand) { this.byBrand = byBrand; }
    public List<SalesRow> getByManager() { return byManager; }
    public void setByManager(List<SalesRow> byManager) { this.byManager = byManager; }
    public List<Deal> getDeals() { return deals; }
    public void setDeals(List<Deal> deals) { this.deals = deals; }
}
