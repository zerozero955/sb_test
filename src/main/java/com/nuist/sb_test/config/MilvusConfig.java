package com.nuist.sb_test.config;


import io.milvus.client.MilvusServiceClient;
import io.milvus.param.ConnectParam;
import io.milvus.param.IndexType;
import io.milvus.param.MetricType;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//@Configuration
@Getter
@Slf4j
public class MilvusConfig {
    @Value("47.100.116.43")
    private String host;
    @Value("19530")
    private int port;
    @Value("default")
    private String database;
    @Value("1536")
    private int dimension;
    @Value("knowledge_base")
    private String collectionName;
    @Value("ivf_flat")
    private String indexType;
    @Value("COSINE")
    private String metricType;
    @Value("1024")
    private int nlist;

    @Bean
    public MilvusServiceClient milvusCient() {
        ConnectParam connectParam = ConnectParam.newBuilder()
                .withHost(host)
                .withPort(port)
                .withDatabaseName(database)
                .build();
        MilvusServiceClient client = new MilvusServiceClient(connectParam);
        log.info("Milvus 客户端已经连接:{} {}", host, port);
        return client;
    }
    // 获取对应的Milvus MetricType类型
    public MetricType getMilvusMetricType() {
        return switch (metricType.toUpperCase()){
            case "L2" -> MetricType.L2;
            case "IP" -> MetricType.IP;
            case "HAMMING" -> MetricType.HAMMING;
            case "JACCARD" -> MetricType.JACCARD;
            default -> MetricType.COSINE;
        };
    }
    // 获取索引类型
    public IndexType getMivlusIndexType(){
        return switch (indexType.toUpperCase()){
            case "IVF_PQ" -> IndexType.IVF_PQ;
            case "FLAT" -> IndexType.FLAT;
            case "HNSW" -> IndexType.HNSW;
            default -> IndexType.IVF_FLAT;
        };
    }
}