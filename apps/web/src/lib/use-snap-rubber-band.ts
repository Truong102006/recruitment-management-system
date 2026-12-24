import { useEffect, type RefObject } from 'react';

export function useSnapRubberBand<T extends HTMLElement>(ref: RefObject<T | null>): void {
  useEffect(() => {
    const el = ref.current;
    if (!el) return;

    let active = false;
    let pointerId = -1;
    let startX = 0;
    let startLeft = 0;
    let lastX = 0;
    let lastT = 0;
    let vx = 0;
    let moved = false;
    let suppressClick = false;

    const onDown = (e: PointerEvent) => {
      if (e.pointerType === 'touch') return;
      if ((e.target as HTMLElement).closest('button, a, input, select, textarea')) return;
      active = true;
      moved = false;
      pointerId = e.pointerId;
      startX = e.clientX;
      lastX = e.clientX;
      startLeft = el.scrollLeft;
      lastT = performance.now();
      vx = 0;
    };

    const onMove = (e: PointerEvent) => {
      if (!active || e.pointerId !== pointerId) return;
      const dx = e.clientX - startX;
      if (!moved && Math.abs(dx) < 6) return;
      if (!moved) {
        moved = true;
        el.classList.add('rb-dragging');
        try {
          el.setPointerCapture(pointerId);
        } catch {
          /* noop */
        }
      }
      e.preventDefault();
      const now = performance.now();
      const dt = Math.max(1, now - lastT);
      vx = (e.clientX - lastX) / dt;
      lastX = e.clientX;
      lastT = now;

      const max = Math.max(0, el.scrollWidth - el.clientWidth);
      let next = startLeft - dx;
      let overscroll = 0;
      if (next < 0) {
        overscroll = next;
        next = 0;
      } else if (next > max) {
        overscroll = next - max;
        next = max;
      }
      el.scrollLeft = next;

      // Rubber banding: the further you pull past the edge, the harder it resists.
      const band = overscroll === 0 ? 0 : Math.sign(overscroll) * Math.min(34, Math.abs(overscroll) * 0.34);
      el.style.transform = band
        ? `translateX(${band.toFixed(1)}px) scaleX(${(1 + Math.min(Math.abs(band), 34) / 900).toFixed(3)})`
        : '';
    };

    const finish = (e: PointerEvent) => {
      if (!active || e.pointerId !== pointerId) return;
      active = false;
      el.classList.remove('rb-dragging');
      const wasMoved = moved;
      moved = false;
      el.style.transform = '';
      if (!wasMoved) return;

      suppressClick = true;
      window.setTimeout(() => {
        suppressClick = false;
      }, 0);

      const cols = Array.from(el.children) as HTMLElement[];
      const max = Math.max(0, el.scrollWidth - el.clientWidth);
      const snapTargets = cols.map((child) =>
        Math.min(max, Math.max(0, child.offsetLeft - el.offsetLeft)),
      );
      if (snapTargets.length === 0) return;

      // Fling: a quick flick advances at least one card even if the drag was short.
      const fling = Math.max(-460, Math.min(460, vx * 280));
      const desired = el.scrollLeft + fling;
      let nearest = 0;
      let best = Infinity;
      snapTargets.forEach((target, index) => {
        const distance = Math.abs(target - desired);
        if (distance < best) {
          best = distance;
          nearest = index;
        }
      });
      el.scrollTo({ left: snapTargets[nearest] ?? 0, behavior: 'smooth' });
    };

    const onClickCapture = (e: MouseEvent) => {
      if (!suppressClick) return;
      suppressClick = false;
      e.preventDefault();
      e.stopPropagation();
    };

    el.addEventListener('pointerdown', onDown);
    window.addEventListener('pointermove', onMove, { passive: false });
    window.addEventListener('pointerup', finish);
    window.addEventListener('pointercancel', finish);
    el.addEventListener('click', onClickCapture, true);

    return () => {
      el.removeEventListener('pointerdown', onDown);
      window.removeEventListener('pointermove', onMove);
      window.removeEventListener('pointerup', finish);
      window.removeEventListener('pointercancel', finish);
      el.removeEventListener('click', onClickCapture, true);
      el.classList.remove('rb-dragging');
      el.style.transform = '';
    };
  }, [ref]);
}
