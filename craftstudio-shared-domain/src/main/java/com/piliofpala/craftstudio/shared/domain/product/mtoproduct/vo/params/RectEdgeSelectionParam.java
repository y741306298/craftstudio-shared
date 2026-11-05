package com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params;

import java.util.Set;

public class RectEdgeSelectionParam extends ProcessParam{
    public enum RectEdge{
        LEFT,TOP,RIGHT,BOTTOM
    }

    public RectEdgeSelectionParam() {
    }

    public RectEdgeSelectionParam(Set<RectEdge> edges) {
        this.edges = edges;
    }

    private Set<RectEdge> edges;

    public Set<RectEdge> getEdges() {
        return edges;
    }

    public void setEdges(Set<RectEdge> edges) {
        this.edges = edges;
    }
}
