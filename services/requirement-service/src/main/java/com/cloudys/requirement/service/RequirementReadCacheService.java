package com.cloudys.requirement.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.cloudys.requirement.entity.ManageRequirement;
import com.cloudys.requirement.entity.RequirementTestLink;
import com.cloudys.requirement.repository.ManageRequirementRepository;
import com.cloudys.requirement.repository.RequirementTestLinkRepository;

@Service
public class RequirementReadCacheService {

    private final ManageRequirementRepository requirementRepository;
    private final RequirementTestLinkRepository requirementTestLinkRepository;
    private final RedisCacheService cacheService;

    public RequirementReadCacheService(ManageRequirementRepository requirementRepository,
                                       RequirementTestLinkRepository requirementTestLinkRepository,
                                       RedisCacheService cacheService) {
        this.requirementRepository = requirementRepository;
        this.requirementTestLinkRepository = requirementTestLinkRepository;
        this.cacheService = cacheService;
    }

    public Map<String, Object> listRequirements(String projectId, boolean tree, boolean includeDeleted) {
        String cacheKey = "requirements:" + projectId + ":" + tree + ":" + includeDeleted;
        return cacheService.getOrLoad(cacheKey, () -> loadRequirements(projectId, tree, includeDeleted));
    }

    public void evictAll() {
        cacheService.evictPrefixes("requirements:");
    }

    private Map<String, Object> loadRequirements(String projectId, boolean tree, boolean includeDeleted) {
        List<ManageRequirement> requirements = includeDeleted
                ? requirementRepository.findByProjectIdOrderByOrderIndexAscCreatedAtDesc(projectId)
                : requirementRepository.findByProjectIdAndDeletedFalseOrderByOrderIndexAscCreatedAtDesc(projectId);

        if (tree) {
            return Map.of("requirements", buildTree(requirements));
        }
        return Map.of("requirements", requirements.stream().map(this::toMap).toList());
    }

    private List<Map<String, Object>> buildTree(List<ManageRequirement> requirements) {
        Map<String, Map<String, Object>> nodeMap = new LinkedHashMap<>();
        for (ManageRequirement req : requirements) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("requirement", toMap(req));
            node.put("children", new ArrayList<>());
            nodeMap.put(req.getReqId(), node);
        }

        List<Map<String, Object>> roots = new ArrayList<>();
        for (ManageRequirement req : requirements) {
            Map<String, Object> node = nodeMap.get(req.getReqId());
            String parentId = req.getParentId();
            if (parentId != null && nodeMap.containsKey(parentId)) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) nodeMap.get(parentId).get("children");
                children.add(node);
            } else {
                roots.add(node);
            }
        }

        for (Map<String, Object> node : nodeMap.values()) {
            sortTreeChildren(node);
        }
        roots.sort(this::compareTreeNodes);
        return roots;
    }

    private void sortTreeChildren(Map<String, Object> node) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> children = (List<Map<String, Object>>) node.get("children");
        children.sort(this::compareTreeNodes);
        for (Map<String, Object> child : children) {
            sortTreeChildren(child);
        }
    }

    private int compareTreeNodes(Map<String, Object> left, Map<String, Object> right) {
        @SuppressWarnings("unchecked")
        Map<String, Object> leftReq = (Map<String, Object>) left.get("requirement");
        @SuppressWarnings("unchecked")
        Map<String, Object> rightReq = (Map<String, Object>) right.get("requirement");
        int leftOrder = leftReq.get("order_index") instanceof Number n ? n.intValue() : 0;
        int rightOrder = rightReq.get("order_index") instanceof Number n ? n.intValue() : 0;
        return Integer.compare(leftOrder, rightOrder);
    }

    private Map<String, Object> toMap(ManageRequirement req) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("req_id", req.getReqId());
        map.put("project_id", req.getProjectId());
        map.put("requirement_type", req.getRequirementType());
        map.put("status", req.getStatus());
        map.put("title", req.getTitle());
        map.put("description", req.getDescription());
        map.put("priority", req.getPriority());
        map.put("assignee", req.getAssignee());
        map.put("tags", JsonSupport.toStringList(req.getTags()));
        map.put("due_date", req.getDueDate());
        map.put("parent_id", req.getParentId());
        map.put("order_index", req.getOrderIndex());
        map.put("source_req_id", req.getSourceReqId());
        map.put("source_level", req.getSourceLevel());
        map.put("custom_fields", JsonSupport.toMap(req.getCustomFields()));
        map.put("baseline_id", req.getBaselineId());
        map.put("created_by", req.getCreatedBy());
        map.put("created_at", req.getCreatedAt());
        map.put("updated_by", req.getUpdatedBy());
        map.put("updated_at", req.getUpdatedAt());
        map.put("deleted", req.getDeleted());
        map.put("is_planned", req.getIsPlanned());
        map.put("test_case_links", listTestLinksInline(req.getReqId()));
        return map;
    }

    private List<Map<String, Object>> listTestLinksInline(String reqId) {
        return requirementTestLinkRepository.findByRequirementIdOrderByCreatedAtDesc(reqId).stream()
                .map(this::toLinkMap)
                .toList();
    }

    private Map<String, Object> toLinkMap(RequirementTestLink link) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("link_id", link.getLinkId());
        map.put("requirement_id", link.getRequirementId());
        map.put("test_case_id", link.getTestCaseId());
        map.put("link_type", link.getLinkType());
        map.put("created_at", link.getCreatedAt());
        return map;
    }
}
