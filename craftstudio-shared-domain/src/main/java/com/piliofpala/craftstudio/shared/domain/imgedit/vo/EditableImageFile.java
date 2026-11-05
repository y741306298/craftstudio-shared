package com.piliofpala.craftstudio.shared.domain.imgedit.vo;

import com.piliofpala.craftstudio.shared.domain.file.vo.ImageFile;
import com.piliofpala.craftstudio.shared.domain.file.vo.ImageProperties;

public class EditableImageFile extends ImageFile {
    private EditDraft editDraft;

    public EditableImageFile() {
    }

    public EditableImageFile(EditDraft editDraft) {
        this.editDraft = editDraft;
    }

    public EditableImageFile(ImageProperties imageProperties, EditDraft editDraft) {
        super(imageProperties);
        this.editDraft = editDraft;
    }

    public EditDraft getEditDraft() {
        return editDraft;
    }

    public void setEditDraft(EditDraft editDraft) {
        this.editDraft = editDraft;
    }

    public static EditableImageFile cloneFromImageFile(ImageFile imageFile) {
        EditableImageFile editableImageFile = new EditableImageFile();
        editableImageFile.setName(imageFile.getName());
        editableImageFile.setMimeType(imageFile.getMimeType());
        editableImageFile.setSizeInBytes(imageFile.getSizeInBytes());
        editableImageFile.setFilePreview(imageFile.getFilePreview());
        editableImageFile.setRawFile(imageFile.getRawFile());
        editableImageFile.setImageProperties(imageFile.getImageProperties());
        return editableImageFile;
    }
}
