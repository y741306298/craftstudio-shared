package com.piliofpala.craftstudio.shared.application.dto;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

public class ItemsPreview<T> {
    private Collection<T> previewItems = new ArrayList<>();
    private long itemsTotal;

    public ItemsPreview() {
    }

    public ItemsPreview(Collection<T> previewItems, long itemsTotal) {
        this.previewItems = previewItems;
        this.itemsTotal = itemsTotal;
    }

    public Collection<T> getPreviewItems() {
        return previewItems;
    }

    public void setPreviewItems(Collection<T> previewItems) {
        this.previewItems = previewItems;
    }

    public long getItemsTotal() {
        return itemsTotal;
    }

    public void setItemsTotal(long itemsTotal) {
        this.itemsTotal = itemsTotal;
    }
}
