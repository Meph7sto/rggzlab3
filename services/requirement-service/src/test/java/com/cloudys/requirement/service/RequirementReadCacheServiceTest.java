package com.cloudys.requirement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.cloudys.requirement.entity.ManageRequirement;
import com.cloudys.requirement.repository.ManageRequirementRepository;
import com.cloudys.requirement.repository.RequirementTestLinkRepository;

@SpringJUnitConfig(RequirementReadCacheServiceTest.Config.class)
class RequirementReadCacheServiceTest {

    private final ManageRequirementRepository requirementRepository;
    private final RequirementTestLinkRepository linkRepository;
    private final RedisCacheService cacheService;
    private final RequirementReadCacheService service;

    @Autowired
    RequirementReadCacheServiceTest(ManageRequirementRepository requirementRepository,
                                    RequirementTestLinkRepository linkRepository,
                                    RedisCacheService cacheService,
                                    RequirementReadCacheService service) {
        this.requirementRepository = requirementRepository;
        this.linkRepository = linkRepository;
        this.cacheService = cacheService;
        this.service = service;
    }

    @BeforeEach
    void setUp() {
        ManageRequirement requirement = new ManageRequirement();
        requirement.setReqId("req-1");
        requirement.setProjectId("proj-1");
        requirement.setRequirementType("top_level");
        requirement.setStatus("draft");
        requirement.setTitle("Cached requirement");
        requirement.setOrderIndex(1);
        requirement.setDeleted(false);
        requirement.setCreatedAt(Instant.parse("2026-06-20T00:00:00Z"));
        requirement.setUpdatedAt(Instant.parse("2026-06-20T00:00:00Z"));

        when(requirementRepository.findByProjectIdAndDeletedFalseOrderByOrderIndexAscCreatedAtDesc("proj-1"))
                .thenReturn(List.of(requirement));
        when(linkRepository.findByRequirementIdOrderByCreatedAtDesc("req-1")).thenReturn(List.of());
        Map<String, Map<String, Object>> store = new HashMap<>();
        when(cacheService.getOrLoad(org.mockito.ArgumentMatchers.eq("requirements:proj-1:false:false"),
                org.mockito.ArgumentMatchers.any())).thenAnswer(invocation -> {
                    String key = invocation.getArgument(0, String.class);
                    @SuppressWarnings("unchecked")
                    Supplier<Map<String, Object>> loader = invocation.getArgument(1, Supplier.class);
                    return store.computeIfAbsent(key, ignored -> loader.get());
                });
    }

    @Test
    void cachesRequirementListByProjectAndFlags() {
        Map<String, Object> first = service.listRequirements("proj-1", false, false);
        Map<String, Object> second = service.listRequirements("proj-1", false, false);

        assertThat(first).isEqualTo(second);
        verify(requirementRepository, times(1))
                .findByProjectIdAndDeletedFalseOrderByOrderIndexAscCreatedAtDesc("proj-1");
        verify(linkRepository, times(1)).findByRequirementIdOrderByCreatedAtDesc("req-1");
    }

    @Configuration
    static class Config {

        @Bean
        ManageRequirementRepository requirementRepository() {
            return mock(ManageRequirementRepository.class);
        }

        @Bean
        RequirementTestLinkRepository linkRepository() {
            return mock(RequirementTestLinkRepository.class);
        }

        @Bean
        RedisCacheService cacheService() {
            return mock(RedisCacheService.class);
        }

        @Bean
        RequirementReadCacheService requirementReadCacheService(ManageRequirementRepository requirementRepository,
                                                                RequirementTestLinkRepository linkRepository,
                                                                RedisCacheService cacheService) {
            return new RequirementReadCacheService(requirementRepository, linkRepository, cacheService);
        }
    }
}
