import React, { useCallback, useEffect, useLayoutEffect, useRef, useState } from 'react';

let lastPointerDown = { x: 0, y: 0 };

interface DragState {
  x: number;
  y: number;
  stretching: boolean;
}

const REST_DRAG: DragState = { x: 0, y: 0, stretching: false };

export interface DialogProps {
  open?: boolean;
  isOpen?: boolean;
  onClose: () => void;
  title: string;
  description?: string;
  children: React.ReactNode;
  maxWidth?: string;
}

export const Dialog: React.FC<DialogProps> = ({
  open,
  isOpen,
  onClose,
  title,
  description,
  children,
  maxWidth = '520px',
}) => {
  const isDialogOpen = open ?? isOpen ?? false;
  const dialogRef = useRef<HTMLDivElement>(null);
  const previouslyFocusedElement = useRef<HTMLElement | null>(null);
  const onCloseRef = useRef(onClose);
  onCloseRef.current = onClose;

  const [origin, setOrigin] = useState('50% 50%');
  const [drag, setDrag] = useState<DragState>(REST_DRAG);
  const pointerRef = useRef({
    active: false,
    startX: 0,
    startY: 0,
    lastX: 0,
    lastY: 0,
    startT: 0,
    lastT: 0,
    vx: 0,
    vy: 0,
  });

  useEffect(() => {
    const trackPointer = (event: PointerEvent) => {
      lastPointerDown = { x: event.clientX, y: event.clientY };
    };
    window.addEventListener('pointerdown', trackPointer, true);
    return () => window.removeEventListener('pointerdown', trackPointer, true);
  }, []);

  useLayoutEffect(() => {
    if (!isDialogOpen) return;
    setDrag(REST_DRAG);
    const element = dialogRef.current;
    const rect = element?.getBoundingClientRect();
    if (!rect || rect.width < 1 || rect.height < 1) {
      setOrigin('50% 50%');
      return;
    }
    const px = lastPointerDown.x || window.innerWidth / 2;
    const py = lastPointerDown.y || window.innerHeight / 2;
    const ox = Math.min(92, Math.max(8, ((px - rect.left) / rect.width) * 100));
    const oy = Math.min(92, Math.max(8, ((py - rect.top) / rect.height) * 100));
    setOrigin(`${ox.toFixed(1)}% ${oy.toFixed(1)}%`);
  }, [isDialogOpen]);

  useEffect(() => {
    if (!isDialogOpen) return;

    previouslyFocusedElement.current = document.activeElement as HTMLElement | null;

    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onCloseRef.current();
      }

      // Focus trap
      if (e.key === 'Tab' && dialogRef.current) {
        const focusable = dialogRef.current.querySelectorAll<HTMLElement>(
          'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])',
        );
        if (focusable.length > 0) {
          const first = focusable[0];
          const last = focusable[focusable.length - 1];
          if (e.shiftKey && document.activeElement === first) {
            e.preventDefault();
            last?.focus();
          } else if (!e.shiftKey && document.activeElement === last) {
            e.preventDefault();
            first?.focus();
          }
        }
      }
    };

    document.addEventListener('keydown', handleKeyDown);

    // Focus first interactive element inside dialog
    const timer = setTimeout(() => {
      const firstInput = dialogRef.current?.querySelector<HTMLElement>(
        'input, select, textarea, button',
      );
      firstInput?.focus();
    }, 50);

    return () => {
      clearTimeout(timer);
      document.removeEventListener('keydown', handleKeyDown);
      previouslyFocusedElement.current?.focus();
    };
  }, [isDialogOpen]);

  const handleDragStart = useCallback((e: React.PointerEvent<HTMLDivElement>) => {
    if ((e.target as HTMLElement).closest('button, a, input, select, textarea')) return;
    const now = performance.now();
    pointerRef.current = {
      active: true,
      startX: e.clientX,
      startY: e.clientY,
      lastX: e.clientX,
      lastY: e.clientY,
      startT: now,
      lastT: now,
      vx: 0,
      vy: 0,
    };
    try {
      e.currentTarget.setPointerCapture?.(e.pointerId);
    } catch {
      /* pointer capture is best-effort */
    }
    setDrag({ x: 0, y: 0, stretching: true });
  }, []);

  const handleDragMove = useCallback((e: React.PointerEvent<HTMLDivElement>) => {
    const pointer = pointerRef.current;
    if (!pointer.active) return;
    const now = performance.now();
    const dt = Math.max(1, now - pointer.lastT);
    pointer.vx = (e.clientX - pointer.lastX) / dt;
    pointer.vy = (e.clientY - pointer.lastY) / dt;
    pointer.lastX = e.clientX;
    pointer.lastY = e.clientY;
    pointer.lastT = now;
    const dx = e.clientX - pointer.startX;
    const rawDy = e.clientY - pointer.startY;
    // Rubber banding: pulling against the natural dismiss direction resists
    const dy = rawDy >= 0 ? rawDy : rawDy * 0.28;
    setDrag({ x: dx, y: dy, stretching: true });
  }, []);

  const handleDragEnd = useCallback(() => {
    const pointer = pointerRef.current;
    if (!pointer.active) return;
    pointer.active = false;
    const distance = Math.hypot(pointer.lastX - pointer.startX, pointer.lastY - pointer.startY);
    const elapsed = Math.max(1, performance.now() - pointer.startT);
    const speed = Math.max(Math.hypot(pointer.vx, pointer.vy), distance / elapsed);
    const dismissDirection = pointer.lastY >= pointer.startY || pointer.vy > 0.3;
    setDrag(REST_DRAG);
    if (dismissDirection && (distance > 90 || speed > 0.3)) {
      onCloseRef.current();
    }
  }, []);

  if (!isDialogOpen) return null;

  const dragScale = drag.stretching
    ? 1 + Math.min(Math.hypot(drag.x, drag.y), 140) / 1600
    : 1;
  const panelTransform = drag.stretching
    ? `translate3d(${drag.x}px, ${drag.y}px, 0) scale(${dragScale.toFixed(3)})`
    : undefined;

  return (
    <div
      data-testid="dialog-backdrop"
      className="dlg-backdrop"
      onClick={(e) => {
        if (e.target === e.currentTarget) {
          onClose();
        }
      }}
    >
      <div
        ref={dialogRef}
        role="dialog"
        aria-modal="true"
        aria-labelledby="dialog-title"
        aria-describedby={description ? 'dialog-description' : undefined}
        className="dlg-panel"
        style={{
          width: 'min(100%, ' + maxWidth + ')',
          maxHeight: '90vh',
          overflowY: 'auto',
          padding: '24px',
          transformOrigin: origin,
          transform: panelTransform,
          transition: drag.stretching ? 'none' : undefined,
        }}
      >
        <div
          className="dlg-head"
          onPointerDown={handleDragStart}
          onPointerMove={handleDragMove}
          onPointerUp={handleDragEnd}
          onPointerCancel={handleDragEnd}
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'flex-start',
            marginBottom: '16px',
          }}
        >
          <div>
            <h3
              id="dialog-title"
              style={{ fontSize: '20px', fontWeight: 600, color: 'var(--ink)' }}
            >
              {title}
            </h3>
            {description && (
              <p
                id="dialog-description"
                style={{ fontSize: '13px', color: 'var(--muted)', marginTop: '4px' }}
              >
                {description}
              </p>
            )}
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Đóng hộp thoại"
            className="dlg-close"
          >
            ✕
          </button>
        </div>

        <div>{children}</div>
      </div>
    </div>
  );
};

export interface ConfirmDialogProps {
  open: boolean;
  onClose: () => void;
  onConfirm: () => void;
  title: string;
  message: string;
  confirmLabel?: string;
  cancelLabel?: string;
  variant?: 'danger' | 'primary';
  isLoading?: boolean;
}

export const ConfirmDialog: React.FC<ConfirmDialogProps> = ({
  open,
  onClose,
  onConfirm,
  title,
  message,
  confirmLabel = 'Xác nhận',
  cancelLabel = 'Hủy bỏ',
  variant = 'danger',
  isLoading = false,
}) => {
  return (
    <Dialog open={open} onClose={onClose} title={title}>
      <p style={{ fontSize: '14px', color: 'var(--ink2)', marginBottom: '24px', lineHeight: 1.5 }}>
        {message}
      </p>
      <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '10px' }}>
        <button type="button" onClick={onClose} disabled={isLoading} className="btn sm">
          <span className="btn-label">{cancelLabel}</span>
        </button>
        <button
          type="button"
          onClick={onConfirm}
          disabled={isLoading}
          aria-busy={isLoading ? 'true' : undefined}
          className={`btn sm ${variant === 'danger' ? 'danger' : 'primary'} ${isLoading ? 'is-loading' : ''}`.trim()}
          style={
            variant === 'danger'
              ? { background: 'var(--red)', color: '#fff', borderColor: 'var(--red)' }
              : {}
          }
        >
          <span className="btn-label">{isLoading ? 'Đang xử lý...' : confirmLabel}</span>
          {isLoading && <span className="btn-spinner" aria-hidden="true" />}
        </button>
      </div>
    </Dialog>
  );
};
