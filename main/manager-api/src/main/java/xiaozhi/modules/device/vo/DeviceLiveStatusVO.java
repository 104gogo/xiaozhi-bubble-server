package xiaozhi.modules.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 设备bubbble状态信息 VO
 */
@Data
@Schema(description = "设备bubbble状态信息")
public class DeviceLiveStatusVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "设备ID")
    private String deviceId;

    @Schema(description = "bubbble状态: living(bubbble中)/idle(待bubbble)")
    private String status;

    @Schema(description = "bubbble间URL")
    private String roomUrl;

    @Schema(description = "bubbble间ID")
    private String roomId;

    @Schema(description = "开始bubbble时间戳(毫秒)")
    private Long startTime;

    @Schema(description = "设备是否在线")
    private Boolean isOnline;
} 