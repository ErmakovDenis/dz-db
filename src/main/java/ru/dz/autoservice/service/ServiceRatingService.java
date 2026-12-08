package ru.dz.autoservice.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.dz.autoservice.entity.ServiceItem;
import ru.dz.autoservice.exception.ResourceNotFoundException;
import ru.dz.autoservice.model.RatingEntry;
import ru.dz.autoservice.model.ServiceRating;
import ru.dz.autoservice.repository.ServiceItemRepository;
import ru.dz.autoservice.repository.WorkOrderRepository;

@Slf4j
@Service
@Order(2)
@RequiredArgsConstructor
public class ServiceRatingService implements ApplicationRunner {

    public static final String RATING_KEY = "rating:service:cost";

    private final StringRedisTemplate redis;
    private final WorkOrderRepository workOrderRepository;
    private final ServiceItemRepository serviceItemRepository;

    @Override
    public void run(ApplicationArguments args) {
        rebuild();
    }

    public void rebuild() {
        redis.delete(RATING_KEY);
        for (WorkOrderRepository.ServiceCostSum row : workOrderRepository.sumCostByService()) {
            redis.opsForZSet().add(RATING_KEY, row.getServiceId().toString(), row.getTotal().doubleValue());
        }
        Long size = redis.opsForZSet().size(RATING_KEY);
        log.info("rating rebuilt, size={}", size == null ? 0 : size);
    }

    public void addCost(Long serviceId, BigDecimal cost) {
        redis.opsForZSet().incrementScore(RATING_KEY, serviceId.toString(), cost.doubleValue());
    }

    @Transactional(readOnly = true)
    public List<RatingEntry> top(int limit) {
        Set<ZSetOperations.TypedTuple<String>> tuples =
                redis.opsForZSet().reverseRangeWithScores(RATING_KEY, 0, limit - 1L);
        if (tuples == null || tuples.isEmpty()) {
            return List.of();
        }

        List<Long> ids = tuples.stream().map(t -> Long.valueOf(t.getValue())).toList();
        Map<Long, ServiceItem> byId = serviceItemRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(ServiceItem::getId, item -> item));

        return tuples.stream()
                .map(t -> {
                    Long id = Long.valueOf(t.getValue());
                    ServiceItem item = byId.get(id);
                    return new RatingEntry(
                            id,
                            item == null ? null : item.getCode(),
                            item == null ? null : item.getName(),
                            t.getScore() == null ? 0 : t.getScore().longValue()
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public ServiceRating of(Long serviceId) {
        ServiceItem item = serviceItemRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service item not found: id=" + serviceId));
        Double score = redis.opsForZSet().score(RATING_KEY, serviceId.toString());
        Long rank = redis.opsForZSet().reverseRank(RATING_KEY, serviceId.toString());
        return new ServiceRating(
                serviceId,
                item.getCode(),
                item.getName(),
                score == null ? 0 : score.longValue(),
                rank == null ? null : rank + 1
        );
    }
}
