// Converts a frequency description (like "Every other day" or "Monthly") into days between runs
export function getFrequencyDays(freq = "") {
  const text = freq.toLowerCase();
  if (text.includes("other day") || text.includes("2 day")) return 2;
  if (
    text.includes("24 hour") ||
    text.includes("every day") ||
    text.includes("daily")
  ) {
    return 1;
  }
  if (text.includes("biweekly") || text.includes("2 week")) return 14;
  if (text.includes("weekly") || text.includes("every week")) return 7;
  if (text.includes("month")) return 30;
  // Default to weekly when frequency text doesn't match a known pattern
  return 7;
}

// Returns positive days overdue, 0 if due today, or negative days if still ahead of schedule
export function getOverdueDays(
  completedTimestamp,
  frequency,
  nowMs = Date.now(),
) {
  const intervalDays = getFrequencyDays(frequency);
  const nextDueDate = new Date(completedTimestamp);
  nextDueDate.setDate(nextDueDate.getDate() + intervalDays);

  // Normalize both timestamps to local midnight so partial days don't skew due counts
  const msPerDay = 1000 * 60 * 60 * 24;
  const startOfToday = new Date(nowMs);
  startOfToday.setHours(0, 0, 0, 0);

  const startOfDueDay = new Date(nextDueDate);
  startOfDueDay.setHours(0, 0, 0, 0);

  return Math.floor((startOfToday - startOfDueDay) / msPerDay);
}
