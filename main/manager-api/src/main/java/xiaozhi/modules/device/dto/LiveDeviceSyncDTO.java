package xiaozhi.modules.device.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


/**
 * 设备同步 DTO
 */
@Data
@Schema(description = "设备同步信息")
public class LiveDeviceSyncDTO {
    
    @Schema(description = "设备ID")
    private String deviceId;
    
    @Schema(description = "MAC地址")
    private String macAddress;
    
    @Schema(description = "客户端IP地址")
    private String clientIp;
    
    @Schema(description = "当前会话ID")
    private String sessionId;
    
    @Schema(description = "是否在线(0 离线/1 在线)")
    private Integer isOnline;
    
    @Schema(description = "最后连接时间")
    private String lastConnectedAt;
    
    @Schema(description = "最后断开时间")
    private String lastDisconnectedAt;
    
    @Schema(description = "设备硬件型号")
    private String board;
    
    @Schema(description = "设备别名")
    private String alias;
    
    @Schema(description = "固件版本号")
    private String appVersion;
    
    @Schema(description = "音频格式")
    private String audioFormat;
    
    @Schema(description = "WebSocket连接地址")
    private String websocketUrl;
    
    @Schema(description = "音响音量")
    private Integer audioSpeakerVolume;
    
    @Schema(description = "屏幕亮度")
    private Integer screenBrightness;
    
    @Schema(description = "屏幕主题")
    private String screenTheme;
    
    @Schema(description = "电池电量")
    private Integer batteryLevel;
    
    @Schema(description = "电池充电状态(0 未充电/1 充电中)")
    private Integer batteryCharging;
    
    @Schema(description = "网络类型")
    private String networkType;
    
    @Schema(description = "网络SSID")
    private String networkSsid;
    
    @Schema(description = "网络运营商")
    private String networkCarrier;
} 