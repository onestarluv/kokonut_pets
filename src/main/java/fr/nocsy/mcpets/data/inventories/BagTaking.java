package fr.nocsy.mcpets.data.inventories;

/** 에고버스: 가방 칸들에서 몇 개씩 꺼낼지 계산한다 (Bukkit 무관, 단위 테스트 대상). */
final class BagTaking {

    private BagTaking() {
    }

    /**
     * 앞 칸부터 채워 꺼낸다.
     *
     * @param matching 칸마다 조건에 맞는 아이템 개수 (맞지 않거나 빈 칸은 0)
     * @return 칸마다 꺼낼 개수. 합은 {@code amount} 와 전체 개수 중 작은 값
     */
    static int[] plan(final int[] matching, final int amount) {
        final int[] out = new int[matching.length];
        int left = Math.max(0, amount);
        for (int slot = 0; slot < matching.length && left > 0; slot++) {
            out[slot] = Math.min(left, Math.max(0, matching[slot]));
            left -= out[slot];
        }
        return out;
    }
}
