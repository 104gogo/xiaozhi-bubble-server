package xiaozhi.modules.sys.dto;

import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 系统状态数据传输对象
 */
@Data
@Schema(description = "系统状态")
public class SystemStatusDTO implements Serializable {

    @Schema(description = "当前日期，格式：yyyy-MM-dd")
    private String currentDate;

    @Schema(description = "截止日期，格式：yyyy-MM-dd")
    private String expireDate;

    @Schema(description = "是否过期")
    private Boolean expired;
} 