package com.yikanglife.mapper;

import com.yikanglife.entity.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM user WHERE phone = #{phone}")
    User findByPhone(String phone);

    @Insert("INSERT INTO user(phone, password, name, gender, age) " +
            "VALUES(#{phone}, #{password}, #{name}, #{gender}, #{age})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("SELECT * FROM user ORDER BY created_at DESC")
    List<User> findAll();

    @Select("SELECT id, phone, name, gender, age, body_status, disease_status, created_at, role " +
            "FROM user WHERE id = #{id}")
    User findById(@Param("id") Long id);

    @Update("UPDATE user SET name=#{name}, age=#{age}, gender=#{gender}, " +
            "body_status=#{bodyStatus}, disease_status=#{diseaseStatus} " +
            "WHERE id=#{id} AND role=0")
    int updateProfile(User user);

    @Update("UPDATE user SET password=#{password} WHERE id=#{id} AND role=0")
    int updatePasswordById(@Param("id") Long id, @Param("password") String password);

    @Select({
            "<script>",
            "SELECT * FROM user WHERE role = 0",
            "<if test='phone != null and phone != \"\"'>",
            " AND phone LIKE CONCAT('%', #{phone}, '%')",
            "</if>",
            " ORDER BY created_at DESC",
            "</script>"
    })
    java.util.List<User> findUsersForAdmin(@Param("phone") String phone);

    @Update("UPDATE user SET name=#{name}, phone=#{phone}, age=#{age}, gender=#{gender} WHERE id=#{id} AND role=0")
    int updateByAdmin(User user);

    @Update("UPDATE user SET password=#{password} WHERE id=#{id} AND role=0")
    int resetPassword(@Param("id") Long id, @Param("password") String password);

    @Delete("DELETE FROM user WHERE id=#{id} AND role=0")
    int deleteById(@Param("id") Long id);
}
