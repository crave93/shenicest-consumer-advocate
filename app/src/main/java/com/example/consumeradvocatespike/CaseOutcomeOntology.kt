package com.example.consumeradvocatespike

/** Locked Case outcome taxonomy. Only business outcomes terminate a Case. */
object CaseOutcomeOntology {
    const val RESOLVED_IN_PLATFORM = "RESOLVED_IN_PLATFORM"
    const val ESCALATION_READY = "ESCALATION_READY"
    const val USER_CANCELLED = "USER_CANCELLED"

    val businessTerminals = setOf(RESOLVED_IN_PLATFORM, ESCALATION_READY, USER_CANCELLED)
    val counterpartyStates = setOf("AI_SUPPORT", "HUMAN_QUEUE", "HUMAN_AGENT", "UNKNOWN_AGENT")
    val controlStates = setOf("RUNNING", "WAITING_FOR_PLATFORM", "NEED_USER_EVIDENCE", "NEED_USER_DECISION", "NEED_USER_AUTH", "RESUMING")
    val progressStates = setOf("PROGRESSING", "NEED_INFO", "FAQ_LOOP", "REPEATED_ANSWER", "EMPATHY_NO_ACTION", "POSSIBLE_FAKE_ESCALATION", "RESOLUTION_OFFERED", "PLATFORM_PATH_EXHAUSTED")

    fun isBusinessTerminal(value: String): Boolean = value in businessTerminals
}
