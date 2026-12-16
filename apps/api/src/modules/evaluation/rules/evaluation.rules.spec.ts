import { assertCanComplete, assertCanMarkNoShow } from './evaluation.rules';

const candidate = { participantRole: 'CANDIDATE', attendance: 'ATTENDED', hasScorecard: false };
const interviewer = { participantRole: 'INTERVIEWER', attendance: 'ATTENDED', hasScorecard: true };
const end = new Date('2026-12-15T03:00:00Z');

describe('Evaluation completion rules', () => {
  it("requires the candidate, known attendance, and all attended interviewers' scorecards", () => {
    expect(() => assertCanComplete([{ ...candidate, attendance: 'ABSENT' }, interviewer])).toThrow(
      'The candidate must have attended',
    );
    expect(() =>
      assertCanComplete([candidate, interviewer, { ...interviewer, attendance: 'UNKNOWN' }]),
    ).toThrow('Attendance is incomplete');
    expect(() => assertCanComplete([candidate, { ...interviewer, attendance: 'ABSENT' }])).toThrow(
      'An evaluation is required',
    );
    expect(() =>
      assertCanComplete([candidate, interviewer, { ...interviewer, hasScorecard: false }]),
    ).toThrow('An evaluation is required');
    expect(() =>
      assertCanComplete([
        candidate,
        interviewer,
        { ...interviewer, attendance: 'ABSENT', hasScorecard: false },
      ]),
    ).not.toThrow();
  });

  it('requires the full delay and an absent candidate or all absent interviewers', () => {
    const atBoundary = new Date(end.getTime() + 30 * 60_000);
    const absentCandidate = [{ ...candidate, attendance: 'ABSENT' }, interviewer];
    expect(() =>
      assertCanMarkNoShow(absentCandidate, end, new Date(atBoundary.getTime() - 1)),
    ).toThrow('30 minutes');
    expect(() => assertCanMarkNoShow(absentCandidate, end, atBoundary)).not.toThrow();
    expect(() =>
      assertCanMarkNoShow([candidate, { ...interviewer, attendance: 'ABSENT' }], end, atBoundary),
    ).not.toThrow();
    expect(() => assertCanMarkNoShow([candidate, interviewer], end, atBoundary)).toThrow(
      'to be absent',
    );
    expect(() => assertCanMarkNoShow([candidate], end, atBoundary)).toThrow('to be absent');
  });
});
