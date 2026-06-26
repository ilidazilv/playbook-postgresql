package dev.ilidaz.playbook.postgresql.filtering.adapters;

import dev.ilidaz.playbook.base.filtering.models.BigDecimalListFilters;
import dev.ilidaz.playbook.postgresql.filtering.interfaces.FilterAdapterInterface;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@ApplicationScoped
public class BigDecimalListFilterAdapter extends BaseListFilterAdapter<BigDecimalListFilters, BigDecimal> implements FilterAdapterInterface<BigDecimalListFilters, Collection<BigDecimal>> {
    @Override
    public List<Predicate> generatePredicates(BigDecimalListFilters filters, CriteriaBuilder cb, Path<Collection<BigDecimal>> path) {
        return new ArrayList<>(generateBasePredicates(filters, path, cb));
    }

    @Override
    public Class<BigDecimalListFilters> getFilterType() {
        return BigDecimalListFilters.class;
    }
}
