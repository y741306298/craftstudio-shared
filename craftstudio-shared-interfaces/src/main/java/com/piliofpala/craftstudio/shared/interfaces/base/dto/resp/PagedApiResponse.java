package com.piliofpala.craftstudio.shared.interfaces.base.dto.resp;

import com.piliofpala.craftstudio.shared.domain.base.repository.PagedResult;

import java.util.Collection;
import java.util.List;

public class PagedApiResponse<T> extends ApiResponse<PagedApiResponse.PageData<T>> {
    public record PageData<T>(Collection<T> items, long current, long size, long total) {
        @Override
        public Collection<T> items() {
            return items==null ? List.of() : items;
        }
    }

    // 快速创建成功分页响应的方法
    public static <T> PagedApiResponse<T> success(Collection<T> items, long current, long size, long total) {
        PagedApiResponse<T> response = new PagedApiResponse<>();
        response.setData(new PageData<>(items, current, size, total));
        return response;
    }

    // 按照PagedResult快速创建成功分页响应的方法
    public static <T> PagedApiResponse<T> success(PagedResult<T> pagedResult) {
        PagedApiResponse<T> response = new PagedApiResponse<>();
        response.setData(new PageData<>(pagedResult.items(), pagedResult.current(), pagedResult.size(), pagedResult.total()));
        return response;
    }
}
