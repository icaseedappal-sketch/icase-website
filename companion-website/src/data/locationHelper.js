export const DEFAULT_PIN_CENTER = {
  latitude: 10.78520,
  longitude: 76.00840,
  label: 'Edappal Town Square'
};

export const EDAPPAL_PIN_PRESETS = [
  { label: 'Edappal Town', latitude: 10.78520, longitude: 76.00840 },
  { label: 'Kuttippuram Rd', latitude: 10.78960, longitude: 76.01310 },
  { label: 'Ponnani Rd', latitude: 10.78240, longitude: 75.99980 },
  { label: 'Thrissur Rd', latitude: 10.77980, longitude: 76.01290 }
];

export function formatCoordinates(lat, lon) {
  const numLat = Number(lat);
  const numLon = Number(lon);
  if (!Number.isFinite(numLat) || !Number.isFinite(numLon)) return '';
  return `${numLat.toFixed(5)}, ${numLon.toFixed(5)}`;
}

export async function reverseGeocodeCoordinates(lat, lon) {
  const numLat = Number(lat);
  const numLon = Number(lon);
  const coordsText = formatCoordinates(numLat, numLon);
  const controller = typeof AbortController !== 'undefined' ? new AbortController() : null;
  const timer = controller ? setTimeout(() => controller.abort(), 6500) : null;

  try {
    const resp = await fetch(
      `https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=${encodeURIComponent(numLat)}&lon=${encodeURIComponent(numLon)}&zoom=18&addressdetails=1`,
      {
        headers: { Accept: 'application/json' },
        ...(controller ? { signal: controller.signal } : {})
      }
    );
    if (resp.ok) {
      const data = await resp.json();
      if (data && data.display_name) {
        return {
          latitude: numLat,
          longitude: numLon,
          coordsText,
          placeLabel: data.display_name,
          formattedAddress: `${data.display_name} (GPS: ${coordsText})`,
          isGeocoded: true
        };
      }
    }
  } catch {
    // Fall back to formatted coordinates without fabricating any address text
  } finally {
    if (timer) clearTimeout(timer);
  }

  return {
    latitude: numLat,
    longitude: numLon,
    coordsText,
    placeLabel: '',
    formattedAddress: `GPS Coordinates: ${coordsText}`,
    isGeocoded: false
  };
}

export function detectCurrentLocation() {
  return new Promise((resolve, reject) => {
    if (typeof navigator === 'undefined' || !navigator.geolocation) {
      reject(new Error('GPS / Geolocation is not supported in this browser.'));
      return;
    }

    navigator.geolocation.getCurrentPosition(
      async (position) => {
        const lat = position.coords.latitude;
        const lon = position.coords.longitude;
        const accuracyMeters = Number.isFinite(position.coords.accuracy)
          ? Math.round(position.coords.accuracy)
          : null;

        const geocoded = await reverseGeocodeCoordinates(lat, lon);
        resolve({
          ...geocoded,
          accuracyMeters
        });
      },
      (err) => {
        if (err.code === 1) {
          reject(
            new Error(
              'Location permission denied. Please allow location access, use Pin on Map, or enter your address manually.'
            )
          );
        } else if (err.code === 2) {
          reject(
            new Error(
              'Live GPS location unavailable right now. Please use Pin on Map or enter your address manually.'
            )
          );
        } else {
          reject(
            new Error(
              'Location detection timed out. Please retry, use Pin on Map, or enter your address manually.'
            )
          );
        }
      },
      { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
    );
  });
}
