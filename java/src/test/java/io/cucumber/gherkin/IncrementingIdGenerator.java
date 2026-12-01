package io.cucumber.gherkin;

class IncrementingIdGenerator implements IdGenerator, GherkinParser.IdGenerator {
    private int next = 0;

    @Override
    public String newId() {
        return Integer.toString(next++);
    }

}
