package xiaozhi.modules.device.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import xiaozhi.modules.device.entity.LiveDeviceEntity;

import java.util.Map;

/**
 * 实时设备连接信息 Dao
 */
@Mapper
public interface LiveDeviceDao extends BaseMapper<LiveDeviceEntity> {
    
    /**
     * 获取设备统计信息
     * @return 统计信息
     */
    @Select("SELECT " +
            "COUNT(*) as total_count, " +
            "SUM(CASE WHEN is_online = 1 THEN 1 ELSE 0 END) as online_count, " +
            "SUM(CASE WHEN is_online = 0 THEN 1 ELSE 0 END) as offline_count " +
            "FROM live_device")
    Map<String, Object> getDeviceStatistics();
    
    /**
     * 获取指定用户的设备统计信息
     * @param userId 用户ID
     * @return 统计信息
     */
    @Select("SELECT " +
            "COUNT(*) as total_count, " +
            "SUM(CASE WHEN is_online = 1 THEN 1 ELSE 0 END) as online_count, " +
            "SUM(CASE WHEN is_online = 0 THEN 1 ELSE 0 END) as offline_count " +
            "FROM live_device WHERE user_id = #{userId}")
    Map<String, Object> getDeviceStatisticsByUserId(Long userId);
} 