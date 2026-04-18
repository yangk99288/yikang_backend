package com.yikanglife.mapper;

import com.yikanglife.entity.SosRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface SosRecordMapper {

    @Insert("INSERT INTO sos_record(user_id, latitude, longitude, address) " +
            "VALUES(#{userId}, #{latitude}, #{longitude}, #{address})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SosRecord record);

    @Select("SELECT * FROM sos_record ORDER BY created_at DESC")
    List<SosRecord> findAll();

    @Select({
            "<script>",
            "SELECT s.*, u.name AS user_name, u.phone AS user_phone",
            "FROM sos_record s",
            "LEFT JOIN user u ON s.user_id = u.id",
            "WHERE 1=1",
            "<if test='userId != null'> AND s.user_id = #{userId} </if>",
            "<if test='startTime != null and startTime != \"\"'> AND s.created_at &gt;= #{startTime} </if>",
            "<if test='endTime != null and endTime != \"\"'> AND s.created_at &lt;= #{endTime} </if>",
            "ORDER BY s.created_at DESC",
            "</script>"
    })
    java.util.List<java.util.Map<String, Object>> findAllForAdmin(
            @Param("userId") Long userId,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime
    );

    @Update("UPDATE sos_record SET status=#{status} WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("DELETE FROM sos_record WHERE id=#{id}")
    int deleteById(@Param("id") Long id);
}
