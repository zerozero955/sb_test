package com.nuist.sb_test.Controller;

import com.nuist.sb_test.entity.R;
import com.nuist.sb_test.entity.SensitiveWord;
import com.nuist.sb_test.service.ISensitiveWordService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sensitiveWord")
public class SensitiveWordController {
    private final ISensitiveWordService sensitiveWordService;
    public SensitiveWordController(ISensitiveWordService sensitiveWordService) {
        this.sensitiveWordService = sensitiveWordService;
    }

    // 敏感词添加
    @PostMapping("/add")
    public R addSensitiveWord(@RequestBody SensitiveWord sensitiveWord){
        sensitiveWordService.addSensitiveWord(sensitiveWord);
        return R.ok();
    }
    // 根据id删除
    @DeleteMapping("/delete")
    public R deleteSensitiveWord(@RequestParam Long id){
        sensitiveWordService.deleteSensitiveWord(id);
        return R.ok();
    }

    // 分页搜索敏感词
    @GetMapping("/search")
    public R search(@RequestParam(defaultValue = "1") int page,
                    @RequestParam(defaultValue = "10") int size,
                    @RequestParam(defaultValue = "") String word,
                    @RequestParam(defaultValue = "") String type){
        List<SensitiveWord> list =
                sensitiveWordService.findSensitiveWords(page, size, word, type);
        int total = sensitiveWordService.countSensitiveWords(word, type);
        return R.ok().data("data",list).data("total",total);
    }

}