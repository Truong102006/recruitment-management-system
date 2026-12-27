import React, { useEffect, useState } from 'react';

const DIGITS = '0123456789'.split('');

export interface RollingNumberProps {
  value: number | string;
  className?: string;
  suffix?: string;
}

export const RollingNumber: React.FC<RollingNumberProps> = ({ value, className, suffix = '' }) => {
  const text = String(value);
  const hasDigits = /\d/.test(text);
  const [ready, setReady] = useState(!hasDigits);

  useEffect(() => {
    if (!hasDigits) {
      setReady(true);
      return;
    }
    setReady(false);
    const timer = setTimeout(() => setReady(true), 60);
    return () => clearTimeout(timer);
  }, [text, hasDigits]);

  if (!hasDigits) {
    return <span className={className}>{text}</span>;
  }

  const chars = [...text];
  return (
    <span className={`roll ${className ?? ''}`.trim()}>
      <span className="sr-only">{text}{suffix}</span>
      <span className="roll-visual" aria-hidden="true">
        {chars.map((ch, index) => {
          if (!/\d/.test(ch)) {
            return (
              <span key={index} className="roll-sep">
                {ch}
              </span>
            );
          }
          const digit = ready ? Number(ch) : 0;
          return (
            <span key={index} className="roll-slot">
              <span className="roll-strip" style={{ ['--d' as string]: digit }}>
                {DIGITS.map((d) => (
                  <span key={d}>{d}</span>
                ))}
              </span>
            </span>
          );
        })}
        {suffix && <span className="roll-sep">{suffix}</span>}
      </span>
    </span>
  );
};
