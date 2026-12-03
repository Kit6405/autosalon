package ua.ntu.autosalon.model;

import java.util.Date;

/** Client request (заявка) for a test drive or a purchase. */
public class CarRequest {
    private Long id;
    private User client;
    private Car car;
    private RequestType type;
    private Date preferredAt;
    private String comment;
    private RequestStatus status = RequestStatus.NEW;
    private User manager;
    private String managerComment;
    private Date createdAt;
    private Date updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getClient() { return client; }
    public void setClient(User client) { this.client = client; }
    public Car getCar() { return car; }
    public void setCar(Car car) { this.car = car; }
    public RequestType getType() { return type; }
    public void setType(RequestType type) { this.type = type; }
    public Date getPreferredAt() { return preferredAt; }
    public void setPreferredAt(Date preferredAt) { this.preferredAt = preferredAt; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public User getManager() { return manager; }
    public void setManager(User manager) { this.manager = manager; }
    public String getManagerComment() { return managerComment; }
    public void setManagerComment(String managerComment) { this.managerComment = managerComment; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
