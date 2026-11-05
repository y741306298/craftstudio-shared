package com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params;

import com.piliofpala.craftstudio.shared.domain.graphics.vo.Point2D;

import java.util.List;

public class HoleParam extends ProcessParam {
    private List<Point2D> points;

    public HoleParam() {
    }

    public HoleParam(List<Point2D> points) {
        this.points = points;
    }

    public List<Point2D> getPoints() {
        return points;
    }

    public void setPoints(List<Point2D> points) {
        this.points = points;
    }
}
