import React from 'react';

function TradeRowImpl({ trade, onClick }) {
  return (
    <>
      <span onClick={onClick}>{trade.tradeRef}</span>
      <span>{trade.symbol ?? trade.instrument}</span>
      <span>{trade.qty ?? trade.quantity}</span>
      <span>{trade.price}</span>
      <span>{trade.status}</span>
    </>
  );
}

function areEqual(prev, next) {
  const p = prev.trade || {};
  const n = next.trade || {};
  return (
    p.id === n.id &&
    p.status === n.status &&
    String(p.price) === String(n.price) &&
    prev.onClick === next.onClick
  );
}

export const TradeRow = React.memo(TradeRowImpl, areEqual);

export default TradeRow;
