package com.bej.product.service;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.bej.common.dto.PageResponse;
import com.bej.common.messaging.MessagingConstants;
import com.bej.common.messaging.event.ProductSyncedEvent;
import com.bej.product.search.ProductSearchDocument;
import com.bej.product.search.ProductSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSearchService {

    private final ProductSearchRepository searchRepository;
    private final ElasticsearchOperations elasticsearchOperations;

    @KafkaListener(topics = MessagingConstants.TOPIC_PRODUCT_SYNCED, groupId = "product-es-sync-cg")
    public void consumeProductSynced(ProductSyncedEvent event) {
        log.info("Syncing product {} to Elasticsearch (action={})", event.getProductId(), event.getAction());
        if ("DELETE".equalsIgnoreCase(event.getAction())) {
            searchRepository.deleteById(event.getProductId());
            return;
        }

        List<ProductSearchDocument.AttributeEntry> attrs = event.getAttributes() == null ? List.of()
                : event.getAttributes().stream()
                .map(a -> new ProductSearchDocument.AttributeEntry(a.getKey(), a.getValue()))
                .toList();

        ProductSearchDocument doc = ProductSearchDocument.builder()
                .id(event.getProductId())
                .slug(event.getSlug())
                .name(event.getName())
                .description(event.getDescription())
                .specsText(event.getSpecsText())
                .status(event.getStatus())
                .productType(event.getProductType())
                .categoryId(event.getCategoryId())
                .categoryPath(event.getCategoryPath())
                .categoryName(event.getCategoryName())
                .brandId(event.getBrandId())
                .brandName(event.getBrandName())
                .minPrice(event.getMinPrice())
                .maxPrice(event.getMaxPrice())
                .inStock(event.isInStock())
                .soldCount(event.getSoldCount())
                .thumbnailKey(event.getThumbnailKey())
                .attributes(attrs)
                .createdAt(event.getCreatedAt())
                .build();

        searchRepository.save(doc);
    }

    public PageResponse<ProductSearchDocument> search(
            String keyword,
            String categoryPath,
            Long brandId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            String attrKey,
            String attrValue,
            int page,
            int size) {

        BoolQuery.Builder bool = new BoolQuery.Builder();
        bool.filter(f -> f.term(t -> t.field("status").value("ACTIVE")));

        if (keyword != null && !keyword.isBlank()) {
            bool.must(m -> m.multiMatch(mm -> mm
                    .query(keyword)
                    .fields("name^3", "brandName^2", "categoryName^2", "specsText", "description")
                    .fuzziness("AUTO")
            ));
        }
        if (categoryPath != null && !categoryPath.isBlank()) {
            bool.filter(f -> f.prefix(p -> p.field("categoryPath").value(categoryPath)));
        }
        if (brandId != null) {
            bool.filter(f -> f.term(t -> t.field("brandId").value(brandId)));
        }
        if (inStock != null) {
            bool.filter(f -> f.term(t -> t.field("inStock").value(inStock)));
        }
        if (minPrice != null || maxPrice != null) {
            bool.filter(f -> f.range(r -> r.number(nr -> {
                nr.field("minPrice");
                if (minPrice != null) nr.gte(minPrice.doubleValue());
                if (maxPrice != null) nr.lte(maxPrice.doubleValue());
                return nr;
            })));
        }
        if (attrKey != null && !attrKey.isBlank() && attrValue != null && !attrValue.isBlank()) {
            bool.filter(f -> f.nested(n -> n
                    .path("attributes")
                    .query(nq -> nq.bool(nb -> nb
                            .must(m -> m.term(t -> t.field("attributes.key").value(attrKey)))
                            .must(m -> m.term(t -> t.field("attributes.value").value(attrValue)))
                    ))
            ));
        }

        NativeQuery query = NativeQuery.builder()
                .withQuery(Query.of(q -> q.bool(bool.build())))
                .withPageable(PageRequest.of(page, size))
                .build();

        SearchHits<ProductSearchDocument> hits = elasticsearchOperations.search(query, ProductSearchDocument.class);
        List<ProductSearchDocument> items = hits.getSearchHits().stream().map(SearchHit::getContent).toList();
        long total = hits.getTotalHits();

        return PageResponse.<ProductSearchDocument>builder()
                .items(items)
                .page(page)
                .size(size)
                .totalElements(total)
                .totalPages((int) Math.ceil((double) total / size))
                .build();
    }

    public List<String> suggest(String prefix, int limit) {
        if (prefix == null || prefix.isBlank()) return List.of();
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> b
                        .filter(f -> f.term(t -> t.field("status").value("ACTIVE")))
                        .must(m -> m.matchPhrasePrefix(mp -> mp.field("name").query(prefix)))
                ))
                .withPageable(PageRequest.of(0, Math.min(limit, 10)))
                .build();

        return elasticsearchOperations.search(query, ProductSearchDocument.class)
                .getSearchHits().stream()
                .map(h -> h.getContent().getName())
                .distinct()
                .toList();
    }
}
