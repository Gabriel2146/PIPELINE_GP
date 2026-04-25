import { render, screen } from '@testing-library/react';
import App from './App';

jest.mock('@react-keycloak/web', () => ({
  useKeycloak: () => ({
    initialized: true,
    keycloak: {
      authenticated: true,
      tokenParsed: { preferred_username: 'tester' },
      login: jest.fn(),
      logout: jest.fn(),
    },
  }),
}));

test('renders authenticated welcome message', () => {
  render(<App />);
  expect(screen.getByText(/Bienvenido, tester/i)).toBeInTheDocument();
  expect(screen.getByRole('button', { name: /Cerrar sesión/i })).toBeInTheDocument();
});
