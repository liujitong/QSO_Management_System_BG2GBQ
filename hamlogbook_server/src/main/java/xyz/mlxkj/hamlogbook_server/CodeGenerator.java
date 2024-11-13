package xyz.mlxkj.hamlogbook_server;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

public class CodeGenerator {
    /**
     * mybatisPlus工具
     */
        public static void main(String[] args) {
            FastAutoGenerator.create("jdbc:mysql://111.229.170.185:3306/ham_logbook?useUnicode=true&useSSL=false&characterEncoding=utf8&serverTimezone=Asia/Shanghai", "ham_logbook", "liujitong0A@")
                    .globalConfig(builder -> {
                        builder.author("刘纪彤") // 设置作者
                                .outputDir("src/main/java"); // 输出目录
                    })
                    .packageConfig(builder -> {
                        builder.parent("xyz.mlxkj.hamlogbook_server") // 设置父包名
                                .entity("model") // 设置实体类包名
                                .mapper("dao") // 设置 Mapper 接口包名
                                .service("service") // 设置 Service 接口包名
                                .serviceImpl("service.impl") // 设置 Service 实现类包名
                                .xml("mappers"); // 设置 Mapper XML 文件包名
                    })
                    .strategyConfig(builder -> {
                        builder.addInclude("confirm") // 设置需要生成的表名
                                .entityBuilder()
                                .enableLombok() // 启用 Lombok
                                .enableTableFieldAnnotation() // 启用字段注解
                                .controllerBuilder()
                                .enableRestStyle(); // 启用 REST 风格
                    })
                    .templateEngine(new FreemarkerTemplateEngine()) // 使用 Freemarker 模板引擎
                    .execute(); // 执行生成
        }


}