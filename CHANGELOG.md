## [2.0.1](https://github.com/gravitee-io/gravitee-policy-request-validation/compare/2.0.0...2.0.1) (2026-12-17)


### Bug Fixes

* parse dates and numbers strictly in validation rules ([f845c86](https://github.com/gravitee-io/gravitee-policy-request-validation/commit/f845c8654a7f334ebd7613e39b6a2599e0c8b310))
* reject the request and log it when a validation rule fails with an error ([1f6e22c](https://github.com/gravitee-io/gravitee-policy-request-validation/commit/1f6e22c7d431e2ed5c6815bfc2abc827ea25ae71))

# [2.0.0](https://github.com/gravitee-io/gravitee-policy-request-validation/compare/1.16.0...2.0.0) (2026-09-23)


* chore(deps)!: move to the gravitee orb 5 and parent 23 ([11957f0](https://github.com/gravitee-io/gravitee-policy-request-validation/commit/11957f0a4ed3d658c69c1d63d9d97ffc56df0141))


### BREAKING CHANGES

* the artifact is now compiled for Java 21, up from Java 11, and
requires a Java 21 runtime or later.

https://gravitee.atlassian.net/browse/BX-403

# [1.16.0](https://github.com/gravitee-io/gravitee-policy-request-validation/compare/1.15.1...1.16.0) (2026-05-08)


### Features

* make policy available for mcp proxy on request phase ([842dfc3](https://github.com/gravitee-io/gravitee-policy-request-validation/commit/842dfc36f8eb1e4539e2c9008b4c3a858f3f8095))

## [1.15.1](https://github.com/gravitee-io/gravitee-policy-request-validation/compare/1.15.0...1.15.1) (2024-02-15)


### Bug Fixes

* add NOT_NULL constraint only if required ([134a07e](https://github.com/gravitee-io/gravitee-policy-request-validation/commit/134a07e33e50c5248d61a54ba02ed4c8dc6ef142))

# [1.15.0](https://github.com/gravitee-io/gravitee-policy-request-validation/compare/1.14.1...1.15.0) (2023-12-19)


### Features

* enable policy on REQUEST phase for message APIs ([9c60d73](https://github.com/gravitee-io/gravitee-policy-request-validation/commit/9c60d731f50cb6993377ddb58bdb56b2dd992aee)), closes [gravitee-io/issues#9430](https://github.com/gravitee-io/issues/issues/9430)

## [1.14.1](https://github.com/gravitee-io/gravitee-policy-request-validation/compare/1.14.0...1.14.1) (2023-07-20)


### Bug Fixes

* update policy description ([38f8b56](https://github.com/gravitee-io/gravitee-policy-request-validation/commit/38f8b5678b375c027631c7012de696a2094f7520))

# [1.14.0](https://github.com/gravitee-io/gravitee-policy-request-validation/compare/1.13.2...1.14.0) (2023-07-05)


### Features

* addition of execution phase ([531f67b](https://github.com/gravitee-io/gravitee-policy-request-validation/commit/531f67bb7b6292e9b2593601de04a2826ce79290))

## [1.13.2](https://github.com/gravitee-io/gravitee-policy-request-validation/compare/1.13.1...1.13.2) (2023-05-17)


### Bug Fixes

* do not use reactive EL method to ensure compatibility with < APIM 3.20 ([ac1b204](https://github.com/gravitee-io/gravitee-policy-request-validation/commit/ac1b204db4734c5e157ffc17f57915ad680508f5))

## [1.13.1](https://github.com/gravitee-io/gravitee-policy-request-validation/compare/1.13.0...1.13.1) (2023-04-28)


### Bug Fixes

* properly return a constraint violation in case of malformed input ([52049ea](https://github.com/gravitee-io/gravitee-policy-request-validation/commit/52049ea9b055ea7a2ae074b35d980ab16a1a3b49))

# [1.13.0](https://github.com/gravitee-io/gravitee-policy-request-validation/compare/1.12.0...1.13.0) (2022-01-21)


### Features

* **headers:** Internal rework and introduce HTTP Headers API ([b92e1dd](https://github.com/gravitee-io/gravitee-policy-request-validation/commit/b92e1dd1ca67adfb4f3a1be0c77ab3d10eaea783)), closes [gravitee-io/issues#6772](https://github.com/gravitee-io/issues/issues/6772)
