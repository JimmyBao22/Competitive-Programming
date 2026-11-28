import java.util.Arrays;

class MaximumNumberofItemsFromSaleI {

    // https://leetcode.com/problems/maximum-number-of-items-from-sale-i/?envType=daily-question&envId=2026-11-27

    private int[] freeCopies;
    private int[][][] memo;

    public int maximumSaleItems(int[][] items, int budget) {
        int n = items.length;
        freeCopies = new int[n];
        memo = new int[n][budget+1][2];     // index, budget, whether item index has received first copy (meaning it got the free copies) or not
       
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (j == i) continue;
                if (items[j][0] % items[i][0] == 0) {
                    freeCopies[i]++;
                }
            }

            for (int j = 0; j <= budget; j++) {
                Arrays.fill(memo[i][j], -1);
            }
        }

        return dp(0, 0, 0, items, budget);
    }

    private int dp(int i, int usedMoney, int taken, int[][] items, int budget) {
        if (i == memo.length) return 0;
        if (memo[i][usedMoney][taken] != -1) return memo[i][usedMoney][taken];

        int maxCopies = 0;
        // dont take
        maxCopies = dp(i+1, usedMoney, 0, items, budget);

        // take 
        if (usedMoney + items[i][1] <= budget) {
            if (taken == 0) {
                // this is our first time taking
                maxCopies = Math.max(maxCopies, dp(i, usedMoney + items[i][1], 1, items, budget) + 1 + freeCopies[i]);
            } else {
                // not our first time taking
                maxCopies = Math.max(maxCopies, dp(i, usedMoney + items[i][1], 1, items, budget) + 1);
            }
        }

        return memo[i][usedMoney][taken] = maxCopies;
    }
}