package com.springbatch.springbatch.BatchPolicies;

import org.springframework.batch.core.step.skip.SkipLimitExceededException;
import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.yaml.snakeyaml.constructor.DuplicateKeyException;

public class CustomSkipPolicy implements SkipPolicy {
    @Override
    public boolean shouldSkip(Throwable t, long skipCount) throws SkipLimitExceededException {
        if(t instanceof NumberFormatException || t instanceof DuplicateKeyException  || t instanceof FlatFileParseException) {
            return true;
        }
        return false;
    }
}
