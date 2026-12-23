package fr.nocsy.mcpets.data.livingpets;

/** 에고버스: 경험치로 레벨 자리를 찾는다. */
final class LevelIndex {

    private LevelIndex() {
    }

    /** 기준값(작은 것부터) 중 경험치가 넘은 마지막 자리. 하나도 못 넘으면 0. */
    static int of(double[] thresholds, double experience) {
        int index = 0;
        for (int i = 1; i < thresholds.length; i++) if (thresholds[i] <= experience) index = i;
        return index;
    }
}
