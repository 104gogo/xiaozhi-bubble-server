import { getServiceUrl } from '../api';
import RequestService from '../httpRequest';

export default {
    // 已绑设备
    getAgentBindDevices(agentId, callback) {
        RequestService.sendRequest()
            .url(`${getServiceUrl()}/device/bind/${agentId}`)
            .method('GET')
            .success((res) => {
                RequestService.clearRequestTime();
                callback(res);
            })
            .networkFail((err) => {
                console.error('获取设备列表失败:', err);
                RequestService.reAjaxFun(() => {
                    this.getAgentBindDevices(agentId, callback);
                });
            }).send();
    },
    // 删除设备
    deleteDevice(device_id, callback) {
        RequestService.sendRequest()
            .url(`${getServiceUrl()}/device/${device_id}`)
            .method('DELETE')
            .success((res) => {
                RequestService.clearRequestTime();
                callback(res);
            })
            .networkFail((err) => {
                console.error('删除设备失败:', err);
                RequestService.reAjaxFun(() => {
                    this.deleteDevice(device_id, callback);
                });
            }).send();
    },
    // 解绑设备
    unbindDevice(device_id, callback) {
        RequestService.sendRequest()
            .url(`${getServiceUrl()}/device/unbind`)
            .method('POST')
            .data({ deviceId: device_id })
            .success((res) => {
                RequestService.clearRequestTime();
                callback(res);
            })
            .networkFail((err) => {
                console.error('解绑设备失败:', err);
                RequestService.reAjaxFun(() => {
                    this.unbindDevice(device_id, callback);
                });
            }).send();
    },
    // 绑定设备
    bindDevice(agentId, deviceCode, callback) {
        RequestService.sendRequest()
            .url(`${getServiceUrl()}/device/bind/${agentId}/${deviceCode}`)
            .method('POST')
            .success((res) => {
                RequestService.clearRequestTime();
                callback(res);
            })
            .networkFail((err) => {
                console.error('绑定设备失败:', err);
                RequestService.reAjaxFun(() => {
                    this.bindDevice(agentId, deviceCode, callback);
                });
            }).send();
    },
    updateDeviceInfo(id, payload, callback) {
        RequestService.sendRequest()
            .url(`${getServiceUrl()}/device/update/${id}`)
            .method('PUT')
            .data(payload)
            .success((res) => {
                RequestService.clearRequestTime()
                callback(res)
            })
            .networkFail((err) => {
                console.error('更新OTA状态失败:', err)
                this.$message.error(err.msg || '更新OTA状态失败')
                RequestService.reAjaxFun(() => {
                    this.updateDeviceInfo(id, payload, callback)
                })
            }).send()
    },
    // 手动添加设备
    manualAddDevice(params, callback) {
        RequestService.sendRequest()
            .url(`${getServiceUrl()}/device/manual-add`)
            .method('POST')
            .data(params)
            .success((res) => {
                RequestService.clearRequestTime();
                callback(res);
            })
            .networkFail((err) => {
                console.error('手动添加设备失败:', err);
                RequestService.reAjaxFun(() => {
                    this.manualAddDevice(params, callback);
                });
            }).send();
    },
    // 获取实时连接设备列表
    getLiveDevices(params = {}, callback) {
        const queryParams = new URLSearchParams();
        if (params.online_only) {
            queryParams.append('onlineOnly', params.online_only);
        }
        if (params.device_id) {
            queryParams.append('deviceId', params.device_id);
        }
        
        const queryString = queryParams.toString();
        const url = queryString 
            ? `${getServiceUrl()}/device/live/list?${queryString}`
            : `${getServiceUrl()}/device/live/list`;
            
        RequestService.sendRequest()
            .url(url)
            .method('GET')
            .success((res) => {
                RequestService.clearRequestTime();
                callback(res.data);
            })
            .networkFail((err) => {
                console.error('获取实时设备列表失败:', err);
                RequestService.reAjaxFun(() => {
                    this.getLiveDevices(params, callback);
                });
            }).send();
    },
    
    // 手动添加设备
    addLiveDevice(params, callback) {
        return new Promise((resolve, reject) => {
            RequestService.sendRequest()
                .url(`${getServiceUrl()}/device/live/add`)
                .method('POST')
                .data(params)
                .success((res) => {
                    RequestService.clearRequestTime();
                    if (callback) callback(res.data);
                    resolve(res.data);
                })
                .networkFail((err) => {
                    console.error('添加设备失败:', err);
                    RequestService.reAjaxFun(() => {
                        this.addLiveDevice(params, callback);
                    });
                    reject(err);
                }).send();
        });
    },
    
    // 发送消息到设备
    sendMessageToDevice(params, callback) {
        return new Promise((resolve, reject) => {
            RequestService.sendRequest()
                .url(`${getServiceUrl()}/device/live/send-message`)
                .method('POST')
                .data(params)
                .success((res) => {
                    RequestService.clearRequestTime();
                    if (callback) callback(res.data);
                    resolve(res.data);
                })
                .networkFail((err) => {
                    console.error('发送消息到设备失败:', err);
                    RequestService.reAjaxFun(() => {
                        this.sendMessageToDevice(params, callback);
                    });
                    reject(err);
                }).send();
        });
    },

    // 配置设备bubbble间
    configDeviceLiveRoom(deviceId, roomId, callback) {
        return new Promise((resolve, reject) => {
            RequestService.sendRequest()
                .url(`${getServiceUrl()}/device/live/config`)
                .method('POST')
                .data({ deviceId, roomId })
                .success((res) => {
                    RequestService.clearRequestTime();
                    if (callback) callback(res.data);
                    resolve(res.data);
                })
                .networkFail((err) => {
                    console.error('配置bubbble间失败:', err);
                    RequestService.reAjaxFun(() => {
                        this.configDeviceLiveRoom(deviceId, roomId, callback);
                    });
                    reject(err);
                }).send();
        });
    },

    // 开始bubbble
    startLive(params, callback) {
        return new Promise((resolve, reject) => {
            RequestService.sendRequest()
                .url(`${getServiceUrl()}/device/live/start`)
                .method('POST')
                .data(params)
                .success((res) => {
                    RequestService.clearRequestTime();
                    if (callback) callback(res.data);
                    resolve(res.data);
                })
                .networkFail((err) => {
                    console.error('开始bubbble失败:', err);
                    RequestService.reAjaxFun(() => {
                        this.startLive(params, callback);
                    });
                    reject(err);
                }).send();
        });
    },

    // 停止bubbble
    stopLive(deviceId, callback) {
        return new Promise((resolve, reject) => {
            RequestService.sendRequest()
                .url(`${getServiceUrl()}/device/live/stop`)
                .method('POST')
                .data({ deviceId })
                .success((res) => {
                    RequestService.clearRequestTime();
                    if (callback) callback(res.data);
                    resolve(res.data);
                })
                .networkFail((err) => {
                    console.error('停止bubbble失败:', err);
                    RequestService.reAjaxFun(() => {
                        this.stopLive(deviceId, callback);
                    });
                    reject(err);
                }).send();
        });
    },

    // 获取设备bubbble状态
    getDeviceLiveStatus(deviceId, callback) {
        return new Promise((resolve, reject) => {
            RequestService.sendRequest()
                .url(`${getServiceUrl()}/device/live/status/${deviceId}`)
                .method('GET')
                .success((res) => {
                    RequestService.clearRequestTime();
                    if (callback) callback(res.data);
                    resolve(res.data);
                })
                .networkFail((err) => {
                    console.error('获取bubbble状态失败:', err);
                    RequestService.reAjaxFun(() => {
                        this.getDeviceLiveStatus(deviceId, callback);
                    });
                    reject(err);
                }).send();
        });
    },

    // 获取所有设备bubbble状态列表
    getDeviceLiveStatusList(callback) {
        return new Promise((resolve, reject) => {
            RequestService.sendRequest()
                .url(`${getServiceUrl()}/device/live/status`)
                .method('GET')
                .success((res) => {
                    RequestService.clearRequestTime();
                    if (callback) callback(res.data);
                    resolve(res.data);
                })
                .networkFail((err) => {
                    console.error('获取设备bubbble状态列表失败:', err);
                    RequestService.reAjaxFun(() => {
                        this.getDeviceLiveStatusList(callback);
                    });
                    reject(err);
                }).send();
        });
    },
}
