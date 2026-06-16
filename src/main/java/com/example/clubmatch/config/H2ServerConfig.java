package com.example.clubmatch.config;

import org.h2.tools.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.sql.SQLException;

@Configuration
public class H2ServerConfig {

    // 스프링 부트의 톰캣 서버(8085)와는 완전히 별개로 작동하는 'H2 전용 웹 서버'를 엽니다.
    @Bean(initMethod = "start", destroyMethod = "stop")
    public Server h2WebServer() throws SQLException {
        // 시큐리티를 완벽하게 우회하기 위해 포트를 아예 8082번으로 분리해서 켭니다!
        return Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8082");
    }
}