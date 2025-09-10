package xiaozhi.modules.device.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import xiaozhi.common.utils.Result;
import xiaozhi.modules.device.dto.DeviceStatusUpdateDTO;
import xiaozhi.modules.device.service.LiveDeviceService;

/**
 * 设备状态控制器
 */
@Slf4j
@RestController
@RequestMapping("/device/live")
@Tag(name = "设备状态管理")
@AllArgsConstructor
public class DeviceStatusController {
    
    private final LiveDeviceService liveDeviceService;
    
    @PostMapping("/update-status")
    @Operation(summary = "更新设备状态", description = "接收设备状态更新通知并更新数据库")
    public Result<Boolean> updateDeviceStatus(@RequestBody DeviceStatusUpdateDTO statusUpdateDTO) {
        try {
            log.info("收到设备状态更新请求: deviceId={}, controlType={}, value={}, success={}", 
                statusUpdateDTO.getDeviceId(), 
                statusUpdateDTO.getControlType(), 
                statusUpdateDTO.getValue(), 
                statusUpdateDTO.getSuccess());
            
            boolean result = liveDeviceService.updateDeviceStatus(statusUpdateDTO);
            
            if (result) {
                return new Result<Boolean>().ok(true);
            } else {
                return new Result<Boolean>().error("设备状态更新失败");
            }
            
        } catch (Exception e) {
            log.error("设备状态更新异常", e);
            return new Result<Boolean>().error("设备状态更新异常: " + e.getMessage());
        }
    }
}

