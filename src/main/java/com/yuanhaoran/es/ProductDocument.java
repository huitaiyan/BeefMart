package com.yuanhaoran.es;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;

/**
 * Elasticsearch 商品索引文档
 */
@Data
@Document(indexName = "product", createIndex = true)
public class ProductDocument {

    @Id
    private Long id;

    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String name;

    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String description;

    @Field(type = FieldType.Keyword)
    private String part;

    @Field(type = FieldType.Keyword)
    private String grade;

    @Field(type = FieldType.Keyword)
    private String categoryName;

    @Field(type = FieldType.Double)
    private BigDecimal price;

    @Field(type = FieldType.Integer)
    private Integer stock;

    @Field(type = FieldType.Keyword)
    private String image;

    @Field(type = FieldType.Integer)
    private Integer status;

    public static ProductDocument from(com.yuanhaoran.vo.ProductVO p) {
        ProductDocument doc = new ProductDocument();
        doc.id = p.getId();
        doc.name = p.getName();
        doc.description = p.getDescription();
        doc.part = p.getPart();
        doc.grade = p.getGrade();
        doc.categoryName = p.getCategoryName();
        doc.price = p.getPrice();
        doc.stock = p.getStock();
        doc.image = p.getImage();
        doc.status = p.getStatus();
        return doc;
    }
}
