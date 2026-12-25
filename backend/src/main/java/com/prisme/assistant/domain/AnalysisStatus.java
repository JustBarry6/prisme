package com.prisme.assistant.domain;

public enum AnalysisStatus {
    /** Requested, the model is working on it. */
    PENDING,
    /** Result available, waiting for the handler's decision. */
    COMPLETED,
    /** The model could not produce a result. */
    FAILED,
    /** The handler accepted the suggestion. */
    ACCEPTED,
    /** The handler rejected the suggestion. */
    DISMISSED
}
