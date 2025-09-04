package com.rma1.harissaric.calculator.model;

public class HistoryItem {
    private String operation;
    private String result;

    public HistoryItem(String operation, String result) {
        this.operation = operation;
        this.result = result;
    }

    public String getOperation() {
        return operation;
    }

    public String getResult() {
        return result;
    }
}
