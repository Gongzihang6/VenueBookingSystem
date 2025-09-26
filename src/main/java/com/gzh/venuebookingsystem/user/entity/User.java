package com.gzh.venuebookingsystem.user.entity;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("users")
public class User {
    private Long id;                // 用户编号
    private String studentId;       // 学号
    private String password;        // 密码
    private String name;            // 姓名
    private BigDecimal balance;     // 账户余额
}
