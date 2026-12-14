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
  return 7;
}

export function getOverdueDays(
  completedTimestamp,
  frequency,
  nowMs = Date.now(),
) {
  const intervalDays = getFrequencyDays(frequency);
  const nextDueDate = new Date(completedTimestamp);
  nextDueDate.setDate(nextDueDate.getDate() + intervalDays);

  const msPerDay = 1000 * 60 * 60 * 24;
  const startOfToday = new Date(nowMs);
  startOfToday.setHours(0, 0, 0, 0);

  const startOfDueDay = new Date(nextDueDate);
  startOfDueDay.setHours(0, 0, 0, 0);

  return Math.floor((startOfToday - startOfDueDay) / msPerDay);
}
