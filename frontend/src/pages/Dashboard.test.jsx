import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { ThemeProvider } from '@context/ThemeContext.jsx';
import { AuthContext } from '@context/AuthContext.jsx';
import Dashboard from './Dashboard.jsx';

const trades = [
  { id: 1, tradeRef: 'TRD-20260603-0001', symbol: 'SAP.DE', quantity: 100, price: 250, status: 'MATCHED' },
  { id: 2, tradeRef: 'TRD-20260603-0002', symbol: 'AAPL',   quantity: 50,  price: 251, status: 'UNMATCHED' },
];

function renderWithProviders(ui) {
  const user = { email: 'trader@db.com', role: 'TRADER' };
  return render(
    <AuthContext.Provider value={{ user, login: () => {}, logout: () => {} }}>
      <ThemeProvider>
        <MemoryRouter>{ui}</MemoryRouter>
      </ThemeProvider>
    </AuthContext.Provider>
  );
}

describe('<Dashboard />', () => {
  it('shows summary cards', () => {
    renderWithProviders(<Dashboard trades={trades} />);

    expect(screen.getByRole('heading', { name: /Portfolio value/i })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: /^Matched trades$/i })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: /^Unmatched trades$/i })).toBeInTheDocument();
    // 100*250 + 50*251 = 37550
    expect(screen.getByText(/37,550/)).toBeInTheDocument();
  });
});
