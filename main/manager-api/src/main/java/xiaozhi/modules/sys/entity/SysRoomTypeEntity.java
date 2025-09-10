package xiaozhi.modules.sys.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.EqualsAndHashCode;
import xiaozhi.common.entity.BaseEntity;

/**
 * 房间类型
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sys_room_type")
public class SysRoomTypeEntity extends BaseEntity {
    /**
     * 房间类型编码
     */
    private String typeCode;
    /**
     * 房间类型名称
     */
    private String typeName;
    /**
     * 标签颜色
     */
    private String typeColor;
    /**
     * 备注
     */
    private String remark;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 状态：0-停用，1-启用
     */
    private Integer status;
    /**
     * 更新者
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updater;
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateDate;
} 