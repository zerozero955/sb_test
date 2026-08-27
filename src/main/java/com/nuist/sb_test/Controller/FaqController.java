package com.nuist.sb_test.Controller;


import com.nuist.sb_test.entity.Faq;
import com.nuist.sb_test.entity.R;
import com.nuist.sb_test.service.IFaqService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class FaqController {
    private final IFaqService faqService;

    public FaqController(IFaqService faqService) {
        this.faqService = faqService;
    }

    @PostMapping("/add")
    public R add(@RequestBody Faq faq) {
        faqService.add(faq);
        return R.ok();
    }

    @DeleteMapping("/deleteFaq")
    public R deleteFaq(@RequestParam String faqId) {
        faqService.delete(faqId);
        return R.ok();
    }

    @PostMapping("/update")
    public R updateFaq(@RequestBody Faq faq) {
        faqService.updateFaq(faq);
        return R.ok();
    }

    // 分页查询(支持按照分类和关键字进行过滤)
    @GetMapping("/getFaqByPage/{page}/{size}")
    public R getFaqByPage(@PathVariable int page,
                          @PathVariable int size,
                          @RequestParam(required = false) Integer categoryId,
                          @RequestParam(required = false) String keyword) {
        // 根据接收到的参数进行条件分页查询
        List<Faq> faqs = faqService.getFaqByPage(page, size, categoryId, keyword);
        // 统计匹配的faq数量
        int total = faqService.countFaq(categoryId, keyword);
        return R.ok().data("data",faqs).data("total",total);
    }

    @GetMapping("/syncToMilvus")
    public R syncToMilvus() {
        faqService.syncMysqlToVector();
        return R.ok();
    }


}