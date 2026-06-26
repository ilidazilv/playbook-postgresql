package dev.ilidaz.playbook.postgresql.sorting.services;

import dev.ilidaz.playbook.base.common.annotations.FieldConfig;
import dev.ilidaz.playbook.base.global.enums.ErrorCodes;
import dev.ilidaz.playbook.base.global.exceptions.PlaybookBaseException;
import dev.ilidaz.playbook.base.sorting.annotations.OrderConfig;
import dev.ilidaz.playbook.base.sorting.enums.NullsOrder;
import dev.ilidaz.playbook.base.sorting.enums.SortDirection;
import dev.ilidaz.playbook.base.sorting.models.BaseOrder;
import dev.ilidaz.playbook.postgresql.global.services.SubtableService;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class BaseOrderService {
    @Inject
    SubtableService subtableService;

    public <O, E> List<Order> generateOrders(
            List<O> ordersList,
            CriteriaBuilder cb,
            From<E, ?> root,
            Map<String, From<?, ?>> subtables
    ) {
        if (ordersList == null) {
            return List.of();
        }

        List<Order> orders = new ArrayList<>();

        for (O orderItem : ordersList) {
            processOrderItem(orderItem, cb, root, subtables, "", orders);
        }

        return orders;
    }

    private <E> void processOrderItem(
            Object orderItem,
            CriteriaBuilder cb,
            From<E, ?> root,
            Map<String, From<?, ?>> subtables,
            String pathPrefix,
            List<Order> orders
    ) {
        for (Field field : orderItem.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                Object value = field.get(orderItem);
                if (value == null) {
                    continue;
                }

                FieldConfig fieldConfig = field.getAnnotation(FieldConfig.class);
                String fieldName = fieldConfig != null && fieldConfig.path() != null && !fieldConfig.path().isEmpty()
                        ? fieldConfig.path() : field.getName();
                String resolvedPath = pathPrefix.isEmpty() ? fieldName : pathPrefix + "." + fieldName;

                if (value instanceof BaseOrder baseOrder) {
                    if (baseOrder.getDirection() == null) {
                        continue;
                    }

                    Path<?> jpaPath = subtableService.getPath(root, subtables, resolvedPath, "");

                    Order order;
                    if (baseOrder.getNullsOrder() != null) {
                        HibernateCriteriaBuilder hcb = (HibernateCriteriaBuilder) cb;
                        boolean nullsFirst = baseOrder.getNullsOrder() == NullsOrder.NULLS_FIRST;
                        order = baseOrder.getDirection() == SortDirection.ASC
                                ? hcb.asc(jpaPath, nullsFirst)
                                : hcb.desc(jpaPath, nullsFirst);
                    } else {
                        order = baseOrder.getDirection() == SortDirection.ASC
                                ? cb.asc(jpaPath)
                                : cb.desc(jpaPath);
                    }

                    orders.add(order);
                } else if (value.getClass().isAnnotationPresent(OrderConfig.class)) {
                    processOrderItem(value, cb, root, subtables, resolvedPath, orders);
                }
            } catch (Exception e) {
                Log.error(ErrorCodes.QUERY_GENERATING_ERROR, e);
                throw new PlaybookBaseException(e.getMessage(), ErrorCodes.QUERY_GENERATING_ERROR);
            } finally {
                field.setAccessible(false);
            }
        }
    }
}
