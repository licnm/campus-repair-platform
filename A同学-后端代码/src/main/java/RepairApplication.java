package com.repair;

import com.repair.entity.User;
import com.repair.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 校园智慧报修服务平台 - 启动类
 */
@SpringBootApplication
public class RepairApplication {

    public static void main(String[] args) {
        SpringApplication.run(RepairApplication.class, args);
    }

    /**
     * 初始化测试数据
     */
    @Bean
    CommandLineRunner initData(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setName("系统管理员");
                admin.setPhone("13800000001");
                admin.setRole(User.Role.ADMIN);
                admin.setEnabled(true);
                userRepository.save(admin);
                System.out.println("管理员账号已创建: admin/admin123");

                User repairer = new User();
                repairer.setUsername("repairer");
                repairer.setPassword(encoder.encode("repair123"));
                repairer.setName("张师傅");
                repairer.setPhone("13800000002");
                repairer.setRole(User.Role.REPAIRER);
                repairer.setEnabled(true);
                userRepository.save(repairer);
                System.out.println("维修员账号已创建: repairer/repair123");

                User repairer2 = new User();
                repairer2.setUsername("repairer2");
                repairer2.setPassword(encoder.encode("repair123"));
                repairer2.setName("王师傅");
                repairer2.setPhone("13800000004");
                repairer2.setRole(User.Role.REPAIRER);
                repairer2.setEnabled(true);
                userRepository.save(repairer2);

                User student = new User();
                student.setUsername("student");
                student.setPassword(encoder.encode("student123"));
                student.setName("李同学");
                student.setPhone("13800000003");
                student.setRole(User.Role.STUDENT);
                student.setEnabled(true);
                userRepository.save(student);
                System.out.println("学生账号已创建: student/student123");

                System.out.println("=== 测试数据初始化完成 ===");
            }
        };
    }
}
