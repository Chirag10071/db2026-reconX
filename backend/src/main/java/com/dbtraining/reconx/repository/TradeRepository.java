package com.dbtraining.reconx.repository;

import com.dbtraining.reconx.model.TradeType;
import java.util.Optional;

public interface TradeRepository {
    Optional<TradeType> findByRef(String ref);
}
