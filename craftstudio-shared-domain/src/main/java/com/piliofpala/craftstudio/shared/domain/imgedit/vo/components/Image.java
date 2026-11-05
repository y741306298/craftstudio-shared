package com.piliofpala.craftstudio.shared.domain.imgedit.vo.components;

import com.piliofpala.craftstudio.shared.domain.file.vo.ImageFile;
import com.piliofpala.craftstudio.shared.domain.imgedit.vo.Component;

public class Image extends Component {
    private String remark;
    private ImageFile file;

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public ImageFile getFile() {
        return file;
    }

    public void setFile(ImageFile file) {
        this.file = file;
    }
}
