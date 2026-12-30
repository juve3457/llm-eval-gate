package com.portfolio.llmeval.exception

class DatasetNotFoundException(datasetId: Long) :
    RuntimeException("Dataset $datasetId not found")
