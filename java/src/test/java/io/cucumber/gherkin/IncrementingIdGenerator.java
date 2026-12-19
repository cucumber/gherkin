package io.cucumber.gherkin;

@SuppressWarnings("deprecation")
class IncrementingIdGenerator implements IdGenerator, GherkinParser.IdGenerator {
    private int next = 0;

    @Override
    public String newId() {
        return Integer.toString(next++);
    }

}
