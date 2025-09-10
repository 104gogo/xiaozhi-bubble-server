package xiaozhi.modules.sys.controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import xiaozhi.common.utils.DateUtils;
import xiaozhi.common.utils.Result;
import xiaozhi.modules.sys.dto.SystemStatusDTO;
import xiaozhi.modules.sys.service.SysParamsService;

/**
 * 系统状态管理
 */
@RestController
@RequestMapping("system")
@Tag(name = "系统状态")
@AllArgsConstructor
public class SystemController {
    private final SysParamsService sysParamsService;

    @GetMapping("/status")
    @Operation(summary = "获取系统状态")
    public Result<SystemStatusDTO> getSystemStatus() {
        SystemStatusDTO statusDTO = new SystemStatusDTO();
        
        // 获取当前日期
        String currentDate = DateUtils.format(new Date(), DateUtils.DATE_PATTERN);
        statusDTO.setCurrentDate(currentDate);
        
        // 从参数管理中获取截止日期
        String expireDate = sysParamsService.getValue("system.expire_date", true);
        if (StringUtils.isBlank(expireDate)) {
            expireDate = "2025-08-20"; // 默认值
        }
        statusDTO.setExpireDate(expireDate);
        
        // 比较日期判断是否过期
        boolean expired = isExpired(currentDate, expireDate);
        statusDTO.setExpired(expired);
        
        return new Result<SystemStatusDTO>().ok(statusDTO);
    }
    
    /**
     * 判断是否过期
     * @param currentDate 当前日期
     * @param expireDate 截止日期
     * @return 是否过期
     */
    private boolean isExpired(String currentDate, String expireDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DateUtils.DATE_PATTERN);
            Date current = sdf.parse(currentDate);
            Date expire = sdf.parse(expireDate);
            return current.after(expire);
        } catch (ParseException e) {
            // 如果日期解析失败，默认返回false
            return false;
        }
    }
} 