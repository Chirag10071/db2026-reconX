package com.dbtraining.reconx.repository;

import com.dbtraining.reconx.model.Counterparty;
import java.util.Optional;

public interface CounterpartyRepository {
    Optional<Counterparty> findById(Long id);
}
