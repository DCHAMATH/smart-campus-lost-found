// Must match the Java enums in backend/.../model (Category, ItemStatus, ItemType)

export const CATEGORIES = [
  { value: 'PHONE', label: 'Phone', icon: '📱' },
  { value: 'LAPTOP', label: 'Laptop', icon: '💻' },
  { value: 'ELECTRONICS', label: 'Other electronics', icon: '🔌' },
  { value: 'WALLET', label: 'Wallet', icon: '👛' },
  { value: 'ID_CARD', label: 'ID card', icon: '🆔' },
  { value: 'KEYS', label: 'Keys', icon: '🔑' },
  { value: 'BAG', label: 'Bag', icon: '🎒' },
  { value: 'BOOK', label: 'Book', icon: '📚' },
  { value: 'CLOTHING', label: 'Clothing', icon: '🧥' },
  { value: 'OTHER', label: 'Other', icon: '📦' },
];

export const STATUSES = [
  { value: 'LOST', label: 'Lost' },
  { value: 'FOUND', label: 'Found' },
  { value: 'MATCHED', label: 'Matched' },
  { value: 'RETURNED', label: 'Returned' },
];

// Suggestions for the location field (users can still type anything)
export const CAMPUS_LOCATIONS = [
  'Main Library',
  'Student Canteen',
  'Lecture Hall A',
  'Lecture Hall B',
  'Computer Lab 3',
  'Sports Hall',
  'Main Entrance',
  'Parking Area',
  'Dormitory',
  'Bus Stop',
];

export function categoryLabel(value) {
  return CATEGORIES.find((c) => c.value === value)?.label ?? value;
}

export function categoryIcon(value) {
  return CATEGORIES.find((c) => c.value === value)?.icon ?? '📦';
}

export function statusLabel(value) {
  return STATUSES.find((s) => s.value === value)?.label ?? value;
}

/** "2026-12-08" -> "8 Dec 2026" */
export function formatDate(isoDate) {
  if (!isoDate) return '';
  return new Date(`${isoDate.slice(0, 10)}T00:00:00`).toLocaleDateString('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  });
}

/** Today's date as "YYYY-MM-DD" in the user's own time zone. */
export function todayIso() {
  const now = new Date();
  const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000);
  return local.toISOString().slice(0, 10);
}
