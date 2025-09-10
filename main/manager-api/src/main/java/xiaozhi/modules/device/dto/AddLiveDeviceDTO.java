package xiaozhi.modules.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 手动添加设备 DTO
 */
@Data
@Schema(description = "手动添加设备信息")
public class AddLiveDeviceDTO {
    
    @Schema(description = "设备MAC地址/设备ID", required = true)
    @NotBlank(message = "设备MAC地址不能为空")
    private String deviceId;
    
    @Schema(description = "设备别名")
    private String alias;
} 