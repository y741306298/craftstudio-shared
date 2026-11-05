package com.piliofpala.craftstudio.shared.interfaces.base.annotation;

/**
 * 多权限码之间的逻辑关系。
 *     OR：持有任一声明权限即放行,
 *     AND：必须持有全部声明权限才放行
 */
public enum Logical {
    OR,
    AND
}
