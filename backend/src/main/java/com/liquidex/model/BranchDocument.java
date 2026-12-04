package com.liquidex.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "branches")
public class BranchDocument {

    @Id
    private String id;
    private String bankId;
    private String name;
    private Double cash;
    private Double minimum;

    public BranchDocument() {}

    public BranchDocument(String id, String name, Double cash, Double minimum) {
        this.id = id;
        this.name = name;
        this.cash = cash;
        this.minimum = minimum;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBankId() { return bankId; }
    public void setBankId(String bankId) { this.bankId = bankId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getCash() { return cash; }
    public void setCash(Double cash) { this.cash = cash; }

    public Double getMinimum() { return minimum; }
    public void setMinimum(Double minimum) { this.minimum = minimum; }
}
