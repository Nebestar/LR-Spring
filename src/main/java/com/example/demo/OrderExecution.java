package com.example.demo;

import jakarta.persistence.*;

@Entity
@Table(name = "order_executions")
public class OrderExecution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description;

    private boolean completed = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private TradeOrder order;

    public OrderExecution() {}

    public OrderExecution(String description, TradeOrder order) {
        this.description = description;
        this.order = order;
    }

    public Long getId() { return id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public TradeOrder getOrder() { return order; }
    public void setOrder(TradeOrder order) { this.order = order; }
}