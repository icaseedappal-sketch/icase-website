import React, { useMemo, useRef, useState } from 'react';
import { MapPin, Navigation, Plus, Minus, X, Check } from 'lucide-react';
import {
  DEFAULT_PIN_CENTER,
  EDAPPAL_PIN_PRESETS,
  detectCurrentLocation,
  formatCoordinates,
  reverseGeocodeCoordinates
} from '../data/locationHelper';

const TILE_SIZE = 256;

function latLonToTileXY(lat, lon, zoom) {
  const n = Math.pow(2, zoom);
  const clampedLat = Math.max(-85.05112878, Math.min(85.05112878, Number(lat)));
  const latRad = (clampedLat * Math.PI) / 180;
  const x = ((Number(lon) + 180) / 360) * n;
  const y = ((1 - Math.log(Math.tan(latRad) + 1 / Math.cos(latRad)) / Math.PI) / 2) * n;
  return { x, y };
}

function tileXYToLatLon(x, y, zoom) {
  const n = Math.pow(2, zoom);
  const lon = (x / n) * 360 - 180;
  const latRad = Math.atan(Math.sinh(Math.PI * (1 - (2 * y) / n)));
  const lat = (latRad * 180) / Math.PI;
  return {
    latitude: Number(Math.max(-85, Math.min(85, lat)).toFixed(6)),
    longitude: Number(Math.max(-180, Math.min(180, lon)).toFixed(6))
  };
}

export default function LocationPinModal({
  isOpen,
  initialLatitude,
  initialLongitude,
  onClose,
  onConfirm
}) {
  const startLat = Number.isFinite(Number(initialLatitude))
    ? Number(initialLatitude)
    : DEFAULT_PIN_CENTER.latitude;
  const startLon = Number.isFinite(Number(initialLongitude))
    ? Number(initialLongitude)
    : DEFAULT_PIN_CENTER.longitude;

  const [pinLat, setPinLat] = useState(startLat);
  const [pinLon, setPinLon] = useState(startLon);
  const [zoom, setZoom] = useState(16);
  const [detecting, setDetecting] = useState(false);
  const [confirming, setConfirming] = useState(false);
  const [statusMsg, setStatusMsg] = useState('');
  const [statusErr, setStatusErr] = useState('');

  const viewportRef = useRef(null);
  const dragRef = useRef(null);

  const tiles = useMemo(() => {
    const { x: cx, y: cy } = latLonToTileXY(pinLat, pinLon, zoom);
    const n = Math.pow(2, zoom);
    const baseX = Math.floor(cx);
    const baseY = Math.floor(cy);
    const fracX = (cx - baseX) * TILE_SIZE;
    const fracY = (cy - baseY) * TILE_SIZE;
    const items = [];
    for (let dy = -1; dy <= 1; dy += 1) {
      for (let dx = -1; dx <= 1; dx += 1) {
        const ty = baseY + dy;
        if (ty < 0 || ty >= n) continue;
        const tx = (((baseX + dx) % n) + n) % n;
        items.push({
          key: `${zoom}-${tx}-${ty}`,
          url: `https://tile.openstreetmap.org/${zoom}/${tx}/${ty}.png`,
          offsetX: dx * TILE_SIZE - fracX,
          offsetY: dy * TILE_SIZE - fracY
        });
      }
    }
    return items;
  }, [pinLat, pinLon, zoom]);

  if (!isOpen) return null;

  function handlePointerDown(e) {
    if (detecting || confirming) return;
    e.currentTarget.setPointerCapture?.(e.pointerId);
    dragRef.current = {
      startX: e.clientX,
      startY: e.clientY,
      startTile: latLonToTileXY(pinLat, pinLon, zoom),
      moved: false
    };
  }

  function handlePointerMove(e) {
    const drag = dragRef.current;
    if (!drag) return;
    const dxPx = e.clientX - drag.startX;
    const dyPx = e.clientY - drag.startY;
    if (Math.hypot(dxPx, dyPx) > 4) drag.moved = true;
    const next = tileXYToLatLon(
      drag.startTile.x - dxPx / TILE_SIZE,
      drag.startTile.y - dyPx / TILE_SIZE,
      zoom
    );
    setPinLat(next.latitude);
    setPinLon(next.longitude);
  }

  function handlePointerUp(e) {
    const drag = dragRef.current;
    dragRef.current = null;
    if (!drag) return;
    if (!drag.moved && viewportRef.current) {
      const rect = viewportRef.current.getBoundingClientRect();
      const offsetX = e.clientX - (rect.left + rect.width / 2);
      const offsetY = e.clientY - (rect.top + rect.height / 2);
      const cur = latLonToTileXY(pinLat, pinLon, zoom);
      const next = tileXYToLatLon(cur.x + offsetX / TILE_SIZE, cur.y + offsetY / TILE_SIZE, zoom);
      setPinLat(next.latitude);
      setPinLon(next.longitude);
    }
  }

  async function handleDetectGpsInModal() {
    setDetecting(true);
    setStatusErr('');
    setStatusMsg('Detecting location...');
    try {
      const res = await detectCurrentLocation();
      setPinLat(res.latitude);
      setPinLon(res.longitude);
      setZoom(17);
      setStatusMsg(
        res.accuracyMeters
          ? `GPS locked (±${res.accuracyMeters}m). Drag map if needed, then confirm.`
          : 'GPS location centered. Drag map if needed, then confirm.'
      );
    } catch (err) {
      setStatusMsg('');
      setStatusErr(err.message || 'Could not detect GPS location.');
    } finally {
      setDetecting(false);
    }
  }

  async function handleConfirmPin() {
    setConfirming(true);
    setStatusErr('');
    setStatusMsg('Confirming pinned address...');
    try {
      const res = await reverseGeocodeCoordinates(pinLat, pinLon);
      onConfirm(res);
    } catch {
      onConfirm({
        latitude: pinLat,
        longitude: pinLon,
        coordsText: formatCoordinates(pinLat, pinLon),
        placeLabel: '',
        formattedAddress: `GPS Coordinates: ${formatCoordinates(pinLat, pinLon)}`,
        isGeocoded: false
      });
    } finally {
      setConfirming(false);
    }
  }

  return (
    <div
      className="overlay"
      onClick={onClose}
      role="dialog"
      aria-modal="true"
      aria-label="Pin Pickup Location"
    >
      <div className="modal" style={{ maxWidth: 520 }} onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <strong style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <MapPin size={17} /> Pin Exact Location on Map
          </strong>
          <button
            type="button"
            onClick={onClose}
            style={{
              border: 'none',
              background: 'rgba(255,255,255,0.16)',
              color: '#FFFFFF',
              width: 32,
              height: 32,
              borderRadius: 8,
              cursor: 'pointer',
              display: 'grid',
              placeItems: 'center'
            }}
            aria-label="Close Map Pin Picker"
          >
            <X size={16} />
          </button>
        </div>

        <div className="modal-body" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8, alignItems: 'center', justifyContent: 'space-between' }}>
            <button
              type="button"
              className="btn btn-sm"
              style={{ background: '#EAF2FF', color: '#0066CC', fontWeight: 700 }}
              disabled={detecting || confirming}
              onClick={handleDetectGpsInModal}
            >
              <Navigation size={14} />
              {detecting ? 'Detecting location...' : 'Center on My GPS'}
            </button>
            <span style={{ fontSize: 12, fontWeight: 800, color: '#0A1128' }}>
              Coordinates: {formatCoordinates(pinLat, pinLon)}
            </span>
          </div>

          <div
            ref={viewportRef}
            onPointerDown={handlePointerDown}
            onPointerMove={handlePointerMove}
            onPointerUp={handlePointerUp}
            onPointerCancel={() => {
              dragRef.current = null;
            }}
            style={{
              position: 'relative',
              width: '100%',
              height: 260,
              borderRadius: 14,
              overflow: 'hidden',
              border: '1.5px solid #CBD5E1',
              background:
                'radial-gradient(circle at center, #F1F5F9 0%, #E2E8F0 100%)',
              touchAction: 'none',
              cursor: 'grab',
              userSelect: 'none'
            }}
          >
            {tiles.map((t) => (
              <img
                key={t.key}
                src={t.url}
                alt=""
                draggable={false}
                style={{
                  position: 'absolute',
                  left: `calc(50% + ${t.offsetX}px)`,
                  top: `calc(50% + ${t.offsetY}px)`,
                  width: TILE_SIZE,
                  height: TILE_SIZE,
                  maxWidth: 'none',
                  pointerEvents: 'none'
                }}
              />
            ))}

            {/* Center Red Pin */}
            <div
              style={{
                position: 'absolute',
                left: '50%',
                top: '50%',
                transform: 'translate(-50%, -95%)',
                pointerEvents: 'none',
                filter: 'drop-shadow(0 4px 6px rgba(10,17,40,0.4))'
              }}
            >
              <MapPin size={34} fill="#E50914" color="#FFFFFF" strokeWidth={2} />
            </div>

            {/* Zoom Controls */}
            <div
              style={{
                position: 'absolute',
                right: 10,
                top: 10,
                display: 'flex',
                flexDirection: 'column',
                gap: 6
              }}
              onPointerDown={(e) => e.stopPropagation()}
            >
              <button
                type="button"
                aria-label="Zoom In"
                onClick={() => setZoom((z) => Math.min(18, z + 1))}
                style={{
                  width: 34,
                  height: 34,
                  borderRadius: 10,
                  border: '1px solid #CBD5E1',
                  background: '#FFFFFF',
                  color: '#0A1128',
                  display: 'grid',
                  placeItems: 'center',
                  cursor: 'pointer'
                }}
              >
                <Plus size={16} />
              </button>
              <button
                type="button"
                aria-label="Zoom Out"
                onClick={() => setZoom((z) => Math.max(12, z - 1))}
                style={{
                  width: 34,
                  height: 34,
                  borderRadius: 10,
                  border: '1px solid #CBD5E1',
                  background: '#FFFFFF',
                  color: '#0A1128',
                  display: 'grid',
                  placeItems: 'center',
                  cursor: 'pointer'
                }}
              >
                <Minus size={16} />
              </button>
            </div>

            <div
              style={{
                position: 'absolute',
                left: 8,
                bottom: 8,
                padding: '3px 8px',
                borderRadius: 6,
                background: 'rgba(255,255,255,0.9)',
                fontSize: 10,
                fontWeight: 700,
                color: '#334155',
                pointerEvents: 'none'
              }}
            >
              Drag or tap to place pin • © OpenStreetMap
            </div>
          </div>

          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
            {EDAPPAL_PIN_PRESETS.map((preset) => (
              <button
                key={preset.label}
                type="button"
                className="chip"
                style={{ fontSize: 11.5, padding: '5px 10px' }}
                onClick={() => {
                  setPinLat(preset.latitude);
                  setPinLon(preset.longitude);
                  setStatusErr('');
                  setStatusMsg(`Pin moved to ${preset.label}. Drag to fine-tune, then confirm.`);
                }}
              >
                {preset.label}
              </button>
            ))}
          </div>

          {statusMsg && (
            <div style={{ fontSize: 12, fontWeight: 700, color: '#0066CC' }}>{statusMsg}</div>
          )}
          {statusErr && (
            <div style={{ fontSize: 12, fontWeight: 700, color: '#E50914' }}>{statusErr}</div>
          )}

          <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end', flexWrap: 'wrap' }}>
            <button type="button" className="btn btn-outline btn-sm" onClick={onClose}>
              Cancel
            </button>
            <button
              type="button"
              className="btn btn-navy btn-sm"
              disabled={detecting || confirming}
              onClick={handleConfirmPin}
            >
              <Check size={15} />
              {confirming ? 'Confirming location...' : 'Confirm Pin Location'}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
