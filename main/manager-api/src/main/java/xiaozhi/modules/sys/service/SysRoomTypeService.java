package xiaozhi.modules.sys.service;

import xiaozhi.common.service.BaseService;
import xiaozhi.modules.sys.entity.SysRoomTypeEntity;

import java.util.List;
import java.util.Map;

/**
 * 房间类型服务接口
 */
public interface SysRoomTypeService extends BaseService<SysRoomTypeEntity> {

    /**
     * 获取启用的房间类型列表
     * @return 房间类型列表
     */
    List<Map<String, Object>> getEnabledRoomTypes();

    /**
     * 检查房间类型编码是否存在
     * @param typeCode 类型编码
     * @return 是否存在
     */
    boolean isTypeCodeExists(String typeCode);
} 