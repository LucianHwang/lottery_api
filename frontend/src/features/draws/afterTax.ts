const TAX_FREE_LIMIT = 2_000_000
const HIGH_RATE_THRESHOLD = 300_000_000

/** 세금을 뗀 당첨금. 200만 원까지는 세금이 없고, 3억 원까지는 22%, 넘는 금액은 33%를 뗀다. */
export function afterTax(prize: number): number {
  if (prize <= TAX_FREE_LIMIT) return prize
  const tax = (Math.min(prize, HIGH_RATE_THRESHOLD) * 22 + Math.max(prize - HIGH_RATE_THRESHOLD, 0) * 33) / 100
  return Math.floor(prize - tax)
}
