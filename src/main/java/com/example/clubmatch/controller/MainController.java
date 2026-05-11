package com.example.clubmatch.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

    @GetMapping("/")
    public String home() {
        return "index"; // templates 폴더 안의 index.html 파일을 찾아 화면에 띄우라는 의미
    }
}