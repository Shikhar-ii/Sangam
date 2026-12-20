import { fireEvent, render } from '@testing-library/react-native';
import React from 'react';
import { Button } from '@/components/Button';
import { ThemeProvider } from '@/theme/ThemeProvider';

it('calls onPress and is announced as a button', () => {
  const onPress = jest.fn();
  const { getByRole } = render(<ThemeProvider><Button label="Get started" onPress={onPress} /></ThemeProvider>);
  fireEvent.press(getByRole('button', { name: 'Get started' }));
  expect(onPress).toHaveBeenCalledTimes(1);
});

it('does not fire while loading', () => {
  const onPress = jest.fn();
  const { getByRole } = render(<ThemeProvider><Button label="Go" loading onPress={onPress} /></ThemeProvider>);
  fireEvent.press(getByRole('button', { name: 'Go' }));
  expect(onPress).not.toHaveBeenCalled();
});
