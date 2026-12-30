package com.portfolio.llmeval.exception

class RunNotFoundException(runId: Long) :
    RuntimeException("Eval run $runId not found")
