package com.codecollab.execution.factory;

import com.codecollab.common.enums.Language;
import com.codecollab.execution.strategy.LanguageExecutionStrategy;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class ExecutionStrategyFactory {

    private final Map<Language, LanguageExecutionStrategy> strategies = new EnumMap<>(Language.class);

    public ExecutionStrategyFactory(List<LanguageExecutionStrategy> strategyList) {
        for (LanguageExecutionStrategy strategy : strategyList) {
            strategies.put(strategy.supportedLanguage(), strategy);
        }
    }

    public LanguageExecutionStrategy getStrategy(Language language) {
        LanguageExecutionStrategy strategy = strategies.get(language);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported language: " + language);
        }
        return strategy;
    }
}
