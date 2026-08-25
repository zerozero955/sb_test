package com.nuist.sb_test.Controller;

import com.nuist.sb_test.entity.user;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class testController {
    @GetMapping("/test")
    public String test(){
        return "What";
    }

    @GetMapping("/pjj")
    public String pjj(){return "PJJ";}

    @GetMapping("/search")
    public String search(@RequestParam String keyword,
        @RequestParam String teacher){
        String str="keyword:"+keyword+" teacher:"+teacher;
        return str;
    }
    @PostMapping("/register")
    public String register(@RequestBody user user){
        return "Register"+user;
    }
}