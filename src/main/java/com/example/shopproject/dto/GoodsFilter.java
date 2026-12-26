package com.example.shopproject.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
public class GoodsFilter {
    @Setter
    private String category;

    @Setter
    private String sortBy = "id";

    @Setter
    private String query = "";

    private int size = 5;
    private int page = 0;

    public void setSize(int size) {
        this.size = Math.max(1, Math.min(size, 100));
    }

    public void setPage(int page) {
        this.page = Math.max(0, page);
    }
}