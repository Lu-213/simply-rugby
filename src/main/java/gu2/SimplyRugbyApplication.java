package gu2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 后端创建功能模块时对应的步骤
 * 1.先创建数据库表
 * 2.在entity下创建实体类
 * 3.在mapper下创建service的接口类（interface）
 * 4.在service下创建service的接口类（interface）
 * 5.在service下的impl中创建service接口类的实现类
 * 6.service接口类中，创建好所有的方法声明（interface）
 * 7.在service接口的实现类中实现所有的方法
 * 8.最后创建controller
 * 命名规范：包名英文全部小写，类名英文驼峰命名，首字母大写，如UserController；
 * 方法名,变量名，对象名，驼峰命名第一个字母小写，如userService
 * 枚举类中的名称全部大写，单词之间下划线连接，参照ResultCode
 * 所有常量名称全部大写，单词间下划线连接
 */
@SpringBootApplication
@EnableScheduling
public class SimplyRugbyApplication {

    public static void main(String[] args) {
        SpringApplication.run(SimplyRugbyApplication.class, args);
    }

}
