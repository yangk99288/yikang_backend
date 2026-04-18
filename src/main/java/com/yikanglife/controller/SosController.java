package com.yikanglife.controller;

import com.yikanglife.entity.SosRecord;
import com.yikanglife.mapper.SosRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/sos")
@CrossOrigin
public class SosController {

    @Autowired
    private SosRecordMapper sosRecordMapper;

    @Value("${gaode.key:}")
    private String gaodeKey;

    private final RestTemplate restTemplate = new RestTemplate();

    /** 发送SOS */
    @PostMapping("/send")
    public Map<String, Object> send(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long userId = params.get("userId") == null ? null : ((Number) params.get("userId")).longValue();
            Double lat = params.get("latitude") == null ? null : ((Number) params.get("latitude")).doubleValue();
            Double lng = params.get("longitude") == null ? null : ((Number) params.get("longitude")).doubleValue();
            String address = params.get("address") == null ? "" : (String) params.get("address");

            if (userId == null) {
                result.put("code", 400);
                result.put("msg", "userId不能为空");
                return result;
            }

            // 强制使用高德API获取详细地址
            String detailedAddress = getDetailedAddressFromGaode(lat, lng);
            if (detailedAddress != null && !detailedAddress.isEmpty()) {
                address = detailedAddress;
            } else if (address == null || address.isEmpty()) {
                address = String.format("坐标：%.5f, %.5f", lat, lng);
            }

            // 创建记录
            SosRecord record = new SosRecord();
            record.setUserId(userId);
            record.setLatitude(lat == null ? null : BigDecimal.valueOf(lat));
            record.setLongitude(lng == null ? null : BigDecimal.valueOf(lng));
            record.setAddress(address);
            record.setStatus(0);

            int rows = sosRecordMapper.insert(record);

            if (rows > 0) {
                result.put("code", 200);
                result.put("msg", "SOS已发送");
                result.put("address", address);
                // 【关键】返回原始WGS-84坐标，用于前端显示
                result.put("wgsLat", lat);
                result.put("wgsLng", lng);
                System.out.println("SOS记录创建成功: id=" + record.getId() + ", address=" + address);
            } else {
                result.put("code", 500);
                result.put("msg", "数据库插入失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("code", 500);
            result.put("msg", "服务器错误: " + e.getMessage());
        }
        return result;
    }

    /**
     * 调用高德地图逆地理编码API - 获取最详细的地址
     */
    private String getDetailedAddressFromGaode(Double lat, Double lng) {
        if (gaodeKey == null || gaodeKey.isEmpty() || lat == null || lng == null) {
            return null;
        }
        try {
            String url = String.format(
                    "https://restapi.amap.com/v3/geocode/regeo?key=%s&location=%.6f,%.6f&extensions=all&radius=1000&batch=false&roadlevel=1",
                    gaodeKey, lng, lat
            );
            System.out.println("高德API请求: " + url.replace(gaodeKey, "****"));

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            System.out.println("高德API响应: " + response);

            if (response == null || !"1".equals(String.valueOf(response.get("status")))) {
                System.out.println("高德API调用失败: " + response);
                return null;
            }

            Map<String, Object> regeocode = (Map<String, Object>) response.get("regeocode");
            if (regeocode == null) {
                return null;
            }

            // 获取格式化地址（最完整的）
            String formattedAddress = getString(regeocode, "formatted_address");

            // 获取地址组件
            Map<String, Object> addressComponent = (Map<String, Object>) regeocode.get("addressComponent");

            // 获取POI信息
            List<Map<String, Object>> pois = null;
            Object poisObj = regeocode.get("pois");
            if (poisObj instanceof List) {
                pois = (List<Map<String, Object>>) poisObj;
            }

            // 构建详细地址
            StringBuilder detail = new StringBuilder();

            // 1. 基础地址（省市区街道）
            if (addressComponent != null) {
                String province = cleanString(getString(addressComponent, "province"));
                String city = cleanString(getString(addressComponent, "city"));
                String district = cleanString(getString(addressComponent, "district"));
                String township = cleanString(getString(addressComponent, "township"));  // 街道/镇
                String street = cleanString(getString(addressComponent, "street"));      // 路名
                String streetNumber = cleanString(getString(addressComponent, "streetNumber")); // 门牌号
                String neighborhood = cleanString(getString(addressComponent, "neighborhood"));  // 社区/小区

                // 省（如果和省不同才加）
                if (!province.isEmpty() && !province.equals("[]")) {
                    detail.append(province);
                }
                // 市
                if (!city.isEmpty() && !city.equals("[]") && !city.equals(province)) {
                    detail.append(city);
                }
                // 区
                if (!district.isEmpty() && !district.equals("[]")) {
                    detail.append(district);
                }
                // 街道/镇
                if (!township.isEmpty() && !township.equals("[]")) {
                    detail.append(township);
                }
                // 路名
                if (!street.isEmpty() && !street.equals("[]")) {
                    detail.append(street);
                }
                // 门牌号（关键修复：检查是否有有效门牌号）
                String cleanNumber = cleanStreetNumber(streetNumber);
                if (!cleanNumber.isEmpty()) {
                    detail.append(cleanNumber).append("号");
                }
            }

            String baseAddress = detail.toString();

            // 2. 优先使用附近的POI（地标）来精确定位
            String nearestPoi = "";
            if (pois != null && !pois.isEmpty()) {
                Map<String, Object> firstPoi = pois.get(0);
                String poiName = cleanString(getString(firstPoi, "name"));
                String poiAddress = cleanString(getString(firstPoi, "address"));
                String distance = cleanString(getString(firstPoi, "distance"));

                if (!poiName.isEmpty()) {
                    nearestPoi = poiName;
                    System.out.println("最近POI: " + poiName + ", 距离: " + distance + "米");
                }
            }

            // 3. 组合最终地址
            String finalAddress;

            // 如果有formattedAddress且比较完整，优先使用
            if (!formattedAddress.isEmpty() && formattedAddress.length() > 10
                    && !formattedAddress.contains("[]") && !formattedAddress.equals("null")) {
                // 清理formattedAddress
                finalAddress = cleanFormattedAddress(formattedAddress);
            }
            // 否则自己拼接
            else if (!baseAddress.isEmpty()) {
                if (!nearestPoi.isEmpty()) {
                    // 有POI：基础地址 + 附近 + POI名称
                    finalAddress = baseAddress + "附近" + nearestPoi;
                } else {
                    finalAddress = baseAddress;
                }
            } else if (!nearestPoi.isEmpty()) {
                finalAddress = nearestPoi + "附近";
            } else {
                // 什么都没有，返回坐标
                finalAddress = String.format("%.5f, %.5f", lat, lng);
            }

            System.out.println("最终地址: " + finalAddress);
            return finalAddress;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 清理字符串
     */
    private String cleanString(String str) {
        if (str == null || str.isEmpty() || str.equals("[]")
                || str.equals("null") || str.equals("Null") || str.equals("NULL")) {
            return "";
        }
        return str.trim();
    }

    /**
     * 清理门牌号：去除"号"字和无效内容
     */
    private String cleanStreetNumber(String number) {
        if (number == null || number.isEmpty()) {
            return "";
        }
        // 去除方括号、null、号字
        String clean = number.replaceAll("[\\[\\]]", "")
                .replaceAll("null", "")
                .replaceAll("号", "")
                .trim();

        // 检查是否是纯数字
        if (clean.matches("\\d+")) {
            return clean;
        }
        // 检查是否是数字-数字的形式（如 88-90）
        if (clean.matches("\\d+[-–—]\\d+")) {
            return clean;
        }
        // 其他情况认为无效
        return "";
    }

    /**
     * 清理格式化地址
     */
    private String cleanFormattedAddress(String address) {
        if (address == null) return "";

        // 去除多余的"号"字（如 "街道号" → "街道"）
        String clean = address.replaceAll("街道号", "街道")
                .replaceAll("路号", "路")
                .replaceAll("巷号", "巷")
                .replaceAll("村号", "村")
                .replaceAll("号号", "号");  // 防止双写

        // 去除[]和null
        clean = clean.replaceAll("\\[\\]", "")
                .replaceAll("null", "")
                .replaceAll("Null", "")
                .trim();

        return clean;
    }


    private String getString(Map<String, Object> map, String key) {
        if (map == null) return "";
        Object val = map.get(key);
        if (val == null || "[]".equals(val) || "null".equals(val) || "Null".equals(val)) return "";
        String str = String.valueOf(val).trim();
        return "[]".equals(str) || "null".equals(str) || "Null".equals(str) ? "" : str;
    }

    @GetMapping("/listAll")
    public Map<String, Object> listAll() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sosRecordMapper.findAll());
        return result;
    }
}