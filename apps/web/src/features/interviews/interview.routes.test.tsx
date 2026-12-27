import { describe, expect, it } from 'vitest';
import {
  interviewLayoutRoutes,
  interviewRoutes,
  interviewStandaloneRoutes,
} from './interview.routes';

describe('interview routes', () => {
  it('exposes list, detail, evaluation and standalone room routes', () => {
    expect(interviewLayoutRoutes.map((route) => route.path)).toEqual([
      '/interviews',
      '/interviews/:id',
      '/interviews/:id/evaluation',
    ]);
    expect(interviewStandaloneRoutes.map((route) => route.path)).toEqual([
      '/interviews/:id/room',
    ]);
    expect(interviewRoutes).toHaveLength(4);
  });
});
