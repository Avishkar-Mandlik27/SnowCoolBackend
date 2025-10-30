package com.snowCool.dto;

public class ChallanItemDTO {
    private String name;
    private int qty;
    private String srNo;
    // New fields for batch-mode inventory
    private Integer goodsItemId; // optional FK to goods_items
    private String batchRef;     // batch identifier (can use srNo if not provided)

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public String getSrNo() { return srNo; }
    public void setSrNo(String srNo) { this.srNo = srNo; }

    public Integer getGoodsItemId() { return goodsItemId; }
    public void setGoodsItemId(Integer goodsItemId) { this.goodsItemId = goodsItemId; }

    public String getBatchRef() { return batchRef; }
    public void setBatchRef(String batchRef) { this.batchRef = batchRef; }
}
