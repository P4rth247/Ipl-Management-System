package com.ipl.interfaces;

/**
 * Defines a contract for domain entities that can render formatted summaries
 * and detailed multi-line reports (Abstraction & Polymorphism).
 */
public interface Reportable {
    /**
     * Returns a compact single-line representation suitable for tabular listings.
     */
    String toFormattedRow();

    /**
     * Returns a detailed multi-line profile or report for this entity.
     */
    String toDetailedReport();
}
