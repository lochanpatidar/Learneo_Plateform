
package com.learneo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PriceNegotiationResponse {

    private Long id;
    private Long requestId;
    private Long offeredById;
    private String offeredByName;
    private BigDecimal offeredPrice;
    private String message;
    private String status;
    private LocalDateTime createdAt;

    public PriceNegotiationResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public Long getOfferedById() {
        return offeredById;
    }

    public void setOfferedById(Long offeredById) {
        this.offeredById = offeredById;
    }

    public String getOfferedByName() {
        return offeredByName;
    }

    public void setOfferedByName(String offeredByName) {
        this.offeredByName = offeredByName;
    }

    public BigDecimal getOfferedPrice() {
        return offeredPrice;
    }

    public void setOfferedPrice(BigDecimal offeredPrice) {
        this.offeredPrice = offeredPrice;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
