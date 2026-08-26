package com.nuist.sb_test.service;

import com.nuist.sb_test.entity.Faq;

import java.util.List;

/*
 * 知识库服务接口
 * 定义FAQ的CRUD操作以及mysql<->Milvus数据同步
 * */
public interface IFaqService {
    //    新增FAQ(此处会同时写入Mysql和Milvus)
    void add(Faq faq);
    // 删除FAQ(此处也会同时删除Mysql和Milvus中的数据)
    void delete(String faqId);
    // 更新FAQ(此处也会同时更新Mysql和Milvus中的数据)
    void updateFaq(Faq faq);
    //  分页查询FAQ
    List<Faq> getFaqByPage(int page,int size,Integer categoryId,String keyword);
    // 统计总数
    int countFaq(Integer categoryId,String keyword);
    // 查询faq
    Faq getFaqById(String faqId);
    // 全量同步:将mysql中已有的所有FAQ数据同步写入到milvus数据库中
    void syncMysqlToVector();
}