package com.springbatch.springbatch.Partition;

import org.springframework.batch.core.partition.Partitioner;
import org.springframework.batch.infrastructure.item.ExecutionContext;

import java.util.HashMap;
import java.util.Map;


public class CustomerPartitioner implements Partitioner {
    private int totalRecords;

    public CustomerPartitioner(int totalRecords) {
        this.totalRecords = totalRecords;
    }

    @Override
    public Map<String, ExecutionContext> partition(int gridSize) {
        Map<String, ExecutionContext> partitions = new HashMap<>();

        int range = totalRecords / gridSize;
        int start = 0;
        int end;

        for (int i = 0; i < gridSize; i++) {
            end = (i == gridSize - 1) ? totalRecords : start + range;

            ExecutionContext context = new ExecutionContext();
            context.putInt("startIndex", start);
            context.putInt("endIndex", end);

            partitions.put("partition" + i, context);

            start = end;
        }

        return partitions;
    }
}
