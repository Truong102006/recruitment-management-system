import { ConflictException } from '@nestjs/common';

const NO_SHOW_DELAY_MS = 30 * 60_000;
const TERMINAL_APPLICATIONS = new Set(['HIRED', 'REJECTED', 'WITHDRAWN']);

export interface AttendanceEvidence {
  participantRole: string;
  attendance: string;
  hasScorecard: boolean;
}

export function stateConflict(message: string): never {
  throw new ConflictException({ code: 'STATE_CONFLICT', message });
}

export function assertInterviewOpen(
  interview: { status: string; endAt: Date },
  applicationStatus: string,
  now: Date,
): void {
  if (interview.status !== 'CONFIRMED' || TERMINAL_APPLICATIONS.has(applicationStatus)) {
    stateConflict('Interview is closed for evaluation');
  }
  if (now < interview.endAt) stateConflict('The interview has not ended');
}

export function assertCanComplete(participants: readonly AttendanceEvidence[]): void {
  if (
    !participants.some(
      (person) => person.participantRole === 'CANDIDATE' && person.attendance === 'ATTENDED',
    )
  ) {
    stateConflict('The candidate must have attended');
  }
  if (participants.some((person) => person.attendance === 'UNKNOWN')) {
    stateConflict('Attendance is incomplete');
  }
  const attended = participants.filter(
    (person) => person.participantRole === 'INTERVIEWER' && person.attendance === 'ATTENDED',
  );
  if (!attended.length || attended.some((person) => !person.hasScorecard)) {
    stateConflict('An evaluation is required from every interviewer who attended');
  }
}

export function assertCanMarkNoShow(
  participants: readonly AttendanceEvidence[],
  endAt: Date,
  now: Date,
): void {
  if (now.getTime() - endAt.getTime() < NO_SHOW_DELAY_MS) {
    stateConflict('No-show is available 30 minutes after the interview ends');
  }
  const candidateAbsent = participants.some(
    (person) => person.participantRole === 'CANDIDATE' && person.attendance === 'ABSENT',
  );
  const interviewers = participants.filter((person) => person.participantRole === 'INTERVIEWER');
  if (
    !candidateAbsent &&
    !(interviewers.length && interviewers.every((person) => person.attendance === 'ABSENT'))
  ) {
    stateConflict('No-show requires the candidate or all interviewers to be absent');
  }
}
