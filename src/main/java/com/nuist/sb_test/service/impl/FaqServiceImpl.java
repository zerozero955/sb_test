package com.nuist.sb_test.service.impl;


import com.nuist.sb_test.entity.Faq;
import com.nuist.sb_test.service.IFaqService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FaqServiceImpl implements IFaqService {
    @Override
    public void add(Faq faq) {

    }

    @Override
    public void delete(String faqId) {

    }

    @Override
    public void updateFaq(Faq faq) {

    }

    @Override
    public List<Faq> getFaqByPage(int page, int size, Integer categoryId, String keyword) {
        return List.of();
    }

    @Override
    public int countFaq(Integer categoryId, String keyword) {
        return 0;
    }

    @Override
    public Faq getFaqById(String faqId) {
        return null;
    }

    @Override
    public void syncMysqlToVector() {

    }
}