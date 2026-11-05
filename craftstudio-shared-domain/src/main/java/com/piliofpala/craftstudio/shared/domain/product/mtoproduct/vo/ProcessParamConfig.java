package com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo;


import com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params.ProcessParam;

public class ProcessParamConfig {
    private ProcessParam param;
    private boolean customizable;

    public ProcessParam getParam() {
        return param;
    }

    public void setParam(ProcessParam param) {
        this.param = param;
    }

    public boolean isCustomizable() {
        return customizable;
    }

    public void setCustomizable(boolean customizable) {
        this.customizable = customizable;
    }
}
