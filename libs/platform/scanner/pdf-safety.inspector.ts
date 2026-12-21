import { createConnection } from 'node:net';

export type PdfInspectionVerdict = 'CLEAN' | 'MALFORMED' | 'ENCRYPTED' | 'MALWARE';

export interface ClamAvConfig {
  readonly host: string;
  readonly port: number;
  readonly timeoutMs?: number;
}

export interface PdfSafetyInspectorOptions {
  readonly maxBytes?: number;
  readonly clamav?: ClamAvConfig;
}

const DEFAULT_MAX_BYTES = 10_485_760;
const PDF_HEADER_PATTERN = /^%PDF-\d\.\d/;
const ENCRYPT_DICT_PATTERN = /\/Encrypt(?:\s|\/|<|\[)/;
const STRUCTURE_PATTERN = /\bendobj\b|\bstartxref\b|\btrailer\b|\/Root\b/;
const EICAR_SIGNATURE = 'X5O!P%@AP[4\\PZX54(P^)7CC)7}$EICAR-STANDARD-ANTIVIRUS-TEST-FILE!$H+H*';
const INSTREAM_CHUNK_BYTES = 65_536;

function scanWithClamAv(bytes: Uint8Array, config: ClamAvConfig): Promise<'CLEAN' | 'MALWARE'> {
  return new Promise((resolve, reject) => {
    const socket = createConnection({ host: config.host, port: config.port });
    const chunks: Buffer[] = [];
    let settled = false;

    const finish = (err?: Error, verdict?: 'CLEAN' | 'MALWARE') => {
      if (settled) return;
      settled = true;
      socket.destroy();
      if (err) reject(err);
      else resolve(verdict ?? 'CLEAN');
    };

    socket.setTimeout(config.timeoutMs ?? 5_000, () => {
      finish(new Error('ClamAV scan timed out'));
    });

    socket.on('error', () => {
      finish(new Error('ClamAV connection error'));
    });

    socket.on('data', (chunk: Buffer) => {
      chunks.push(chunk);
    });

    socket.on('end', () => {
      const response = Buffer.concat(chunks).toString('utf8').replace(/\0/g, '').trim();
      if (response.endsWith('OK')) finish(undefined, 'CLEAN');
      else if (response.includes('FOUND')) finish(undefined, 'MALWARE');
      else finish(new Error('Unexpected ClamAV scanner response'));
    });

    socket.on('connect', () => {
      socket.write('zINSTREAM\0');
      const header = Buffer.alloc(4);
      for (let offset = 0; offset < bytes.byteLength; offset += INSTREAM_CHUNK_BYTES) {
        const slice = bytes.subarray(offset, offset + INSTREAM_CHUNK_BYTES);
        header.writeUInt32BE(slice.byteLength, 0);
        socket.write(Buffer.from(header));
        socket.write(slice);
      }
      header.writeUInt32BE(0, 0);
      socket.write(header);
    });
  });
}

/**
 * Validates PDF header, structural markers, encryption state, and EICAR test signature,
 * with optional ClamAV INSTREAM scanning when configured.
 */
export class PdfSafetyInspector {
  private readonly maxBytes: number;
  private readonly clamav?: ClamAvConfig;

  constructor(options: PdfSafetyInspectorOptions = {}) {
    this.maxBytes = options.maxBytes ?? DEFAULT_MAX_BYTES;
    this.clamav = options.clamav;
  }

  async inspect(bytes: Uint8Array): Promise<PdfInspectionVerdict> {
    if (bytes.byteLength < 8 || bytes.byteLength > this.maxBytes) {
      return 'MALFORMED';
    }
    const text = Buffer.from(bytes).toString('latin1');
    if (!PDF_HEADER_PATTERN.test(text)) {
      return 'MALFORMED';
    }
    if (text.includes(EICAR_SIGNATURE)) {
      return 'MALWARE';
    }
    if (ENCRYPT_DICT_PATTERN.test(text)) {
      return 'ENCRYPTED';
    }
    const tail = text.slice(Math.max(0, text.length - 2048));
    if (!tail.includes('%%EOF') || !STRUCTURE_PATTERN.test(text)) {
      return 'MALFORMED';
    }
    if (this.clamav) {
      return scanWithClamAv(bytes, this.clamav);
    }
    return 'CLEAN';
  }
}
