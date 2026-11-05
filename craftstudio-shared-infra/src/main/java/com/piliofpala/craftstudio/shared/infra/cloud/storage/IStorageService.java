package com.piliofpala.craftstudio.shared.infra.cloud.storage;

import com.piliofpala.craftstudio.shared.infra.cloud.storage.dto.ObjectUploadResult;

import java.util.Set;

public interface IStorageService {
    ObjectUploadResult handleCallback(String uri, String queryString, String callbackAuthorization, String callbackPubKeyUrl, String callbackBody);
    void deleteObject(String objectName);
    Set<String> batchDeleteObjects(Set<String> objectNames);
    String obtainObjectNameByUrl(String objectUrl);
    String buildObjectUrl(String objectName);
    void copy(String sourceBucket, String sourceObject, String destinationBucket, String destinationObject);

}
