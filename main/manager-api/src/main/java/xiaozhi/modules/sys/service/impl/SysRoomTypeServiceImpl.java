package xiaozhi.modules.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import xiaozhi.common.service.impl.BaseServiceImpl;
import xiaozhi.modules.sys.dao.SysRoomTypeDao;
import xiaozhi.modules.sys.entity.SysRoomTypeEntity;
import xiaozhi.modules.sys.service.SysRoomTypeService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 房间类型服务实现类
 */
@Service
public class SysRoomTypeServiceImpl extends BaseServiceImpl<SysRoomTypeDao, SysRoomTypeEntity> implements SysRoomTypeService {

    @Autowired
    private SysRoomTypeDao sysRoomTypeDao;

    @Override
    public List<Map<String, Object>> getEnabledRoomTypes() {
        LambdaQueryWrapper<SysRoomTypeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRoomTypeEntity::getStatus, 1) // 只查询启用状态的
                .orderByAsc(SysRoomTypeEntity::getSort) // 按排序字段升序
                .orderByAsc(SysRoomTypeEntity::getId); // 再按ID升序

        List<SysRoomTypeEntity> list = sysRoomTypeDao.selectList(wrapper);

        return list.stream().map(entity -> {
            Map<String, Object> map = new HashMap<>();
            map.put("value", entity.getTypeCode());
            map.put("label", entity.getTypeName());
            map.put("color", entity.getTypeColor());
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public boolean isTypeCodeExists(String typeCode) {
        LambdaQueryWrapper<SysRoomTypeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRoomTypeEntity::getTypeCode, typeCode);
        return sysRoomTypeDao.selectCount(wrapper) > 0;
    }
} 