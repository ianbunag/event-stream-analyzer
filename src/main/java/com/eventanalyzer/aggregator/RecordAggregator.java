package com.eventanalyzer.aggregator;

import com.eventanalyzer.model.EventRecord;

import java.util.Map;

public interface RecordAggregator {

    void accept(EventRecord record);

    Map<String, Object> buildResult();

    String outputFileName();
}
