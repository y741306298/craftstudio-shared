package com.piliofpala.craftstudio.shared.infra.dal.base;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import java.lang.reflect.Constructor;
import java.util.Date;

@Data
public abstract class BasePO<ID, DO extends BaseEntity<ID>> {
    @Id
    private ID id;
    @CreatedDate
    private Date createTime;
    @LastModifiedDate// mongo可使用此注解自动维护更新时间
    @TableField(updateStrategy = FieldStrategy.NEVER)// mysql不会再显式更新 `update_time`，统一交给 MySQL 的 `ON UPDATE CURRENT_TIMESTAMP`。
    private Date updateTime;
    private Date deleteAt; //软删除日期 null:未删除
    public abstract DO toDO();
    public abstract BasePO<ID, DO> fromDO(DO _do);

    protected void copyBaseFieldsToDO(DO targetDO) {
        targetDO.setId(this.id);
        targetDO.setCreateTime(this.createTime);
        targetDO.setUpdateTime(this.updateTime);
    }

    protected void copyBaseFieldsFromDO(DO targetDO) {
        id = targetDO.getId();
        createTime = targetDO.getCreateTime();
        updateTime = targetDO.getUpdateTime();
    }

    public static <ID, DO extends BaseEntity<ID>, PO extends BasePO<ID, DO>> PO fromDO(DO _do, Class<PO> poClazz){
        try{
            Constructor<PO> constructor = poClazz.getDeclaredConstructor();
            PO po = constructor.newInstance();
            po.setId(_do.getId());
            po.setCreateTime(_do.getCreateTime());
            po.setUpdateTime(_do.getUpdateTime());
            po.fromDO(_do);
            return po;
        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException("无法创建PO");
        }

    }
}
