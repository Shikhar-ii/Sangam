import React from 'react';
import Svg, { Circle, Defs, LinearGradient, Path, Stop } from 'react-native-svg';

/** Sangam mark: an S-shaped path crossed by a second path, meeting at a gold point. Mirrors assets/brand/mark.svg. */
export function Logo({ size = 96 }: { size?: number }) {
  return (
    <Svg width={size} height={size} viewBox="0 0 120 120" accessibilityLabel="Sangam logo" accessibilityRole="image">
      <Defs>
        <LinearGradient id="g" x1="0" y1="0" x2="1" y2="1"><Stop offset="0" stopColor="#C4B5FD" /><Stop offset="1" stopColor="#8B5CF6" /></LinearGradient>
        <LinearGradient id="g2" x1="0" y1="1" x2="1" y2="0"><Stop offset="0" stopColor="#6D28D9" /><Stop offset="1" stopColor="#EC4899" /></LinearGradient>
      </Defs>
      <Path d="M86 34 C72 18 34 22 34 44 C34 68 86 54 86 78 C86 100 46 102 32 86" fill="none" stroke="url(#g)" strokeWidth={11} strokeLinecap="round" />
      <Path d="M24 96 C56 100 54 24 96 28" fill="none" stroke="url(#g2)" strokeWidth={5} strokeLinecap="round" opacity={0.95} />
      <Circle cx={58} cy={62} r={6.5} fill="#D4AF37" />
    </Svg>
  );
}
