package dev.ilidaz.playbook.postgresql.filtering.adapters;

import dev.ilidaz.playbook.base.filtering.models.BigDecimalFilters;
import dev.ilidaz.playbook.postgresql.filtering.interfaces.FilterAdapterInterface;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;

@ApplicationScoped
public class BigDecimalFilterAdapter extends NumberFilterAdapter<BigDecimal, BigDecimalFilters> implements FilterAdapterInterface<BigDecimalFilters, BigDecimal> {
}
