package xiaozhi.modules.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 设备状态更新 DTO
 */
@Data
@Schema(description = "设备状态更新信息")
public class DeviceStatusUpdateDTO {
    
    @Schema(description = "设备ID")
    private String deviceId;
    
    @Schema(description = "控制类型")
    private String controlType;
    
    @Schema(description = "控制值")
    private Object value;
    
    @Schema(description = "执行是否成功")
    private Boolean success;
    
    @Schema(description = "时间戳")
    private String timestamp;
}

