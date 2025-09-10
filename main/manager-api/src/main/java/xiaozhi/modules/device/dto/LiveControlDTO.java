package xiaozhi.modules.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * bubbble控制DTO
 *
 * @since 1.0.0
 */
@Data
@Schema(description = "bubbble控制DTO")
public class LiveControlDTO {
    
    @Schema(description = "设备ID")
    @NotBlank(message = "设备ID不能为空")
    private String deviceId;
    
    @Schema(description = "bubbble间房间号")
    private String roomId;
    
    @Schema(description = "bubbble平台")
    private String platform;
    
    @Schema(description = "其他配置参数")
    private String config;
}
