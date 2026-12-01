package io.cucumber.gherkin;

import org.junit.jupiter.params.shadow.de.siegmar.fastcsv.util.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

class TokenFormatterBuilder implements Parser.Builder<String> {
    private final List<String> tokens = new ArrayList<>();

    @Override
    public void build(Token token) {
        tokens.add(TokenFormatter.format(token));
    }

    @Override
    public void startRule(Parser.RuleType ruleType) {
    }

    @Override
    public void endRule(Parser.RuleType ruleType) {
    }

    @Override
    public String getResult() {
        return tokens.stream().collect(Collectors.joining("\n", "","\n"));
    }

    @Override
    public void reset(@Nullable String uri) {
        tokens.clear();
    }

}
