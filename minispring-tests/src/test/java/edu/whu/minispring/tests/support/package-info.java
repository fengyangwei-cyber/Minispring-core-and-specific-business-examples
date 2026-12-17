/**
 * Shared, deterministic test fixtures owned by member D.
 *
 * <p>Fixtures cover counting beans, constructor-injection consumers, circular
 * dependencies, monitored targets, lifecycle observers, failure cases, venue store and
 * notification spies, and the reusable event trace recorder. Tests must not share mutable
 * fixture state across test methods; create a fresh container and reset static counters
 * when a fixture uses them.</p>
 */
package edu.whu.minispring.tests.support;
