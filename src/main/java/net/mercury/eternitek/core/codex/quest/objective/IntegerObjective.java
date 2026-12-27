package net.mercury.eternitek.core.codex.quest.objective;

public interface IntegerObjective extends Objective<Integer> {

    @Override
    Integer getGoal();

    abstract class Progress implements Objective.Progress<Integer> {

        private int value = 0;

        @Override
        public void advance() {
            value++;
        }

        @Override
        public boolean isCompleted() {
            return value >= getObjective().getGoal();
        }

    }

}
