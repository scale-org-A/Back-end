package com.nsnn.andante.common.config;

import com.nsnn.andante.challenge.service.ChallengeCachingService;
import lombok.AllArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class RedisBootStrap {

    private final ChallengeCachingService challengeCachingService;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        challengeCachingService.saveTodayChallengeToRedis();
        challengeCachingService.saveTwoHoursPopularChallengeToRedis();
        challengeCachingService.saveYesterdayPopularChallengeToRedis();
        challengeCachingService.saveChallengeLikesToRedis();
    }
}