package ru.dz.autoservice.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.dz.autoservice.model.RatingEntry;
import ru.dz.autoservice.model.ServiceRating;
import ru.dz.autoservice.service.ServiceRatingService;

@RestController
@RequestMapping("/api/rating/services")
@RequiredArgsConstructor
public class RatingController {

    private final ServiceRatingService serviceRatingService;

    @GetMapping("/top")
    public List<RatingEntry> top(@RequestParam(defaultValue = "5") int limit) {
        return serviceRatingService.top(limit);
    }

    @GetMapping("/{id}")
    public ServiceRating of(@PathVariable Long id) {
        return serviceRatingService.of(id);
    }
}
