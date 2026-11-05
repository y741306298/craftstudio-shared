package com.piliofpala.craftstudio.shared.domain.product.mtoproduct.vo.params;


import com.piliofpala.craftstudio.shared.domain.common.vo.Image;
import com.piliofpala.craftstudio.shared.domain.file.vo.File;

public class FileAssetParam extends ProcessParam {
    private File file;

    public FileAssetParam() {
    }

    public FileAssetParam(File file) {
        this.file = file;
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }
}
