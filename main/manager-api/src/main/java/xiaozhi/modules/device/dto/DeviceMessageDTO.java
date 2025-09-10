package xiaozhi.modules.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 设备消息发送DTO
 *
 * @since 1.0.0
 */
@Data
@Schema(description = "设备消息发送DTO")
public class DeviceMessageDTO {
    
    @Schema(description = "设备ID")
    @NotBlank(message = "设备ID不能为空")
    private String deviceId;
    
    @Schema(description = "消息内容")
    @NotBlank(message = "消息内容不能为空")
    @Size(max = 500, message = "消息内容不能超过500个字符")
    private String content;
    
    @Schema(description = "消息类型：text-文本显示，control-控制消息，tts-语音播报，notification-系统通知")
    @NotBlank(message = "消息类型不能为空")
    private String messageType;
    
    @Schema(description = "发送者")
    private String sender = "管理员";
} 