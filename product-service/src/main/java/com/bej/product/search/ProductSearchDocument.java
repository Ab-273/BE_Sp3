package com.bej.product.search;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Document(indexName = "bej_products")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductSearchDocument {

    @Id
    String id;

    @Field(type = FieldType.Keyword)
    String slug;

    @Field(type = FieldType.Text)
    String name;

    @Field(type = FieldType.Text)
    String description;

    @Field(type = FieldType.Text)
    String specsText;

    @Field(type = FieldType.Keyword)
    String status;

    @Field(type = FieldType.Keyword)
    String productType;

    @Field(type = FieldType.Long)
    Long categoryId;

    @Field(type = FieldType.Keyword)
    String categoryPath;

    @Field(type = FieldType.Keyword)
    String categoryName;

    @Field(type = FieldType.Long)
    Long brandId;

    @Field(type = FieldType.Keyword)
    String brandName;

    @Field(type = FieldType.Double)
    BigDecimal minPrice;

    @Field(type = FieldType.Double)
    BigDecimal maxPrice;

    @Field(type = FieldType.Boolean)
    boolean inStock;

    @Field(type = FieldType.Integer)
    int soldCount;

    @Field(type = FieldType.Keyword)
    String thumbnailKey;

    @Field(type = FieldType.Nested)
    List<AttributeEntry> attributes;

    @Field(type = FieldType.Date)
    Instant createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class AttributeEntry {
        @Field(type = FieldType.Keyword)
        String key;

        @Field(type = FieldType.Keyword)
        String value;
    }
}
