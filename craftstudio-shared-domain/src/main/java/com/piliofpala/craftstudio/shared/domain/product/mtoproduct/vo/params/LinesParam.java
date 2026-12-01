package com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params;

import com.piliofpala.craftstudio.shared.domain.graphics.vo.Point2D;

import java.util.List;

public class LinesParam extends ProcessParam {
    public static class Line {
        private Point2D start;
        private Point2D end;

        public Point2D getStart() {
            return start;
        }

        public void setStart(Point2D start) {
            this.start = start;
        }

        public Point2D getEnd() {
            return end;
        }

        public void setEnd(Point2D end) {
            this.end = end;
        }
    }

    public LinesParam() {
    }

    public LinesParam(List<Line> lines) {
        this.lines = lines;
    }

    private List<Line> lines;

    public List<Line> getLines() {
        return lines;
    }

    public void setLines(List<Line> lines) {
        this.lines = lines;
    }
}
