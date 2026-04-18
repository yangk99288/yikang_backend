package com.yikanglife.mapper;

import com.yikanglife.entity.HealthRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface HealthRecordMapper {

    @Insert("INSERT INTO health_record(user_id, systolic_pressure, diastolic_pressure, " +
            "blood_sugar_fasting, blood_sugar_post, " +
            "blood_fat_tc, blood_fat_ldl, blood_fat_hdl, blood_fat_tg, " +
            "heart_rate, weight, uric_acid, hemoglobin, bone_density, bmi, " +
            "blood_oxygen, temperature, sleep_duration, step_count, " +
            "blood_pressure_level, blood_sugar_level, health_risk, advice, remark) " +
            "VALUES(#{userId}, #{systolicPressure}, #{diastolicPressure}, " +
            "#{bloodSugarFasting}, #{bloodSugarPost}, " +
            "#{bloodFatTc}, #{bloodFatLdl}, #{bloodFatHdl}, #{bloodFatTg}, " +
            "#{heartRate}, #{weight}, #{uricAcid}, #{hemoglobin}, #{boneDensity}, #{bmi}, " +
            "#{bloodOxygen}, #{temperature}, #{sleepDuration}, #{stepCount}, " +
            "#{bloodPressureLevel}, #{bloodSugarLevel}, #{healthRisk}, #{advice}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(HealthRecord record);

    @Select("SELECT * FROM health_record WHERE user_id = #{userId} ORDER BY record_time DESC LIMIT 50")
    List<HealthRecord> findByUserId(Long userId);

    @Select("SELECT h.*, u.name as userName FROM health_record h LEFT JOIN user u ON h.user_id = u.id ORDER BY h.record_time DESC")
    List<Map<String, Object>> findAllRecord();

    @Select({
            "<script>",
            "SELECT h.*, u.name AS user_name, u.phone AS user_phone",
            "FROM health_record h LEFT JOIN user u ON h.user_id = u.id WHERE 1=1",
            "<if test='userId != null'> AND h.user_id = #{userId} </if>",
            "<if test='startTime != null'> AND h.record_time &gt;= #{startTime} </if>",
            "<if test='endTime != null'> AND h.record_time &lt;= #{endTime} </if>",
            "ORDER BY h.record_time DESC",
            "</script>"
    })
    List<Map<String, Object>> findAllForAdmin(@Param("userId") Long userId,
                                              @Param("startTime") String startTime,
                                              @Param("endTime") String endTime);

    @Select("SELECT * FROM health_record WHERE id=#{id} LIMIT 1")
    Map<String, Object> findMapById(@Param("id") Long id);

    @Select("SELECT * FROM health_record WHERE user_id = #{userId} AND record_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) ORDER BY record_time DESC")
    List<HealthRecord> findRecentByUserId(Long userId);

    @Update("UPDATE health_record SET " +
            "systolic_pressure=#{systolicPressure}, diastolic_pressure=#{diastolicPressure}, " +
            "blood_sugar_fasting=#{bloodSugarFasting}, blood_sugar_post=#{bloodSugarPost}, " +
            "blood_fat_tc=#{bloodFatTc}, blood_fat_ldl=#{bloodFatLdl}, blood_fat_hdl=#{bloodFatHdl}, blood_fat_tg=#{bloodFatTg}, " +
            "heart_rate=#{heartRate}, weight=#{weight}, uric_acid=#{uricAcid}, hemoglobin=#{hemoglobin}, " +
            "bone_density=#{boneDensity}, bmi=#{bmi}, blood_oxygen=#{bloodOxygen}, temperature=#{temperature}, " +
            "sleep_duration=#{sleepDuration}, step_count=#{stepCount}, " +
            "blood_pressure_level=#{bloodPressureLevel}, blood_sugar_level=#{bloodSugarLevel}, " +
            "health_risk=#{healthRisk}, advice=#{advice}, remark=#{remark}, admin_note=#{adminNote} " +
            "WHERE id=#{id}")
    int updateAllByAdmin(
            @Param("id") Long id,
            @Param("systolicPressure") Integer systolicPressure,
            @Param("diastolicPressure") Integer diastolicPressure,
            @Param("bloodSugarFasting") java.math.BigDecimal bloodSugarFasting,
            @Param("bloodSugarPost") java.math.BigDecimal bloodSugarPost,
            @Param("bloodFatTc") java.math.BigDecimal bloodFatTc,
            @Param("bloodFatLdl") java.math.BigDecimal bloodFatLdl,
            @Param("bloodFatHdl") java.math.BigDecimal bloodFatHdl,
            @Param("bloodFatTg") java.math.BigDecimal bloodFatTg,
            @Param("heartRate") Integer heartRate,
            @Param("weight") java.math.BigDecimal weight,
            @Param("uricAcid") java.math.BigDecimal uricAcid,
            @Param("hemoglobin") java.math.BigDecimal hemoglobin,
            @Param("boneDensity") java.math.BigDecimal boneDensity,
            @Param("bmi") java.math.BigDecimal bmi,
            @Param("bloodOxygen") java.math.BigDecimal bloodOxygen,
            @Param("temperature") java.math.BigDecimal temperature,
            @Param("sleepDuration") Integer sleepDuration,
            @Param("stepCount") Integer stepCount,
            @Param("bloodPressureLevel") String bloodPressureLevel,
            @Param("bloodSugarLevel") String bloodSugarLevel,
            @Param("healthRisk") String healthRisk,
            @Param("advice") String advice,
            @Param("remark") String remark,
            @Param("adminNote") String adminNote
    );

    @Delete("DELETE FROM health_record WHERE id=#{id} AND user_id=#{userId}")
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}