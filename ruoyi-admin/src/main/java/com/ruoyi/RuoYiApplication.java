package com.ruoyi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 启动程序
 *
 * @author ruoyi
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
@EnableAsync
public class RuoYiApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(RuoYiApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  价格测算启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                "  __  __       _ _   _       _       \n" +
                " |  \\/  |     (_) | (_)     (_)      \n" +
                " | \\  / | __ _ _| |_| _ _ __  _  ___  \n" +
                " | |\\/| |/ _` | | __| | '_ \\| |/ _ \\ \n" +
                " | |  | | (_| | | |_| | |_) | |  __/ \n" +
                " |_|  |_|\\__,_|_|\\__|_| .__/|_|\\___| \n" +
                "                     | |            \n" +
                "                     |_|            ");
    }
}
