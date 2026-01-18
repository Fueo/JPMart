package com.example.mob2041_assignment.model;

import java.io.Serializable;
import java.util.ArrayList;

public class ReceiptItem implements Serializable {


    private Receipt receipt;
    private ArrayList<ReceiptDetail> detailList;
    private boolean isExpanded;

    public ReceiptItem(Receipt receipt, ArrayList<ReceiptDetail> detailList) {
        this.receipt = receipt;
        this.detailList = detailList;
        this.isExpanded = false;
    }

    public Receipt getReceipt() {
        return receipt;
    }

    public ArrayList<ReceiptDetail> getDetailList() {
        return detailList;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }

    public void setReceipt(Receipt receipt) {
        this.receipt = receipt;
    }

    public void setDetailList(ArrayList<ReceiptDetail> detailList) {
        this.detailList = detailList;
    }
}
