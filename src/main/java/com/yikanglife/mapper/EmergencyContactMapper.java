package com.yikanglife.mapper;

import com.yikanglife.entity.EmergencyContact;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface EmergencyContactMapper {

    @Insert("INSERT INTO emergency_contact(user_id, contact_name, contact_phone, relationship) " +
            "VALUES(#{userId}, #{contactName}, #{contactPhone}, #{relationship})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(EmergencyContact contact);

    // ✅ 使用 resultMap 确保字段正确映射
    @Results(id = "contactMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "contactName", column = "contact_name"),
            @Result(property = "contactPhone", column = "contact_phone"),
            @Result(property = "relationship", column = "relationship"),
            @Result(property = "createdAt", column = "created_at")
    })
    @Select("SELECT * FROM emergency_contact WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<EmergencyContact> findByUserId(Long userId);

    @Update("UPDATE emergency_contact SET contact_name=#{contactName}, contact_phone=#{contactPhone}, relationship=#{relationship} " +
            "WHERE id=#{id} AND user_id=#{userId}")
    int update(EmergencyContact contact);

    @Delete("DELETE FROM emergency_contact WHERE id=#{id} AND user_id=#{userId}")
    int deleteById(@Param("id") Long id, @Param("userId") Long userId);
}