# CTM Comparison Site Backend — Test Cases

Comprehensive review-ready test cases for the comparison-site backend covering quote generation & pricing (DefaultPricingEngine), ranking & scoring (Default vs Experimental), error handling & validation (GlobalExceptionHandler), and feature flags & admin endpoints. Both BDD Gherkin and traditional tabular forms are provided. Boundary tests are present on BOTH sides of every age/mileage/car-value/claims threshold.

## Scope & Traceability

| ID | Type | Reference | Description |
|---|---|---|---|
| AC-Q-001 | AC | `QuoteApiController.getQuotes` | POST `/api/quotes` with valid body returns 200 + ranked `QuoteResultDto` |
| AC-Q-002 | AC | `QuoteRequestDto` | Required fields: driverAge, carValue, postcode, annualMileage, claimsInLastFiveYears, coverLevel |
| AC-Q-003 | AC | `QuoteRequestDto` | Validation bounds: driverAge 17–99, carValue 500–200000, mileage 0–100000, claims 0–10 |
| AC-Q-004 | AC | `QuoteRequestDto` | postcode matches UK pattern; coverLevel ∈ {third_party, tp_fire_theft, comprehensive} |
| AC-Q-005 | AC | `QuoteApiController` | Response includes `quoteId`, `totalResults`, `sortedBy="score"`, ranked `results[]` |
| BR-PRICE-AGE | BR | `DefaultPricingEngine.calculateAgeFactor` | Age <21→2.0, 21–24→1.5, 25–29→1.1, 30–65→1.0, 66–75→1.3, >75→1.6 |
| BR-PRICE-MILE | BR | `DefaultPricingEngine.calculateMileageFactor` | ≤5000→0.8, 5001–8000→0.9, 8001–12000→1.0, 12001–20000→1.15, 20001–30000→1.3, >30000→1.5 |
| BR-PRICE-VAL | BR | `DefaultPricingEngine.calculateCarValueFactor` | <5000→0.8, 5000–14999→1.0, 15000–29999→1.2, 30000–49999→1.4, ≥50000→1.6 |
| BR-PRICE-CLAIM | BR | `DefaultPricingEngine.calculateClaimsFactor` | factor = 1.0 + claims × 0.2 (linear) |
| BR-PRICE-MONTHLY | BR | `DefaultPricingEngine` line 54 | monthly = round(annual / 12 × 1.05 × 100) / 100 |
| BR-PRICE-NOISE | BR | `DefaultPricingEngine` line 50–52 | Deterministic seeded noise (`provider.id × 1000 + driverAge`); ±2% envelope |
| BR-PRICE-COVER | BR | `DefaultPricingEngine.getCoverMultiplier` | Provider excluded if it does not offer requested cover level |
| AC-R-001 | AC | `AbstractRankingService.rank` | Sorts `QuoteResult` list by `score` descending |
| AC-R-002 | AC | `AbstractRankingService.rank` | Cheapest annual price gets `isBestPrice=true` |
| AC-R-003 | AC | `AbstractRankingService.rank` | Top of the sorted list gets `isRecommended=true` |
| BR-RANK-DEF | BR | `DefaultRankingService` + `RankingConfig` | score = 0.5×normPrice + 0.3×normRating + 0.2×featureScore |
| BR-RANK-EXP | BR | `ExperimentalRankingService.calculateScore` | score = 0.3×normPrice + 0.35×normRating + 0.15×featureScore + 0.2×normValue |
| BR-RANK-NORM | BR | `AbstractRankingService.rank` | normPrice and normRating ∈ [0,1]; featureScore = min(features.length/8, 1) |
| BR-RANK-EMPTY | BR | `AbstractRankingService.rank` line 23 | Empty list returns empty list (no NPE) |
| BR-RANK-RANGE | BR | `AbstractRankingService.rank` line 28/33 | Zero range defaults to 1 (no division-by-zero) |
| AC-E-001 | AC | `GlobalExceptionHandler.handleValidationErrors` | `MethodArgumentNotValidException` → 400 with `error`, `details` (map), `timestamp` |
| AC-E-002 | AC | `GlobalExceptionHandler.handleConstraintViolation` | `ConstraintViolationException` → 400 with `error`, `details`, `timestamp` |
| AC-E-003 | AC | `GlobalExceptionHandler.handleGenericException` | Generic `Exception` → 500 with `error`, generic message, `timestamp`, no stack trace |
| AC-E-004 | AC | `GlobalExceptionHandler` annotation | Scoped to `com.compare.controller.api` (web/Thymeleaf errors handled elsewhere) |
| AC-F-001 | AC | `application.yml` `feature.experimental-ranking` (default `false`) | Default ranking is used |
| AC-F-002 | AC | `QuoteService.getQuotes` | When flag flips to `true`, experimental ranking is selected |
| AC-F-003 | AC | `application.yml` `feature.map-enabled` (default `true`) | Map endpoints serve normally |
| AC-F-004 | AC | `MapApiController` | When `map-enabled=false`, `/api/map/providers` and `/api/map/geocode` return 404 |
| AC-F-005 | AC | `HealthController` | `GET /api/health` returns 200 with `status=UP`, `timestamp`, `version` |
| AC-F-006 | AC | `AdminController` | `POST /admin/toggle-ranking` and `/admin/toggle-map` flip flags and redirect |
| BR-SEC-ADMIN | BR | BACKLOG.md item 16 (open) | Admin endpoints currently unprotected — expected: require authorization |
| BR-SEC-ERR | BR | `GlobalExceptionHandler` | Error responses must NOT leak stack traces, internal package names, SQL, or env details |

## Coverage Matrix

| Functional sub-area | Positive | Negative | Boundary | Exception | Security | Total |
|---|---:|---:|---:|---:|---:|---:|
| Quote endpoint (TC-QUOTE-NNN) | 2 | 5 | 16 | 2 | 2 | 27 |
| Pricing engine (TC-PRICING-NNN) | 2 | 2 | 37 | 1 | 1 | 43 |
| Ranking & scoring (TC-RANK-NNN) | 6 | 3 | 5 | 1 | 1 | 16 |
| Error handling (TC-ERR-NNN) | 2 | 5 | 2 | 1 | 3 | 13 |
| Feature flags & admin (TC-FLAG-NNN) | 8 | 2 | 2 | 1 | 3 | 16 |
| **Totals** | **20** | **17** | **62** | **6** | **10** | **115** |

## BDD Scenarios

```gherkin
@quote @regression
Feature: Quote endpoint — request validation, dispatch, response shape (AC-Q-001..AC-Q-005)

  Background:
    Given the comparison-site backend is running
    And feature flag "experimental-ranking" is "false"
    And feature flag "map-enabled" is "true"
    And the seeded provider catalogue contains 8 providers
    And a baseline valid QuoteRequest is:
      | driverAge | carValue | postcode | annualMileage | claimsInLastFiveYears | coverLevel    |
      | 35        | 15000    | SW1A 1AA | 10000         | 0                     | comprehensive |

  @positive @smoke
  Scenario: Happy-path quote returns ranked non-empty list
    # Validates: AC-Q-001, AC-Q-005
    Given the baseline QuoteRequest
    When the client POSTs the request to "/api/quotes"
    Then the response status is 200
    And the JSON body has fields "quoteId", "totalResults", "sortedBy", "results"
    And "sortedBy" equals "score"
    And "results" is a non-empty array
    And every item in "results" has a positive "annualPrice" and "monthlyPrice"

  @positive @regression
  Scenario: Cover level "third_party" only returns providers offering that cover
    # Validates: AC-Q-001, BR-PRICE-COVER
    Given the baseline QuoteRequest with "coverLevel" = "third_party"
    When the client POSTs the request to "/api/quotes"
    Then the response status is 200
    And every item in "results" has "coverLevel" = "third_party"
    And "results.length" is less than or equal to 8

  @negative @smoke
  Scenario Outline: Missing or blank required string field returns 400
    # Validates: AC-Q-002
    Given the baseline QuoteRequest with "<field>" set to "<value>"
    When the client POSTs the request to "/api/quotes"
    Then the response status is 400
    And the response body has key "details.<field>"
    And the response body has key "timestamp"
    And the response body does not contain "at com.compare"

    Examples:
      | field      | value |
      | postcode   |       |
      | coverLevel |       |

  @negative @regression
  Scenario Outline: Invalid pattern for string fields returns 400
    # Validates: AC-Q-004
    Given the baseline QuoteRequest with "<field>" set to "<value>"
    When the client POSTs the request to "/api/quotes"
    Then the response status is 400
    And the response body has key "details.<field>"

    Examples:
      | field      | value         |
      | postcode   | NOT-A-CODE    |
      | coverLevel | full_protect  |

  @negative @regression
  Scenario: Empty providers list yields empty results envelope (no error)
    # Validates: AC-R-EMPTY (defensive)
    Given the seeded provider catalogue is empty
    And the baseline QuoteRequest
    When the client POSTs the request to "/api/quotes"
    Then the response status is 200
    And "totalResults" equals 0
    And "results" is an empty array

  @boundary @regression
  Scenario Outline: Numeric field boundaries — valid edges
    # Validates: AC-Q-003
    Given the baseline QuoteRequest with "<field>" = <value>
    When the client POSTs the request to "/api/quotes"
    Then the response status is 200

    Examples:
      | field                   | value  |
      | driverAge               | 17     |
      | driverAge               | 99     |
      | carValue                | 500    |
      | carValue                | 200000 |
      | annualMileage           | 0      |
      | annualMileage           | 100000 |
      | claimsInLastFiveYears   | 0      |
      | claimsInLastFiveYears   | 10     |

  @boundary @regression
  Scenario Outline: Numeric field boundaries — invalid edges (just outside) return 400
    # Validates: AC-Q-003
    Given the baseline QuoteRequest with "<field>" = <value>
    When the client POSTs the request to "/api/quotes"
    Then the response status is 400
    And the response body has key "details.<field>"

    Examples:
      | field                   | value   |
      | driverAge               | 16      |
      | driverAge               | 100     |
      | carValue                | 499     |
      | carValue                | 200001  |
      | annualMileage           | -1      |
      | annualMileage           | 100001  |
      | claimsInLastFiveYears   | -1      |
      | claimsInLastFiveYears   | 11      |

  @exception @regression
  Scenario Outline: Out-of-range driverAge is rejected at validation, never reaches pricing engine
    # Validates: AC-E-001
    Given the baseline QuoteRequest with "driverAge" = <age>
    When the client POSTs the request to "/api/quotes"
    Then the response status is 400
    And the response body does not contain "DefaultPricingEngine"

    Examples:
      | age |
      | 0   |
      | 200 |

  @security @regression
  Scenario: XSS payload in postcode is rejected by Pattern validation
    # Validates: AC-Q-004, BR-SEC-ERR
    Given the baseline QuoteRequest with "postcode" = "<script>alert(1)</script>"
    When the client POSTs the request to "/api/quotes"
    Then the response status is 400
    And the response body has key "details.postcode"
    And the response body does not contain "<script>"

  @security @regression
  Scenario: Non-numeric driverAge is rejected at JSON deserialization
    # Validates: AC-Q-003
    Given a malformed body where "driverAge" is the string "abc"
    When the client POSTs the request to "/api/quotes"
    Then the response status is 400
    And the response body has key "timestamp"
    And the response body does not contain "at com.compare"
```

```gherkin
@pricing @regression
Feature: Pricing engine — bracket factors, claims linearity, monthly formula, deterministic noise (BR-PRICE-*)

  Background:
    Given the comparison-site backend is running
    And the seeded provider catalogue contains 8 providers
    And the baseline QuoteRequest is:
      | driverAge | carValue | postcode | annualMileage | claimsInLastFiveYears | coverLevel    |
      | 35        | 15000    | SW1A 1AA | 10000         | 0                     | comprehensive |

  @positive @smoke
  Scenario: Baseline pricing produces a quote per eligible provider
    # Validates: AC-Q-005, BR-PRICE-COVER
    Given the baseline QuoteRequest
    When the pricing engine calculates quotes
    Then the result list size equals the count of providers that offer "comprehensive"
    And every annualPrice is greater than 0
    And every monthlyPrice is greater than 0

  @positive @regression
  Scenario: Provider that does not offer requested cover level is excluded
    # Validates: BR-PRICE-COVER
    Given a provider "P-X" with no coverage option for "third_party"
    And the baseline QuoteRequest with "coverLevel" = "third_party"
    When the pricing engine calculates quotes
    Then the result list does not contain provider "P-X"

  @negative @regression
  Scenario: Empty providers list returns empty quote list (no NPE)
    # Validates: BR-RANK-EMPTY (pricing branch)
    Given the seeded provider catalogue is empty
    When the pricing engine calculates quotes
    Then the result list is empty
    And no exception is thrown

  @negative @regression
  Scenario: Provider with coverMultiplier 0 is excluded
    # Validates: BR-PRICE-COVER (line 30 short-circuit)
    Given a provider "P-Y" whose coverage option for "comprehensive" has coverMultiplier 0
    And the baseline QuoteRequest
    When the pricing engine calculates quotes
    Then the result list does not contain provider "P-Y"

  @boundary @deterministic @regression
  Scenario Outline: Age factor brackets — both sides of every threshold
    # Validates: BR-PRICE-AGE
    Given the baseline QuoteRequest with "driverAge" = <age>
    When the age factor is calculated
    Then the age factor equals <factor>

    Examples:
      | age | factor |
      | 20  | 2.0    |
      | 21  | 1.5    |
      | 24  | 1.5    |
      | 25  | 1.1    |
      | 29  | 1.1    |
      | 30  | 1.0    |
      | 65  | 1.0    |
      | 66  | 1.3    |
      | 75  | 1.3    |
      | 76  | 1.6    |

  @boundary @deterministic @regression
  Scenario Outline: Mileage factor brackets — both sides of every threshold
    # Validates: BR-PRICE-MILE
    Given the baseline QuoteRequest with "annualMileage" = <mileage>
    When the mileage factor is calculated
    Then the mileage factor equals <factor>

    Examples:
      | mileage | factor |
      | 5000    | 0.8    |
      | 5001    | 0.9    |
      | 8000    | 0.9    |
      | 8001    | 1.0    |
      | 12000   | 1.0    |
      | 12001   | 1.15   |
      | 20000   | 1.15   |
      | 20001   | 1.3    |
      | 30000   | 1.3    |
      | 30001   | 1.5    |

  @boundary @deterministic @regression
  Scenario Outline: Car-value factor brackets — both sides of every threshold
    # Validates: BR-PRICE-VAL
    Given the baseline QuoteRequest with "carValue" = <value>
    When the car-value factor is calculated
    Then the car-value factor equals <factor>

    Examples:
      | value | factor |
      | 4999  | 0.8    |
      | 5000  | 1.0    |
      | 14999 | 1.0    |
      | 15000 | 1.2    |
      | 29999 | 1.2    |
      | 30000 | 1.4    |
      | 49999 | 1.4    |
      | 50000 | 1.6    |

  @boundary @deterministic @regression
  Scenario Outline: Claims factor — linearity check
    # Validates: BR-PRICE-CLAIM
    Given the baseline QuoteRequest with "claimsInLastFiveYears" = <claims>
    When the claims factor is calculated
    Then the claims factor equals <factor>

    Examples:
      | claims | factor |
      | 0      | 1.0    |
      | 1      | 1.2    |
      | 2      | 1.4    |
      | 5      | 2.0    |

  @boundary @deterministic @regression
  Scenario Outline: Monthly price formula — round(annual/12 × 1.05) to 2dp
    # Validates: BR-PRICE-MONTHLY
    Given an annual price of <annual>
    When the monthly price is computed
    Then the monthly price equals <monthly>

    Examples:
      | annual  | monthly |
      | 1200.00 | 105.00  |
      | 1000.00 | 87.50   |
      | 1234.56 | 108.02  |

  @boundary @deterministic @regression
  Scenario: Same inputs produce identical output across two pricing calls
    # Validates: BR-PRICE-NOISE
    Given the baseline QuoteRequest
    When the pricing engine is called twice with the same input
    Then the two result lists are deeply equal
    And every annualPrice in call #1 equals the annualPrice for the same provider in call #2

  @boundary @deterministic @regression
  Scenario: Seeded noise envelope is bounded by ±2%
    # Validates: BR-PRICE-NOISE
    Given the baseline QuoteRequest
    When pricing is computed for every provider
    Then for each provider the ratio (actualAnnual / pre-noise expected) is within [0.98, 1.02]

  @exception @regression
  Scenario: Negative mileage is rejected at validation, never reaches pricing engine
    # Validates: AC-Q-003, AC-E-001
    Given the baseline QuoteRequest with "annualMileage" = -1
    When the client POSTs the request to "/api/quotes"
    Then the response status is 400
    And the response body has key "details.annualMileage"

  @security @regression
  Scenario: Pricing engine does not consume postcode in the math (no XSS surface in pricing)
    # Validates: BR-PRICE-* (pricing math depends only on age/mileage/carValue/claims/cover/provider)
    Given two QuoteRequests identical except "postcode"
    When the pricing engine calculates quotes for each
    Then the resulting annualPrice values are identical for every provider
```

```gherkin
@ranking @regression
Feature: Ranking — default and experimental scoring (AC-R-001..AC-R-003, BR-RANK-*)

  Background:
    Given the comparison-site backend is running
    And the ranking weights are: priceWeight=0.5, ratingWeight=0.3, featureWeight=0.2

  @positive @smoke
  Scenario: Default ranking sorts by score descending
    # Validates: AC-R-001, BR-RANK-DEF
    Given a quote list with 3 results having distinct scores
    When the default ranking service ranks the list
    Then the first item has the highest score
    And scores are non-increasing across the list

  @positive @smoke
  Scenario: Cheapest annual price is flagged isBestPrice
    # Validates: AC-R-002
    Given a quote list with annual prices [800, 1200, 950]
    When the default ranking service ranks the list
    Then exactly one result has isBestPrice = true
    And the result with annualPrice 800 has isBestPrice = true

  @positive @smoke
  Scenario: Top-of-list result is flagged isRecommended
    # Validates: AC-R-003
    Given a non-empty ranked list
    When the default ranking service ranks the list
    Then exactly one result has isRecommended = true
    And the first result has isRecommended = true

  @positive @regression
  Scenario: Default ranking applies declared weights (50/30/20)
    # Validates: BR-RANK-DEF
    Given two providers — one cheap with low rating, one expensive with high rating
    When the default ranking service ranks the list
    Then the result whose normalizedPrice contribution dominates is ranked above the other (price weight 50%)

  @positive @regression
  Scenario: Experimental ranking adds value-for-money component
    # Validates: BR-RANK-EXP
    Given a quote list where one provider has high rating and moderate price
    When the experimental ranking service ranks the list
    Then a value-for-money contribution = 0.2 × min(rating / (annualPrice / 1000) / 10, 1.0) is included in score

  @negative @regression
  Scenario: Empty quote list returns empty ranked list (no NPE)
    # Validates: BR-RANK-EMPTY
    Given an empty quote list
    When any ranking service ranks the list
    Then the returned list is empty
    And no exception is thrown

  @negative @regression
  Scenario: Single-item quote list — no division by zero from zero range
    # Validates: BR-RANK-RANGE
    Given a quote list with exactly one result
    When the default ranking service ranks the list
    Then the single item has a finite numeric score
    And the single item has isBestPrice = true
    And the single item has isRecommended = true

  @negative @regression
  Scenario: Null or blank features field yields featureScore = 0
    # Validates: BR-RANK-NORM
    Given a quote whose features field is blank
    When the default ranking service ranks the list
    Then that quote's featureScore contribution is 0

  @boundary @regression
  Scenario: Score values stay within [0.0, 1.0]
    # Validates: BR-RANK-NORM
    Given any non-empty quote list
    When the default ranking service ranks the list
    Then every result's score is between 0.0 and 1.0 inclusive

  @boundary @regression
  Scenario: Tie-break — two quotes with identical price still produce a stable ordering by score
    # Validates: AC-R-001, AC-R-002
    Given a quote list where two providers have annualPrice 1000.00 but different ratings
    When the default ranking service ranks the list
    Then both providers appear in the result list
    And the higher-rated provider is ranked above the lower-rated one
    And exactly one provider has isBestPrice = true

  @boundary @regression
  Scenario: All-identical prices — priceRange defaults to 1, no NaN scores
    # Validates: BR-RANK-RANGE
    Given a quote list where every annualPrice is 1000.00
    When the default ranking service ranks the list
    Then every score is a finite number
    And the first item has isRecommended = true
    And one item has isBestPrice = true (any of them; first found by min)

  @boundary @regression
  Scenario: All-identical ratings — ratingRange defaults to 1, no NaN scores
    # Validates: BR-RANK-RANGE
    Given a quote list where every rating is 4.5
    When the default ranking service ranks the list
    Then every score is a finite number

  @boundary @regression
  Scenario: featureScore is capped at 1.0 when features count exceeds 8
    # Validates: BR-RANK-NORM
    Given a quote whose features list has 12 entries
    When ranking computes featureScore
    Then featureScore equals 1.0

  @positive @regression
  Scenario: Default vs experimental rankings can differ when value-for-money diverges from price
    # Validates: BR-RANK-DEF, BR-RANK-EXP
    Given a quote list constructed so that the cheapest provider has low rating and a mid-priced provider has very high rating
    When both ranking services rank the list
    Then both produce non-empty ranked lists
    And the experimental top-1 is not necessarily the cheapest provider
    And the orderings produced by the two services are different

  @exception @regression
  Scenario: Null quote list — ranking surfaces an explicit error rather than silently corrupting state
    # Validates: BR-RANK-EMPTY (defensive)
    Given a null quote list reference
    When the default ranking service is invoked
    Then a NullPointerException (or documented exception) is raised
    And no partial result is returned

  @security @regression
  Scenario: Ranking response does not leak provider internal data
    # Validates: BR-SEC-ERR
    Given a baseline quote run
    When the API returns the ranked results
    Then the response JSON does not contain "baseRate"
    And the response JSON does not contain "riskMultiplier"
    And the response JSON does not contain "fixedFee"
```

```gherkin
@error-handling @regression
Feature: GlobalExceptionHandler — validation, constraint, and generic error responses (AC-E-001..AC-E-004)

  Background:
    Given the comparison-site backend is running

  @positive @smoke
  Scenario: Well-formed POST returns 200 without an error envelope
    # Validates: AC-E-001 (negative space)
    Given a valid QuoteRequest body
    When the client POSTs the request to "/api/quotes"
    Then the response status is 200
    And the response JSON does not have keys "error" or "details"

  @positive @smoke
  Scenario: Health endpoint returns 200 (no error path)
    # Validates: AC-F-005
    When the client GETs "/api/health"
    Then the response status is 200
    And the response JSON has "status" = "UP"

  @negative @smoke
  Scenario: @Valid failure → 400 with error/details/timestamp
    # Validates: AC-E-001
    Given a QuoteRequest with "driverAge" = 5
    When the client POSTs the request to "/api/quotes"
    Then the response status is 400
    And the response JSON has keys "error", "details", "timestamp"
    And "error" equals "Validation failed"

  @negative @regression
  Scenario: Validation response includes specific field error messages
    # Validates: AC-E-001
    Given a QuoteRequest with "driverAge" = 5
    When the client POSTs the request to "/api/quotes"
    Then "details.driverAge" equals "Driver must be at least 17 years old"

  @negative @regression
  Scenario: details map keys are field names (not paths)
    # Validates: AC-E-001
    Given a QuoteRequest with "carValue" = 0
    When the client POSTs the request to "/api/quotes"
    Then "details" contains key "carValue"
    And "details" does not contain a key starting with "quoteRequestDto."

  @negative @regression
  Scenario: ConstraintViolationException → 400 with timestamp
    # Validates: AC-E-002
    Given an endpoint that uses @Validated parameters with violated constraints
    When the client invokes that endpoint with invalid query/path params
    Then the response status is 400
    And the response JSON has keys "error", "details", "timestamp"

  @negative @regression
  Scenario: GlobalExceptionHandler is scoped to the API package only
    # Validates: AC-E-004
    Given a Thymeleaf web controller that throws an exception
    When the client GETs the corresponding web URL
    Then the JSON RestControllerAdvice handler is NOT invoked for that web request
    And web errors are routed via the servlet error pipeline (default error page)

  @boundary @regression
  Scenario: Validation response timestamp is ISO-8601 (UTC, Instant.now())
    # Validates: AC-E-001
    Given a request that fails validation
    When the response is received
    Then "timestamp" matches the ISO-8601 instant pattern "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(\\.\\d+)?Z$"

  @boundary @regression
  Scenario: Multiple field violations all reported in one response
    # Validates: AC-E-001
    Given a QuoteRequest with "driverAge" = 5 AND "carValue" = 0 AND "claimsInLastFiveYears" = 99
    When the client POSTs the request to "/api/quotes"
    Then "details" contains keys "driverAge", "carValue", "claimsInLastFiveYears"

  @exception @regression
  Scenario: Generic uncaught exception → 500 with timestamp, generic message, no stack trace
    # Validates: AC-E-003, BR-SEC-ERR
    Given a controller path that triggers an unexpected RuntimeException
    When the client invokes that path
    Then the response status is 500
    And "error" equals "Internal server error"
    And the response JSON has key "timestamp"
    And the response body does not contain "Caused by"
    And the response body does not contain "\tat "

  @security @regression
  Scenario: Error response body does not include stack trace markers
    # Validates: BR-SEC-ERR
    Given any error response (400 or 500) from the API
    Then the response body does not contain "at com.compare."
    And the response body does not contain "Caused by:"
    And the response body does not contain "java.lang."

  @security @regression
  Scenario: Error response body does not include internal package names
    # Validates: BR-SEC-ERR
    Given any error response from the API
    Then the response body does not contain "com.compare.controller"
    And the response body does not contain "com.compare.service"
    And the response body does not contain "com.compare.repository"

  @security @regression
  Scenario: Error response body does not include SQL fragments or env details
    # Validates: BR-SEC-ERR
    Given any error response from the API
    Then the response body does not contain "SELECT "
    And the response body does not contain "INSERT INTO"
    And the response body does not contain "JDBC"
    And the response body does not contain "h2:mem"
```

```gherkin
@feature-flag @admin @regression
Feature: Feature flags & admin endpoints (AC-F-001..AC-F-006, BR-SEC-ADMIN)

  Background:
    Given the comparison-site backend is running with default application.yml
    And feature flag "experimental-ranking" defaults to "false"
    And feature flag "map-enabled" defaults to "true"

  @positive @smoke
  Scenario: Default config selects DefaultRankingService
    # Validates: AC-F-001
    Given the baseline QuoteRequest
    When the client POSTs the request to "/api/quotes"
    Then the chosen ranking algorithm is "default"
    And response "results" is sorted by score descending

  @positive @smoke
  Scenario: Toggling experimental-ranking to true selects ExperimentalRankingService
    # Validates: AC-F-002
    Given the admin sets "experimental-ranking" to "true" via POST "/admin/toggle-ranking"
    When a quote request is processed
    Then the chosen ranking algorithm is "experimental"

  @positive @smoke
  Scenario: Default map-enabled=true serves /api/map/providers
    # Validates: AC-F-003
    When the client GETs "/api/map/providers"
    Then the response status is 200
    And the response body is a JSON array

  @positive @regression
  Scenario: Toggling map-enabled to false makes /api/map/providers return 404
    # Validates: AC-F-004
    Given the admin sets "map-enabled" to "false" via POST "/admin/toggle-map"
    When the client GETs "/api/map/providers"
    Then the response status is 404

  @positive @regression
  Scenario: Toggling map-enabled to false makes /api/map/geocode return 404
    # Validates: AC-F-004
    Given the admin sets "map-enabled" to "false" via POST "/admin/toggle-map"
    When the client GETs "/api/map/geocode?postcode=SW1A 1AA"
    Then the response status is 404

  @positive @smoke
  Scenario: Health endpoint returns UP
    # Validates: AC-F-005
    When the client GETs "/api/health"
    Then the response status is 200
    And the response JSON has "status" = "UP"

  @positive @regression
  Scenario: Health response includes timestamp and version
    # Validates: AC-F-005
    When the client GETs "/api/health"
    Then the response JSON has keys "status", "timestamp", "version"

  @positive @regression
  Scenario: Admin GET /admin renders current flag state
    # Validates: AC-F-006
    When the client GETs "/admin"
    Then the response status is 200
    And the rendered page contains a control reflecting "experimentalRanking"
    And the rendered page contains a control reflecting "mapEnabled"

  @negative @regression
  Scenario: POST /admin/toggle-ranking without "enabled" param defaults to false
    # Validates: AC-F-006 (defaultValue = "false")
    When the client POSTs "/admin/toggle-ranking" with no parameters
    Then the response status is 302 (redirect to /admin)
    And the "experimental-ranking" flag becomes false

  @negative @regression
  Scenario: POST /admin/toggle-map with non-boolean param falls back to controller default
    # Validates: AC-F-006
    When the client POSTs "/admin/toggle-map" with "enabled=NOT_A_BOOL"
    Then the response status is 400 OR the flag is set to false (binding default)
    And no 5xx is returned

  @boundary @regression
  Scenario: Sequential toggle of experimental-ranking respects last write
    # Validates: AC-F-006
    When the admin POSTs "/admin/toggle-ranking" with "enabled=true"
    And the admin POSTs "/admin/toggle-ranking" with "enabled=false"
    Then the active flag is false
    And subsequent quote requests use the default ranking algorithm

  @boundary @regression
  Scenario: Map toggle flips endpoint accessibility within the same process
    # Validates: AC-F-004
    Given map-enabled is true
    When the client GETs "/api/map/providers"
    Then the response status is 200
    When the admin sets map-enabled to false
    And the client GETs "/api/map/providers" again
    Then the response status is 404

  @exception @regression
  Scenario: Malformed body to /admin/toggle-ranking does not 5xx
    # Validates: AC-F-006, AC-E-003
    When the client POSTs "/admin/toggle-ranking" with body "completely-not-a-form"
    Then the response status is in {302, 400}
    And the response body does not contain a stack trace

  @security @regression
  Scenario: /admin endpoint is currently unprotected — expected: require authorization
    # Validates: BR-SEC-ADMIN (BACKLOG #16)
    Given no authentication credentials are presented
    When the client GETs "/admin"
    Then the response status is 200 (CURRENT)
    And the documented expected behavior per BACKLOG #16 is HTTP 401 Unauthorized

  @security @regression
  Scenario: /admin/toggle-ranking is currently unprotected — expected: require authorization
    # Validates: BR-SEC-ADMIN
    Given no authentication credentials are presented
    When the client POSTs "/admin/toggle-ranking" with "enabled=true"
    Then the response status is 302 (CURRENT)
    And the documented expected behavior per BACKLOG #16 is HTTP 401 Unauthorized

  @security @regression
  Scenario: Health endpoint version string does not leak environment details
    # Validates: BR-SEC-ERR
    When the client GETs "/api/health"
    Then "version" matches a semver-like pattern (e.g., "0.1.0-SNAPSHOT")
    And "version" does not contain "jdbc"
    And "version" does not contain "/home/"
    And "version" does not contain hostnames or IP addresses
```

## Traditional Test Cases

### Quote endpoint (TC-QUOTE-NNN)

| Test Case ID | AC/Rule | Type | Title | Preconditions | Steps | Expected Result | Priority |
|---|---|---|---|---|---|---|---|
| TC-QUOTE-001 | AC-Q-001, AC-Q-005 | Positive | Happy-path quote returns ranked list | Backend up; 8 seeded providers; flags default | 1. POST `/api/quotes` with body `{driverAge:35, carValue:15000, postcode:"SW1A 1AA", annualMileage:10000, claimsInLastFiveYears:0, coverLevel:"comprehensive"}` | 200; body has `quoteId`, `totalResults>0`, `sortedBy="score"`, non-empty `results[]` with positive `annualPrice`/`monthlyPrice` | P1 |
| TC-QUOTE-002 | AC-Q-001, BR-PRICE-COVER | Positive | Cover level `third_party` returns subset | Backend up; some providers offer third_party | 1. POST `/api/quotes` with `coverLevel="third_party"` | 200; every result has `coverLevel="third_party"`; `results.length ≤ 8` | P2 |
| TC-QUOTE-003 | AC-Q-002 | Negative | Missing `postcode` (blank) → 400 | Backend up | 1. POST `/api/quotes` with `postcode=""` | 400; `details.postcode` present; `error="Validation failed"`; `timestamp` present | P1 |
| TC-QUOTE-004 | AC-Q-002 | Negative | Missing `coverLevel` (blank) → 400 | Backend up | 1. POST `/api/quotes` with `coverLevel=""` | 400; `details.coverLevel` present | P1 |
| TC-QUOTE-005 | AC-Q-004 | Negative | Invalid `coverLevel` value → 400 | Backend up | 1. POST `/api/quotes` with `coverLevel="full_protect"` | 400; `details.coverLevel` mentions allowed values | P2 |
| TC-QUOTE-006 | AC-Q-004 | Negative | Invalid `postcode` format → 400 | Backend up | 1. POST `/api/quotes` with `postcode="NOT-A-CODE"` | 400; `details.postcode` mentions valid UK postcode | P2 |
| TC-QUOTE-007 | AC-Q-001 | Negative | Empty seeded provider catalogue returns empty results | Provider catalogue empty (test fixture) | 1. POST `/api/quotes` baseline body | 200; `totalResults=0`; `results=[]` | P3 |
| TC-QUOTE-008 | AC-Q-003 | Boundary | `driverAge=17` accepted (lower bound) | Backend up | 1. POST baseline with `driverAge=17` | 200 | P1 |
| TC-QUOTE-009 | AC-Q-003 | Boundary | `driverAge=99` accepted (upper bound) | Backend up | 1. POST baseline with `driverAge=99` | 200 | P1 |
| TC-QUOTE-010 | AC-Q-003 | Boundary | `driverAge=16` rejected (just below) | Backend up | 1. POST baseline with `driverAge=16` | 400; `details.driverAge` present | P1 |
| TC-QUOTE-011 | AC-Q-003 | Boundary | `driverAge=100` rejected (just above) | Backend up | 1. POST baseline with `driverAge=100` | 400; `details.driverAge` present | P1 |
| TC-QUOTE-012 | AC-Q-003 | Boundary | `carValue=500` accepted (lower bound) | Backend up | 1. POST baseline with `carValue=500` | 200 | P1 |
| TC-QUOTE-013 | AC-Q-003 | Boundary | `carValue=200000` accepted (upper bound) | Backend up | 1. POST baseline with `carValue=200000` | 200 | P1 |
| TC-QUOTE-014 | AC-Q-003 | Boundary | `carValue=499` rejected (just below) | Backend up | 1. POST baseline with `carValue=499` | 400; `details.carValue` present | P1 |
| TC-QUOTE-015 | AC-Q-003 | Boundary | `carValue=200001` rejected (just above) | Backend up | 1. POST baseline with `carValue=200001` | 400; `details.carValue` present | P1 |
| TC-QUOTE-016 | AC-Q-003 | Boundary | `annualMileage=0` accepted | Backend up | 1. POST baseline with `annualMileage=0` | 200 | P1 |
| TC-QUOTE-017 | AC-Q-003 | Boundary | `annualMileage=100000` accepted | Backend up | 1. POST baseline with `annualMileage=100000` | 200 | P1 |
| TC-QUOTE-018 | AC-Q-003 | Boundary | `annualMileage=-1` rejected | Backend up | 1. POST baseline with `annualMileage=-1` | 400; `details.annualMileage` present | P1 |
| TC-QUOTE-019 | AC-Q-003 | Boundary | `annualMileage=100001` rejected | Backend up | 1. POST baseline with `annualMileage=100001` | 400; `details.annualMileage` present | P1 |
| TC-QUOTE-020 | AC-Q-003 | Boundary | `claimsInLastFiveYears=0` accepted | Backend up | 1. POST baseline with `claimsInLastFiveYears=0` | 200 | P1 |
| TC-QUOTE-021 | AC-Q-003 | Boundary | `claimsInLastFiveYears=10` accepted | Backend up | 1. POST baseline with `claimsInLastFiveYears=10` | 200 | P1 |
| TC-QUOTE-022 | AC-Q-003 | Boundary | `claimsInLastFiveYears=-1` rejected | Backend up | 1. POST baseline with `claimsInLastFiveYears=-1` | 400; `details.claimsInLastFiveYears` present | P1 |
| TC-QUOTE-023 | AC-Q-003 | Boundary | `claimsInLastFiveYears=11` rejected | Backend up | 1. POST baseline with `claimsInLastFiveYears=11` | 400; `details.claimsInLastFiveYears` present | P1 |
| TC-QUOTE-024 | AC-E-001 | Exception | Out-of-range `driverAge=200` rejected at validation | Backend up | 1. POST baseline with `driverAge=200` | 400; pricing engine never invoked; response body does not contain "DefaultPricingEngine" | P2 |
| TC-QUOTE-025 | AC-E-003 | Exception | Non-numeric `driverAge` ("abc") JSON deserialization error | Backend up | 1. POST `/api/quotes` with raw JSON `{"driverAge":"abc",...}` | 400; `timestamp` present; no stack trace in body | P2 |
| TC-QUOTE-026 | AC-Q-004, BR-SEC-ERR | Security | XSS payload in `postcode` is rejected and not echoed | Backend up | 1. POST baseline with `postcode="<script>alert(1)</script>"` | 400; `details.postcode` mentions valid postcode; response body does NOT contain `<script>` | P1 |
| TC-QUOTE-027 | AC-Q-003 | Security | Non-numeric `driverAge` value rejected at parse, never reaches business logic | Backend up | 1. POST `/api/quotes` with `driverAge` set to a string | 400; response body does not include "at com.compare" | P1 |

### Pricing engine (TC-PRICING-NNN)

| Test Case ID | AC/Rule | Type | Title | Preconditions | Steps | Expected Result | Priority |
|---|---|---|---|---|---|---|---|
| TC-PRICING-001 | AC-Q-005, BR-PRICE-COVER | Positive | Baseline pricing returns one quote per eligible provider | Backend up; 8 seeded providers all offering "comprehensive" | 1. Call `DefaultPricingEngine.calculateQuotes` with baseline request | List size = 8; every annualPrice > 0; every monthlyPrice > 0 | P1 |
| TC-PRICING-002 | BR-PRICE-COVER | Positive | Provider with no matching cover is excluded | Provider P-X has no `third_party` coverage option | 1. Call `calculateQuotes` with `coverLevel="third_party"` | Result list does NOT contain P-X | P2 |
| TC-PRICING-003 | BR-RANK-EMPTY | Negative | Empty providers list yields empty results (no NPE) | Providers list = [] | 1. Call `calculateQuotes(request, [])` | Returns empty list; no exception thrown | P1 |
| TC-PRICING-004 | BR-PRICE-COVER | Negative | Provider with `coverMultiplier=0` is excluded | Provider P-Y has `comprehensive` option with `coverMultiplier=0` | 1. Call `calculateQuotes` with baseline request | P-Y is excluded from results | P2 |
| TC-PRICING-005 | BR-PRICE-AGE | Boundary | Age 20 → ageFactor 2.0 | Pricing engine isolated | 1. Call `calculateAgeFactor(20)` | Returns 2.0 | P1 |
| TC-PRICING-006 | BR-PRICE-AGE | Boundary | Age 21 → ageFactor 1.5 | Pricing engine isolated | 1. Call `calculateAgeFactor(21)` | Returns 1.5 | P1 |
| TC-PRICING-007 | BR-PRICE-AGE | Boundary | Age 24 → ageFactor 1.5 | Pricing engine isolated | 1. Call `calculateAgeFactor(24)` | Returns 1.5 | P1 |
| TC-PRICING-008 | BR-PRICE-AGE | Boundary | Age 25 → ageFactor 1.1 | Pricing engine isolated | 1. Call `calculateAgeFactor(25)` | Returns 1.1 | P1 |
| TC-PRICING-009 | BR-PRICE-AGE | Boundary | Age 29 → ageFactor 1.1 | Pricing engine isolated | 1. Call `calculateAgeFactor(29)` | Returns 1.1 | P1 |
| TC-PRICING-010 | BR-PRICE-AGE | Boundary | Age 30 → ageFactor 1.0 | Pricing engine isolated | 1. Call `calculateAgeFactor(30)` | Returns 1.0 | P1 |
| TC-PRICING-011 | BR-PRICE-AGE | Boundary | Age 65 → ageFactor 1.0 | Pricing engine isolated | 1. Call `calculateAgeFactor(65)` | Returns 1.0 | P1 |
| TC-PRICING-012 | BR-PRICE-AGE | Boundary | Age 66 → ageFactor 1.3 | Pricing engine isolated | 1. Call `calculateAgeFactor(66)` | Returns 1.3 | P1 |
| TC-PRICING-013 | BR-PRICE-AGE | Boundary | Age 75 → ageFactor 1.3 | Pricing engine isolated | 1. Call `calculateAgeFactor(75)` | Returns 1.3 | P1 |
| TC-PRICING-014 | BR-PRICE-AGE | Boundary | Age 76 → ageFactor 1.6 | Pricing engine isolated | 1. Call `calculateAgeFactor(76)` | Returns 1.6 | P1 |
| TC-PRICING-015 | BR-PRICE-MILE | Boundary | Mileage 5000 → mileageFactor 0.8 | Pricing engine isolated | 1. Call `calculateMileageFactor(5000)` | Returns 0.8 | P1 |
| TC-PRICING-016 | BR-PRICE-MILE | Boundary | Mileage 5001 → mileageFactor 0.9 | Pricing engine isolated | 1. Call `calculateMileageFactor(5001)` | Returns 0.9 | P1 |
| TC-PRICING-017 | BR-PRICE-MILE | Boundary | Mileage 8000 → mileageFactor 0.9 | Pricing engine isolated | 1. Call `calculateMileageFactor(8000)` | Returns 0.9 | P1 |
| TC-PRICING-018 | BR-PRICE-MILE | Boundary | Mileage 8001 → mileageFactor 1.0 | Pricing engine isolated | 1. Call `calculateMileageFactor(8001)` | Returns 1.0 | P1 |
| TC-PRICING-019 | BR-PRICE-MILE | Boundary | Mileage 12000 → mileageFactor 1.0 | Pricing engine isolated | 1. Call `calculateMileageFactor(12000)` | Returns 1.0 | P1 |
| TC-PRICING-020 | BR-PRICE-MILE | Boundary | Mileage 12001 → mileageFactor 1.15 | Pricing engine isolated | 1. Call `calculateMileageFactor(12001)` | Returns 1.15 | P1 |
| TC-PRICING-021 | BR-PRICE-MILE | Boundary | Mileage 20000 → mileageFactor 1.15 | Pricing engine isolated | 1. Call `calculateMileageFactor(20000)` | Returns 1.15 | P1 |
| TC-PRICING-022 | BR-PRICE-MILE | Boundary | Mileage 20001 → mileageFactor 1.3 | Pricing engine isolated | 1. Call `calculateMileageFactor(20001)` | Returns 1.3 | P1 |
| TC-PRICING-023 | BR-PRICE-MILE | Boundary | Mileage 30000 → mileageFactor 1.3 | Pricing engine isolated | 1. Call `calculateMileageFactor(30000)` | Returns 1.3 | P1 |
| TC-PRICING-024 | BR-PRICE-MILE | Boundary | Mileage 30001 → mileageFactor 1.5 | Pricing engine isolated | 1. Call `calculateMileageFactor(30001)` | Returns 1.5 | P1 |
| TC-PRICING-025 | BR-PRICE-VAL | Boundary | Car value 4999 → factor 0.8 | Pricing engine isolated | 1. Call `calculateCarValueFactor(4999)` | Returns 0.8 | P1 |
| TC-PRICING-026 | BR-PRICE-VAL | Boundary | Car value 5000 → factor 1.0 | Pricing engine isolated | 1. Call `calculateCarValueFactor(5000)` | Returns 1.0 | P1 |
| TC-PRICING-027 | BR-PRICE-VAL | Boundary | Car value 14999 → factor 1.0 | Pricing engine isolated | 1. Call `calculateCarValueFactor(14999)` | Returns 1.0 | P1 |
| TC-PRICING-028 | BR-PRICE-VAL | Boundary | Car value 15000 → factor 1.2 | Pricing engine isolated | 1. Call `calculateCarValueFactor(15000)` | Returns 1.2 | P1 |
| TC-PRICING-029 | BR-PRICE-VAL | Boundary | Car value 29999 → factor 1.2 | Pricing engine isolated | 1. Call `calculateCarValueFactor(29999)` | Returns 1.2 | P1 |
| TC-PRICING-030 | BR-PRICE-VAL | Boundary | Car value 30000 → factor 1.4 | Pricing engine isolated | 1. Call `calculateCarValueFactor(30000)` | Returns 1.4 | P1 |
| TC-PRICING-031 | BR-PRICE-VAL | Boundary | Car value 49999 → factor 1.4 | Pricing engine isolated | 1. Call `calculateCarValueFactor(49999)` | Returns 1.4 | P1 |
| TC-PRICING-032 | BR-PRICE-VAL | Boundary | Car value 50000 → factor 1.6 | Pricing engine isolated | 1. Call `calculateCarValueFactor(50000)` | Returns 1.6 | P1 |
| TC-PRICING-033 | BR-PRICE-CLAIM | Boundary | Claims 0 → factor 1.0 | Pricing engine isolated | 1. Call `calculateClaimsFactor(0)` | Returns 1.0 | P1 |
| TC-PRICING-034 | BR-PRICE-CLAIM | Boundary | Claims 1 → factor 1.2 | Pricing engine isolated | 1. Call `calculateClaimsFactor(1)` | Returns 1.2 | P1 |
| TC-PRICING-035 | BR-PRICE-CLAIM | Boundary | Claims 2 → factor 1.4 | Pricing engine isolated | 1. Call `calculateClaimsFactor(2)` | Returns 1.4 | P1 |
| TC-PRICING-036 | BR-PRICE-CLAIM | Boundary | Claims 5 → factor 2.0 (linearity check) | Pricing engine isolated | 1. Call `calculateClaimsFactor(5)` | Returns 2.0 | P1 |
| TC-PRICING-037 | BR-PRICE-MONTHLY | Boundary | Monthly formula — annual 1200.00 → 105.00 (divisible by 12) | Pricing engine isolated | 1. Compute `round(1200/12 * 1.05 * 100)/100` | Equals 105.00 | P1 |
| TC-PRICING-038 | BR-PRICE-MONTHLY | Boundary | Monthly formula — annual 1000.00 → 87.50 (NOT divisible by 12, exposes rounding) | Pricing engine isolated | 1. Compute `round(1000/12 * 1.05 * 100)/100` | Equals 87.50 | P1 |
| TC-PRICING-039 | BR-PRICE-MONTHLY | Boundary | Monthly formula — annual 1234.56 → 108.02 (third example) | Pricing engine isolated | 1. Compute `round(1234.56/12 * 1.05 * 100)/100` | Equals 108.02 | P1 |
| TC-PRICING-040 | BR-PRICE-NOISE | Boundary | Deterministic noise — same inputs produce identical outputs across two calls | Same QuoteRequest, same providers | 1. Call `calculateQuotes` twice<br/>2. Compare lists element-by-element | Lists deeply equal; every annualPrice/monthlyPrice identical between calls | P1 |
| TC-PRICING-041 | BR-PRICE-NOISE | Boundary | Noise envelope is bounded by ±2% | Baseline request | 1. For each provider compute pre-noise expected price<br/>2. Call `calculateQuotes`<br/>3. Compute ratio `actual / pre-noise` for each provider | Every ratio ∈ [0.98, 1.02] | P2 |
| TC-PRICING-042 | AC-Q-003, AC-E-001 | Exception | Negative mileage rejected at validation, never reaches engine | Backend up | 1. POST `/api/quotes` with `annualMileage=-1` | 400; `details.annualMileage` present; pricing engine never invoked | P2 |
| TC-PRICING-043 | BR-SEC-ERR | Security | postcode is not consumed in pricing math (pricing has no XSS surface) | Two requests identical except `postcode` | 1. Call `calculateQuotes` with each<br/>2. Compare results | Per-provider annualPrice values identical; postcode does not influence pricing | P3 |

### Ranking & scoring (TC-RANK-NNN)

| Test Case ID | AC/Rule | Type | Title | Preconditions | Steps | Expected Result | Priority |
|---|---|---|---|---|---|---|---|
| TC-RANK-001 | AC-R-001, BR-RANK-DEF | Positive | Default ranking sorts by score descending | 3 quotes with distinct prices/ratings | 1. Call `defaultRankingService.rank(list)` | First item has the highest score; scores non-increasing along the list | P1 |
| TC-RANK-002 | AC-R-002 | Positive | Cheapest quote flagged `isBestPrice=true` | Quotes with annual prices [800,1200,950] | 1. Rank list with default service | Exactly one quote has `isBestPrice=true`; it's the one with annualPrice 800 | P1 |
| TC-RANK-003 | AC-R-003 | Positive | Top-of-list flagged `isRecommended=true` | Non-empty list | 1. Rank list with default service | Exactly one quote has `isRecommended=true`; it's the first item after sort | P1 |
| TC-RANK-004 | BR-RANK-DEF | Positive | Default weights 50/30/20 are applied | RankingConfig defaults | 1. Construct list where price difference dominates rating difference<br/>2. Rank with default service | Result whose normalizedPrice contribution is largest is ranked first | P2 |
| TC-RANK-005 | BR-RANK-EXP | Positive | Experimental ranking adds value-for-money component (0.2 weight) | Quotes with varying rating-to-price ratios | 1. Rank with experimental service | Score reflects formula `0.3·np + 0.35·nr + 0.15·fs + 0.2·nv` where `nv = min(rating/(annualPrice/1000)/10, 1.0)` | P2 |
| TC-RANK-006 | BR-RANK-EMPTY | Negative | Empty list returns empty list (no NPE) | Empty quote list | 1. Rank with default service | Returns empty list; no exception thrown | P1 |
| TC-RANK-007 | BR-RANK-RANGE | Negative | Single-item list — no division-by-zero | List with 1 quote | 1. Rank with default service | Returned list has 1 quote with finite score; isBestPrice and isRecommended both true | P2 |
| TC-RANK-008 | BR-RANK-NORM | Negative | Blank features field → featureScore=0 | Quote with `features=""` (blank) | 1. Rank with default service | featureScore contribution is 0; no NPE | P3 |
| TC-RANK-009 | BR-RANK-NORM | Boundary | Score values are within [0.0, 1.0] | Any non-empty list | 1. Rank with default service<br/>2. Inspect every score | Every score ∈ [0.0, 1.0] | P1 |
| TC-RANK-010 | AC-R-001, AC-R-002 | Boundary | Tie-break — identical prices ordered by score | 2 providers same annualPrice 1000.00, different ratings | 1. Rank with default service | Both appear; higher-rated provider ranked above lower-rated one; exactly one has `isBestPrice=true` (the first found by min) | P2 |
| TC-RANK-011 | BR-RANK-RANGE | Boundary | All-identical prices — `priceRange` defaults to 1, no NaN | 3 providers same annualPrice | 1. Rank with default service | Every score is finite; one item has `isRecommended=true`; one has `isBestPrice=true` | P2 |
| TC-RANK-012 | BR-RANK-RANGE | Boundary | All-identical ratings — `ratingRange` defaults to 1, no NaN | 3 providers same rating | 1. Rank with default service | Every score is finite | P2 |
| TC-RANK-013 | BR-RANK-NORM | Boundary | featureScore capped at 1.0 when feature count > 8 | Provider with 12 features | 1. Compute `featureScore` | Equals 1.0 (cap) | P3 |
| TC-RANK-014 | BR-RANK-DEF, BR-RANK-EXP | Positive | Default vs experimental can produce different orderings | List where cheapest has low rating, mid-priced has very high rating | 1. Rank with default service<br/>2. Rank with experimental service<br/>3. Compare orderings | Both produce non-empty ranked lists; orderings differ; experimental top-1 is not necessarily the cheapest provider | P2 |
| TC-RANK-015 | BR-RANK-EMPTY | Exception | Null quote list reference — explicit failure, not silent | Pass `null` to `rank` | 1. Invoke `defaultRankingService.rank(null)` | Throws NullPointerException (or documented exception); no partial result returned | P3 |
| TC-RANK-016 | BR-SEC-ERR | Security | Ranking response does not leak provider internal data | Baseline quote run | 1. POST `/api/quotes`<br/>2. Inspect response JSON | Response does NOT contain `baseRate`, `riskMultiplier`, or `fixedFee` | P2 |

### Error handling & validation (TC-ERR-NNN)

| Test Case ID | AC/Rule | Type | Title | Preconditions | Steps | Expected Result | Priority |
|---|---|---|---|---|---|---|---|
| TC-ERR-001 | AC-E-001 (negative space) | Positive | Well-formed POST returns 200 with no error envelope | Backend up | 1. POST `/api/quotes` with valid body | 200; response JSON has no `error` or top-level `details` keys | P1 |
| TC-ERR-002 | AC-F-005 | Positive | Health endpoint never produces an error envelope | Backend up | 1. GET `/api/health` | 200; `status="UP"`; no `error` key | P2 |
| TC-ERR-003 | AC-E-001 | Negative | `@Valid` failure → 400 with error/details/timestamp | Backend up | 1. POST `/api/quotes` with `driverAge=5` | 400; body has keys `error`, `details`, `timestamp`; `error="Validation failed"` | P1 |
| TC-ERR-004 | AC-E-001 | Negative | Validation response includes specific field error messages | Backend up | 1. POST `/api/quotes` with `driverAge=5` | `details.driverAge="Driver must be at least 17 years old"` | P1 |
| TC-ERR-005 | AC-E-001 | Negative | `details` map keys are field names | Backend up | 1. POST `/api/quotes` with `carValue=0` | `details` contains key `carValue`; no key prefixed with `quoteRequestDto.` | P2 |
| TC-ERR-006 | AC-E-002 | Negative | `ConstraintViolationException` → 400 with timestamp | An API endpoint with `@Validated` query/path params (or future endpoint) | 1. Invoke endpoint with constraint-violating param | 400; body has `error`, `details`, `timestamp` | P2 |
| TC-ERR-007 | AC-E-001 | Boundary | Validation `timestamp` is ISO-8601 UTC | Backend up | 1. POST `/api/quotes` with invalid body<br/>2. Inspect `timestamp` | Matches `^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d+)?Z$` | P2 |
| TC-ERR-008 | AC-E-001 | Boundary | Multiple field violations in one response | Backend up | 1. POST `/api/quotes` with `driverAge=5`, `carValue=0`, `claimsInLastFiveYears=99` | `details` contains all three keys (`driverAge`, `carValue`, `claimsInLastFiveYears`) | P2 |
| TC-ERR-009 | AC-E-003, BR-SEC-ERR | Exception | Generic uncaught exception → 500, no stack trace | A controller path that triggers an unexpected RuntimeException (test fixture) | 1. Invoke that path | 500; `error="Internal server error"`; `timestamp` present; body does not contain `Caused by` or `\tat ` | P1 |
| TC-ERR-010 | BR-SEC-ERR | Security | Error body does not include stack trace markers | Any 4xx/5xx error | 1. Trigger error<br/>2. Inspect body | Body does NOT contain `at com.compare.`, `Caused by:`, or `java.lang.` | P1 |
| TC-ERR-011 | BR-SEC-ERR | Security | Error body does not include internal package names | Any error | 1. Trigger error<br/>2. Inspect body | Body does NOT contain `com.compare.controller`, `com.compare.service`, `com.compare.repository` | P1 |
| TC-ERR-012 | BR-SEC-ERR | Security | Error body does not include SQL fragments or env details | Any error | 1. Trigger error<br/>2. Inspect body | Body does NOT contain `SELECT `, `INSERT INTO`, `JDBC`, `h2:mem` | P2 |
| TC-ERR-013 | AC-E-004 | Negative | GlobalExceptionHandler scoped to API package only | Web (Thymeleaf) controller throws an exception | 1. GET a web URL that throws | The JSON RestControllerAdvice handler does NOT serialize a JSON envelope for the web response; default error page is used | P3 |

### Feature flags & admin (TC-FLAG-NNN)

| Test Case ID | AC/Rule | Type | Title | Preconditions | Steps | Expected Result | Priority |
|---|---|---|---|---|---|---|---|
| TC-FLAG-001 | AC-F-001 | Positive | Default config selects DefaultRankingService | `experimental-ranking=false` (default) | 1. POST `/api/quotes` with baseline body<br/>2. Inspect logs/algorithm chosen | DefaultRankingService is invoked; results sorted by score desc | P1 |
| TC-FLAG-002 | AC-F-002 | Positive | Toggle `experimental-ranking=true` selects ExperimentalRankingService | Backend up | 1. POST `/admin/toggle-ranking` with `enabled=true`<br/>2. POST `/api/quotes` with baseline body | ExperimentalRankingService is invoked | P1 |
| TC-FLAG-003 | AC-F-003 | Positive | Default `map-enabled=true` serves `/api/map/providers` | Default config | 1. GET `/api/map/providers` | 200; body is a JSON array | P1 |
| TC-FLAG-004 | AC-F-004 | Positive | Toggle `map-enabled=false` → `/api/map/providers` returns 404 | Backend up | 1. POST `/admin/toggle-map` with `enabled=false`<br/>2. GET `/api/map/providers` | 404 | P1 |
| TC-FLAG-005 | AC-F-004 | Positive | Toggle `map-enabled=false` → `/api/map/geocode` returns 404 | Backend up | 1. POST `/admin/toggle-map` with `enabled=false`<br/>2. GET `/api/map/geocode?postcode=SW1A 1AA` | 404 | P1 |
| TC-FLAG-006 | AC-F-005 | Positive | Health endpoint returns UP | Backend up | 1. GET `/api/health` | 200; JSON `status="UP"` | P1 |
| TC-FLAG-007 | AC-F-005 | Positive | Health response includes `timestamp` and `version` | Backend up | 1. GET `/api/health`<br/>2. Inspect response JSON | Contains keys `status`, `timestamp`, `version` | P2 |
| TC-FLAG-008 | AC-F-006 | Positive | Admin GET `/admin` renders current flag state | Backend up | 1. GET `/admin` | 200; rendered page reflects `experimentalRanking` and `mapEnabled` flags | P2 |
| TC-FLAG-009 | AC-F-006 | Negative | POST `/admin/toggle-ranking` with no params defaults to `false` | Backend up; flag currently true | 1. POST `/admin/toggle-ranking` with no body | 302 redirect to `/admin`; flag becomes `false` (controller `defaultValue="false"`) | P2 |
| TC-FLAG-010 | AC-F-006 | Negative | POST `/admin/toggle-map` with non-boolean param falls back to default | Backend up | 1. POST `/admin/toggle-map` with `enabled=NOT_A_BOOL` | Either 400 binding error OR flag set to `false`; never 5xx | P2 |
| TC-FLAG-011 | AC-F-006 | Boundary | Sequential toggle of ranking respects last write | Backend up | 1. POST `/admin/toggle-ranking` `enabled=true`<br/>2. POST `/admin/toggle-ranking` `enabled=false`<br/>3. POST `/api/quotes` baseline | Flag is `false`; quote uses default ranking | P2 |
| TC-FLAG-012 | AC-F-004 | Boundary | Map toggle flips endpoint accessibility within same process | Backend up; map-enabled true | 1. GET `/api/map/providers` (expect 200)<br/>2. POST `/admin/toggle-map` `enabled=false`<br/>3. GET `/api/map/providers` | First call 200; after toggle second call 404 | P2 |
| TC-FLAG-013 | AC-F-006, AC-E-003 | Exception | Malformed body to `/admin/toggle-ranking` does not 5xx | Backend up | 1. POST `/admin/toggle-ranking` with body `completely-not-a-form` | Status ∈ {302, 400}; no stack trace in body | P3 |
| TC-FLAG-014 | BR-SEC-ADMIN | Security | `/admin` currently unprotected — expected: require authorization | No credentials; BACKLOG #16 outstanding | 1. GET `/admin` with no auth | CURRENT: 200. Expected per BACKLOG #16: 401 Unauthorized — gap documented | P1 |
| TC-FLAG-015 | BR-SEC-ADMIN | Security | `/admin/toggle-ranking` POST currently unprotected — expected: require authorization | No credentials; BACKLOG #16 outstanding | 1. POST `/admin/toggle-ranking` `enabled=true` with no auth | CURRENT: 302. Expected per BACKLOG #16: 401 Unauthorized — gap documented | P1 |
| TC-FLAG-016 | BR-SEC-ERR | Security | Health version string does not leak environment details | Backend up | 1. GET `/api/health`<br/>2. Inspect `version` | `version` is semver-like (e.g., `0.1.0-SNAPSHOT`); does NOT contain `jdbc`, `/home/`, hostnames, or IPs | P2 |

## Known Defects Covered

No explicit `BUG-NNN` IDs were assigned in this scope. Documented BACKLOG gaps that have explicit security/regression coverage:

- BACKLOG.md item #16 (admin auth missing) — covered by TC-FLAG-014 and TC-FLAG-015 (security; flagged as documented gap)
- BACKLOG.md item #19 (input sanitization for postcode) — covered by TC-QUOTE-026 (XSS payload rejection at validation)

## QA Review Checklist

### Step 1: Coverage Review
- [ ] All acceptance criteria have at least one positive test case (AC-Q-001..005, AC-R-001..003, AC-E-001..004, AC-F-001..006)
- [ ] All required QuoteRequest fields have a "missing/blank required field" negative test case (postcode, coverLevel, driverAge, carValue, annualMileage, claimsInLastFiveYears)
- [ ] All status values are covered in boundary/state transition tests (200, 302, 400, 404, 500)
- [ ] Security scenarios cover authentication and authorization (admin flag-toggle endpoints, BR-SEC-ADMIN) and information leakage (BR-SEC-ERR)
- [ ] Known defects (BACKLOG #16, #19) are explicitly covered

### Step 2: Quality Review
- [ ] Each test case has a clear, single expected result
- [ ] Preconditions are specific and achievable (e.g., default flags, baseline QuoteRequest, isolated pricing engine)
- [ ] Steps are action-oriented (POST/GET/`calculateXFactor(...)`) and not implementation-specific where possible
- [ ] Test data is realistic and varied across age (5–200), value (0–200001), mileage (-1–100001), claims (-1–11), cover levels, postcodes

### Step 3: BDD Review
- [ ] Each scenario is independently runnable (Background sets up baseline state per Feature)
- [ ] Background steps apply to all scenarios in the file
- [ ] Step definitions can be reused across feature files (e.g., `Given the baseline QuoteRequest`, `When the client POSTs the request to "/api/quotes"`)
- [ ] Data tables / Scenario Outlines are used for multi-value inputs (age/mileage/car-value/claims/monthly brackets)

### Step 4: Refinement Prompts
Use prompts of the form:
"Review the generated test cases in `docs/test-cases/ctm-comparison-test-cases.md`. Identify gaps for AC-Q-005. Add N boundary tests for `coverLevel`. Rewrite TC-ERR-009 to specify expected error message content. Convert TC-RANK-014..016 to BDD format. Verify all test case IDs follow the TC-PREFIX-NNN pattern."
