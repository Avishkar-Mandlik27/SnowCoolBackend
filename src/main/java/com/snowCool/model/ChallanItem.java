package com.snowCool.model;

import com.snowCool.model.Challan;
import jakarta.persistence.*;

@Entity
@Table(name = "challan_item", uniqueConstraints = @UniqueConstraint(columnNames = "srNo"))
public class ChallanItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "challan_id")
    private Challan challan;

    private String name;
    private int qty;
    private String srNo;

    @Column(name = "goods_item_id")
    private Integer goodsItemId;

    @Column(name = "batch_ref", length = 255)
    private String batchRef;

    public ChallanItem() {
    }

    public ChallanItem(int id, Challan challan, String name, int qty, String srNo) {
        this.id = id;
        this.challan = challan;
        this.name = name;
        this.qty = qty;
        this.srNo = srNo;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Challan getChallan() { return challan; }
    public void setChallan(Challan challan) { this.challan = challan; }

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
