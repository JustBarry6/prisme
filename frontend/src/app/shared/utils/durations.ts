const MINUTES_PER_HOUR = 60;
const HOURS_PER_DAY = 24;
/** Up to two days a duration reads better in hours ("36 h") than in days ("1,5 jours"). */
const DAYS_THRESHOLD_HOURS = 2 * HOURS_PER_DAY;

const ONE_DECIMAL = new Intl.NumberFormat('fr-FR', {
  minimumFractionDigits: 1,
  maximumFractionDigits: 1,
});

/** Formats a duration given in hours with the most readable unit, for example "< 1 min", "42 min", "5,5 h", "3,2 jours". */
export function formatHours(hours: number): string {
  const minutes = hours * MINUTES_PER_HOUR;
  if (minutes < 1) {
    return '< 1 min';
  }
  if (hours < 1) {
    return `${Math.round(minutes)} min`;
  }
  if (hours < DAYS_THRESHOLD_HOURS) {
    return `${ONE_DECIMAL.format(hours)} h`;
  }
  return `${ONE_DECIMAL.format(hours / HOURS_PER_DAY)} jours`;
}
