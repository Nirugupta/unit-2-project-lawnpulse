import { describe, expect, test } from "@jest/globals";
import { getFrequencyDays, getOverdueDays } from "./scheduleUtils.js";

const DAY_MS = 24 * 60 * 60 * 1000;

describe("scheduleUtils", () => {
  test("maps common frequencies to expected day intervals", () => {
    expect(getFrequencyDays("Every 24 hours")).toBe(1);
    expect(getFrequencyDays("Every other day")).toBe(2);
    expect(getFrequencyDays("Weekly")).toBe(7);
    expect(getFrequencyDays("Biweekly")).toBe(14);
    expect(getFrequencyDays("Monthly")).toBe(30);
    expect(getFrequencyDays("Unknown")).toBe(7);
  });

  test("returns negative days when task is still up to date", () => {
    const now = new Date("2026-12-14T12:00:00").getTime();
    const completedToday = new Date("2026-12-14T08:00:00").getTime();

    // Weekly task due Dec 21 -> 7 days in the future
    expect(getOverdueDays(completedToday, "Weekly", now)).toBe(-7);
  });

  test("returns 0 when due today, 1 when 1 day overdue, and N when overdue by N days", () => {
    const now = new Date("2026-12-14T12:00:00").getTime();
    const startOfToday = new Date("2026-12-14T00:00:00").getTime();

    // Weekly (7-day) routine:
    // Completed 7 days before today -> due today (0)
    expect(getOverdueDays(startOfToday - 7 * DAY_MS, "Weekly", now)).toBe(0);
    // Completed 8 days before today -> 1 day overdue (1)
    expect(getOverdueDays(startOfToday - 8 * DAY_MS, "Weekly", now)).toBe(1);
    // Completed 10 days before today -> 3 days overdue (3)
    expect(getOverdueDays(startOfToday - 10 * DAY_MS, "Weekly", now)).toBe(3);
  });
});
