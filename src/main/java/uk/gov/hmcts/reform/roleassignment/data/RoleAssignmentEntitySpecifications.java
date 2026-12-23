package uk.gov.hmcts.reform.roleassignment.data;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.apache.commons.collections.CollectionUtils;
import org.json.JSONObject;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class RoleAssignmentEntitySpecifications {

    private RoleAssignmentEntitySpecifications() {

    }

    /**
     * Boot 3 / Spring Data 3 treated {@code Specification.and(null)} as a no-op.
     * Spring Data 4 rejects null operands; keep the previous composition semantics.
     */
    public static Specification<RoleAssignmentEntity> and(
        Specification<RoleAssignmentEntity> left,
        Specification<RoleAssignmentEntity> right) {
        if (left == null) {
            return right;
        }
        if (right == null) {
            return left;
        }
        return left.and(right);
    }

    public static Specification<RoleAssignmentEntity> or(
        Specification<RoleAssignmentEntity> left,
        Specification<RoleAssignmentEntity> right) {
        if (left == null) {
            return right;
        }
        if (right == null) {
            return left;
        }
        return left.or(right);
    }

    public static Specification<RoleAssignmentEntity> searchByActorIds(List<String> actorIds) {
        if (actorIds == null || actorIds.isEmpty()) {
            // Boot 3 used Specification.not(null) as an unrestricted match; not(null) is rejected on Spring Data 4+.
            return Specification.unrestricted();
        }
        return (root, query, builder) -> builder.or(actorIds
                                                        .stream()
                                                        .map(value -> builder.equal(root.get("actorId"), value))
                                                        .toArray(Predicate[]::new));

    }

    public static Specification<RoleAssignmentEntity> searchByGrantType(List<String> grantTypes) {
        if (grantTypes == null || grantTypes.isEmpty()) {
            return null;
        }
        return (root, query, builder) -> builder.or(grantTypes
                                                        .stream()
                                                        .map(value -> builder.equal(root.get("grantType"), value))
                                                        .toArray(Predicate[]::new));

    }

    public static Specification<RoleAssignmentEntity> searchByValidDate(LocalDateTime date) {
        if (date == null) {
            return null;
        }
        return (root, query, builder) -> builder.and(
            builder.or(builder.lessThanOrEqualTo(root.get("beginTime"), date),root.get("beginTime").isNull()),
            builder.or(builder.greaterThanOrEqualTo(root.get("endTime"), date),root.get("endTime").isNull())

        );

    }

    public static Specification<RoleAssignmentEntity> searchByAttributes(Map<String, List<String>> attributes) {

        if (attributes == null || attributes.isEmpty()) {

            return null;
        }
        return (root, query, builder) -> builder.and(attributes.entrySet().stream()
                                                         .map(entry ->
                                                              builder.or(entry.getValue().stream().map(value -> {
                                                                  if (value == null) {
                                                                      return builder.isNull(builder.function(
                                                                         "jsonb_extract_path_text",
                                                                         String.class,
                                                                         root.<String>get("attributes"),
                                                                         builder.literal(entry.getKey())
                                                                      ));
                                                                  } else {
                                                                      return builder.or(builder.isTrue(builder.function(
                                                                         "contains_jsonb",
                                                                         Boolean.class,
                                                                         root.get("attributes"),
                                                                         builder.literal(
                                                                             new JSONObject().put(entry.getKey(), value)
                                                                                 .toString()))));
                                                                  }
                                                              }).toArray(Predicate[]::new)))
                                                         .toArray(Predicate[]::new));

    }

    public static Specification<RoleAssignmentEntity> searchByRoleType(List<String> roleTypes) {

        if (roleTypes == null || roleTypes.isEmpty()) {
            return null;
        }

        return (root, query, builder) -> builder.or(roleTypes
                                                        .stream()
                                                        .map(value -> builder.equal(root.get("roleType"), value))
                                                        .toArray(Predicate[]::new));

    }

    public static Specification<RoleAssignmentEntity> searchByRoleName(List<String> roleNames) {

        if (roleNames == null || roleNames.isEmpty()) {
            return null;
        }
        return (root, query, builder) -> builder.or(roleNames
                                                        .stream()
                                                        .map(value -> builder.equal(root.get("roleName"), value))
                                                        .toArray(Predicate[]::new));

    }


    public static Specification<RoleAssignmentEntity> searchByClassification(List<String> classifications) {

        if (classifications == null || classifications.isEmpty()) {
            return null;

        }
        return (root, query, builder) -> builder.or(classifications
                                                        .stream()
                                                        .map(value -> builder.equal(root.get("classification"), value))
                                                        .toArray(Predicate[]::new));

    }

    public static Specification<RoleAssignmentEntity> searchByRoleCategories(List<String> roleCategories) {
        if (roleCategories == null || roleCategories.isEmpty()) {
            return null;

        }
        return (root, query, builder) -> builder.or(roleCategories
                                                        .stream()
                                                        .map(value -> builder.equal(root.get("roleCategory"), value))
                                                        .toArray(Predicate[]::new));

    }

    public static Specification<RoleAssignmentEntity> searchByAuthorisations(List<String> authorisations) {

        if (CollectionUtils.isEmpty(authorisations)) {
            return null;

        }

        return (root, query, builder) -> {
            Predicate[] predicates = authorisations.stream()
                .map(element -> {
                    Expression<Integer> arrayPos = builder.function(
                        "array_position",
                        Integer.class,
                        root.get("authorisations"),
                        builder.literal(element)
                    );
                    return builder.greaterThan(arrayPos, builder.literal(0));
                })
                .toArray(Predicate[]::new);
            return builder.or(predicates);
        };
    }

    public static Specification<RoleAssignmentEntity> searchByHasAttributes(List<String> hasAttributes) {
        if (hasAttributes == null || hasAttributes.isEmpty()) {
            return null;

        }
        return (root, query, builder) -> builder.or(hasAttributes
                                                        .stream()
                                                        .map(value -> builder.isNotNull(builder.function(
                                                            "jsonb_extract_path_text",
                                                            Object.class,
                                                            root.<String>get("attributes"),
                                                            builder.literal(value)
                                                        )))
                                                        .toArray(Predicate[]::new));

    }

    public static Specification<RoleAssignmentEntity> searchByReadOnly(Boolean readOnly) {

        if (readOnly == null) {
            return null;

        }
        return (root, query, builder) -> builder.equal(root.get("readOnly"),readOnly);


    }


}
