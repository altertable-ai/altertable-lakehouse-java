# Changelog

All notable changes to this project are documented in this file.

## Unreleased

### Fixed

* Decode current `HTTP` query logs and their optional flat progress, thread, fingerprint, and session metadata. Retain the earlier source constructor and `progress()` convenience accessor.

* Omit unspecified query bind parameters instead of sending `params: null`.

### Added

* Cancel queries without a session id using `cancelQuery(UUID)`, alongside the existing explicit-session overload.

* Support named and positional query bind values through `QueryRequest.params()`.

## [0.2.0](https://github.com/altertable-ai/altertable-lakehouse-java/compare/altertable-lakehouse-java-v0.1.4...altertable-lakehouse-java-v0.2.0) (2026-12-16)


### Features

* **query:** support bind parameters ([#29](https://github.com/altertable-ai/altertable-lakehouse-java/issues/29)) ([5ef351d](https://github.com/altertable-ai/altertable-lakehouse-java/commit/5ef351d35885984f86184ac647131175e7999b24))


### Bug Fixes

* **api:** decode current query logs and cancel without sessions ([#33](https://github.com/altertable-ai/altertable-lakehouse-java/issues/33)) ([9165c0e](https://github.com/altertable-ai/altertable-lakehouse-java/commit/9165c0e0a4386a13431025371bd349765ce2b225))
* **query:** omit unspecified bind parameters ([#32](https://github.com/altertable-ai/altertable-lakehouse-java/issues/32)) ([1a477b0](https://github.com/altertable-ai/altertable-lakehouse-java/commit/1a477b0afbba8f6424aedf130ed393cde3664ae0))

## [0.1.4](https://github.com/altertable-ai/altertable-lakehouse-java/compare/altertable-lakehouse-java-v0.1.3...altertable-lakehouse-java-v0.1.4) (2026-09-07)


### Bug Fixes

* **query:** expose typed result schema ([#23](https://github.com/altertable-ai/altertable-lakehouse-java/issues/23)) ([38bedbe](https://github.com/altertable-ai/altertable-lakehouse-java/commit/38bedbe960e898be52819bad7d6e0378754dbc4f))


### Documentation

* sync contributing guide ([#20](https://github.com/altertable-ai/altertable-lakehouse-java/issues/20)) ([7b64b33](https://github.com/altertable-ai/altertable-lakehouse-java/commit/7b64b3316d41e8374aac9b4067627737c1d13de4))

## [0.1.3](https://github.com/altertable-ai/altertable-lakehouse-java/compare/altertable-lakehouse-java-v0.1.2...altertable-lakehouse-java-v0.1.3) (2026-07-22)


### Bug Fixes

* **ci:** verify Java LTS releases ([#17](https://github.com/altertable-ai/altertable-lakehouse-java/issues/17)) ([38211a6](https://github.com/altertable-ai/altertable-lakehouse-java/commit/38211a6c89afc11380ee2e01d64babcc730c3bb0))

## [0.1.2](https://github.com/altertable-ai/altertable-lakehouse-java/compare/altertable-lakehouse-java-v0.1.1...altertable-lakehouse-java-v0.1.2) (2026-07-22)


### Bug Fixes

* **readme:** update Maven installation version ([#14](https://github.com/altertable-ai/altertable-lakehouse-java/issues/14)) ([2d956bc](https://github.com/altertable-ai/altertable-lakehouse-java/commit/2d956bc41c2434ac0c69bd598e540f53cfebac60))

## [0.1.1](https://github.com/altertable-ai/altertable-lakehouse-java/compare/altertable-lakehouse-java-v0.1.0...altertable-lakehouse-java-v0.1.1) (2026-07-22)


### Bug Fixes

* skip tests during Maven release publish ([#10](https://github.com/altertable-ai/altertable-lakehouse-java/issues/10)) ([0c0a063](https://github.com/altertable-ai/altertable-lakehouse-java/commit/0c0a063ffddd8a44149ec2da00205138b3890447))

## 0.1.0 (2026-07-22)


### Features

* bootstrap Lakehouse Java SDK ([#2](https://github.com/altertable-ai/altertable-lakehouse-java/issues/2)) ([ad419ad](https://github.com/altertable-ai/altertable-lakehouse-java/commit/ad419adb52a0b7e3366918228562047202a5f6ce))


### Bug Fixes

* configure Maven release strategy ([#7](https://github.com/altertable-ai/altertable-lakehouse-java/issues/7)) ([56d9803](https://github.com/altertable-ai/altertable-lakehouse-java/commit/56d9803c4c45e7a3943138121a22df0e8eb005f3))
* set initial release version ([#5](https://github.com/altertable-ai/altertable-lakehouse-java/issues/5)) ([35e658d](https://github.com/altertable-ai/altertable-lakehouse-java/commit/35e658d72bee0bd11ee25f1a18d81639f5751dee))

## [Unreleased]

### Added

- Add the initial typed Java client for the Altertable Lakehouse API.

### Fixed

- Preserve typed query schemas and surface backend query stream errors.
