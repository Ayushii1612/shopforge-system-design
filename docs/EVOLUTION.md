# Evolution Notes

## v1 (naive)

The initial prototype used a rule-based price calculator with raw `double` values and a long `if-else` chain for coupon logic. It allowed the following mistakes:

- pricing logic was spread across multiple conditional branches instead of a composable decorator chain,
- money was represented as floating point, creating rounding drift,
- coupons were string-coded and easy to break with new types,
- discount logic was not versioned or test-driven as a domain rule.

This was intentionally kept small to show how a naive design looks before the current value-object-based refactor.

## Problems Found

1. Oversell race under concurrency.
2. Duplicate charge on repeated payment attempts.
3. Rounding drift in `double` arithmetic.
4. Coupon types touching six files when adding a new rule.

## v2 (current)

The current design has a value object `Money`, typed identifiers, domain events, and explicit application/service boundaries. The pricing logic is designed to be extensible without modifying consumer code.

## v3 ideas

- move the event bus to Kafka with partitioning by `orderId`,
- split inventory into a dedicated service with a saga for reserve/pay/confirm,
- add a dedicated search service using OpenSearch or Elasticsearch.
