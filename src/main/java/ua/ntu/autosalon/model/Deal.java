package ua.ntu.autosalon.model;

import java.math.BigDecimal;
import java.util.Date;

public class Deal {
    private Long id;
    private CarRequest request;
    private BigDecimal finalPrice;
    private PaymentMethod paymentMethod;
    private Date dealDate;
    private String note;
    private Date createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CarRequest getRequest() { return request; }
    public void setRequest(CarRequest request) { this.request = request; }
    public BigDecimal getFinalPrice() { return finalPrice; }
    public void setFinalPrice(BigDecimal finalPrice) { this.finalPrice = finalPrice; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public Date getDealDate() { return dealDate; }
    public void setDealDate(Date dealDate) { this.dealDate = dealDate; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
