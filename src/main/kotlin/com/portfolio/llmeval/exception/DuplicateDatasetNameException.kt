package com.portfolio.llmeval.exception

class DuplicateDatasetNameException(name: String) :
    RuntimeException("Dataset name '$name' already exists")
