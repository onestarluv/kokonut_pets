package fr.nocsy.mcpets.data.inventories;

/** 에고버스: 가방 크기 결정 (Bukkit 무관, 단위 테스트 대상). */
final class BagSize {

    private BagSize() {
    }

    /**
     * 펫 등급이 정한 크기. 더 작아지는데 든 아이템이 다 들어가지 않으면 지금 크기를 유지한다 (넘치는 아이템이 사라지지 않게).
     *
     * @param usedSlots 지금 가방에서 아이템이 든 칸 수
     */
    static int fit(final int petSize, final int currentSize, final int usedSlots) {
        return usedSlots > petSize ? currentSize : petSize;
    }
}
