package com.ecommerce.config;

import com.ecommerce.entity.User;
import com.ecommerce.mapper.UserMapper;
import com.ecommerce.utils.PasswordUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordUtils passwordUtils;

    @Override
    public void run(String... args) {
        User admin = userMapper.selectByUsername("admin");
        if (admin == null) {
            User user = new User();
            user.setUsername("admin");
            user.setPassword(passwordUtils.encode("123456"));
            user.setNickname("管理员");
            userMapper.insert(user);
            log.info("初始化管理员账号: admin / 123456");
        }
    }
}
