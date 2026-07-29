package com.dbtraining.reconx.service;

import com.dbtraining.reconx.model.*;
import com.dbtraining.reconx.repository.CounterpartyRepository;
import com.dbtraining.reconx.repository.TradeRepository;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class TradeLookupService {

    private final TradeRepository tradeRepo;
    private final CounterpartyRepository cpRepo;

    public TradeLookupService(TradeRepository tradeRepo, CounterpartyRepository cpRepo) {
        this.tradeRepo = tradeRepo;
        this.cpRepo = cpRepo;
    }

    public Counterparty counterpartyForTradeRef(String tradeRef) {
        return tradeRepo.findByRef(tradeRef)
                .map(t -> switch (t) {
                    case EquityTrade e -> e.counterpartyId();
                    case FXTrade fx -> fx.counterpartyId();
                    case BondTrade b -> b.counterpartyId();
                    case DerivativeTrade d -> d.counterpartyId();
                })
                .flatMap(cpRepo::findById)
                .orElseThrow(() -> new NoSuchElementException(
                        "No counterparty resolvable for trade " + tradeRef));
    }
}
