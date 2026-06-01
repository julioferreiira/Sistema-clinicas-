import { describe, expect, it } from "vitest";
import { formatCurrency } from "./format";

describe("formatCurrency", () => {
  it("formats BRL values", () => {
    expect(formatCurrency(1234.5)).toContain("1.234,50");
  });
});
