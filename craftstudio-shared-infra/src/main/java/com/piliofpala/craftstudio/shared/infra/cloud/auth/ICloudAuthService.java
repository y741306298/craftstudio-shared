package com.piliofpala.craftstudio.shared.infra.cloud.auth;


import com.piliofpala.craftstudio.shared.infra.cloud.storage.dto.ObjectStorageTempAuthConfig;
import com.piliofpala.craftstudio.shared.infra.cloud.storage.dto.StsToken;

public interface ICloudAuthService {
    <ID> StsToken getStsToken(ID uid);
    <ID> ObjectStorageTempAuthConfig getObjectStorageTempAuthConfig(ID uid);
}
