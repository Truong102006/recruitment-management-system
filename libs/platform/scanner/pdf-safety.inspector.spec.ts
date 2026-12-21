import { createServer } from 'node:net';
import { PdfSafetyInspector } from './pdf-safety.inspector';

const VALID_PDF = Buffer.from(
  '%PDF-1.4\n1 0 obj\n<< /Type /Catalog >>\nendobj\ntrailer\n<< /Root 1 0 R >>\n%%EOF\n',
  'latin1',
);

describe('PdfSafetyInspector', () => {
  const inspector = new PdfSafetyInspector();

  it('accepts a valid minimal PDF', async () => {
    expect(await inspector.inspect(VALID_PDF)).toBe('CLEAN');
  });

  it('rejects empty, oversized, non-PDF, truncated, and structureless files as MALFORMED', async () => {
    expect(await inspector.inspect(Buffer.alloc(0))).toBe('MALFORMED');
    expect(await inspector.inspect(Buffer.alloc(10_485_761))).toBe('MALFORMED');
    expect(await inspector.inspect(Buffer.from('not a pdf document'))).toBe('MALFORMED');
    expect(await inspector.inspect(Buffer.from('%PDF-1.4\n1 0 obj\nendobj\n'))).toBe('MALFORMED');
    expect(await inspector.inspect(Buffer.from('%PDF-1.4\nhello world\n%%EOF'))).toBe('MALFORMED');
  });

  it('detects encrypted PDFs', async () => {
    const encrypted = Buffer.from(
      '%PDF-1.7\n1 0 obj\n<< /Encrypt 2 0 R >>\nendobj\n%%EOF\n',
      'latin1',
    );
    expect(await inspector.inspect(encrypted)).toBe('ENCRYPTED');
  });

  it('detects EICAR malware test signature', async () => {
    const eicar = 'X5O!P%@AP[4\\PZX54(P^)7CC)7}$EICAR-STANDARD-ANTIVIRUS-TEST-FILE!$H+H*';
    const infected = Buffer.from(`%PDF-1.4\n1 0 obj\n(${eicar})\nendobj\n%%EOF\n`, 'latin1');
    expect(await inspector.inspect(infected)).toBe('MALWARE');
  });

  it('delegates to ClamAV INSTREAM when configured', async () => {
    const runWithReply = async (reply: string) => {
      const server = createServer((socket) => {
        socket.on('data', () => {
          // Wait until client finishes stream (trailing zero-length chunk)
        });
        setTimeout(() => socket.end(reply), 20);
      });
      await new Promise<void>((resolve) => server.listen(0, '127.0.0.1', resolve));
      const address = server.address();
      if (!address || typeof address === 'string') throw new Error('Expected TCP port');
      const clamInspector = new PdfSafetyInspector({
        clamav: { host: '127.0.0.1', port: address.port, timeoutMs: 2_000 },
      });
      try {
        return await clamInspector.inspect(VALID_PDF);
      } finally {
        await new Promise<void>((resolve) => server.close(() => resolve()));
      }
    };

    expect(await runWithReply('stream: OK\0')).toBe('CLEAN');
    expect(await runWithReply('stream: Eicar-Test-Signature FOUND\0')).toBe('MALWARE');
    await expect(runWithReply('stream: ERROR\0')).rejects.toThrow();
  });

  it('throws on unreachable ClamAV daemon so caller keeps file quarantined', async () => {
    const server = createServer();
    await new Promise<void>((resolve) => server.listen(0, '127.0.0.1', resolve));
    const address = server.address();
    if (!address || typeof address === 'string') throw new Error('Expected TCP port');
    const closedPort = address.port;
    await new Promise<void>((resolve) => server.close(() => resolve()));

    const clamInspector = new PdfSafetyInspector({
      clamav: { host: '127.0.0.1', port: closedPort, timeoutMs: 1_000 },
    });
    await expect(clamInspector.inspect(VALID_PDF)).rejects.toThrow();
  });
});
