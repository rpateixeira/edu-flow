package com.eduflow.infra.shared.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Small JPQL helper used by the repository adapters. Queries are written as a "where" clause and/or an
 * "order by" clause relative to the entity, e.g. {@code "child.id = ?1 order by recordDate desc"}.
 */
@Component
public class JpaQueries {
    @PersistenceContext
    private EntityManager entityManager;

    public <T> T find(Class<T> type, long id) {
        return entityManager.find(type, id);
    }

    public <T> T findForUpdate(Class<T> type, long id) {
        return entityManager.find(type, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public <T> List<T> list(Class<T> type, String query, Object... params) {
        return query(type, "from " + type.getSimpleName() + clause(query), params).getResultList();
    }

    public <T> T first(Class<T> type, String query, Object... params) {
        return query(type, "from " + type.getSimpleName() + clause(query), params)
                .setMaxResults(1).getResultStream().findFirst().orElse(null);
    }

    public long count(Class<?> type, String query, Object... params) {
        return query(Long.class, "select count(*) from " + type.getSimpleName() + clause(query), params)
                .getSingleResult();
    }

    public void persist(Object entity) {
        entityManager.persist(entity);
    }

    private <R> TypedQuery<R> query(Class<R> resultType, String jpql, Object... params) {
        TypedQuery<R> query = entityManager.createQuery(jpql, resultType);
        for (int i = 0; i < params.length; i++) {
            query.setParameter(i + 1, params[i]);
        }
        return query;
    }

    private static String clause(String query) {
        String trimmed = query.trim();
        return trimmed.toLowerCase().startsWith("order by") ? " " + trimmed : " where " + trimmed;
    }
}
