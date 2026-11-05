import java.util.*;

class MinimumOperationstoMakeElementsWithinKSubarraysEqual {

    // https://leetcode.com/problems/minimum-operations-to-make-elements-within-k-subarrays-equal/?envType=daily-question&envId=2026-11-04

    private long countLeft, countRight, sumLeft, sumRight;
    private long[][] memo;
    private long INF = (long)(1e14);

    public long minOperations(int[] nums, int x, int k) {
        int n = nums.length;
        Val[] valNums = new Val[n];
        for (int i = 0; i < n; i++) {
            valNums[i] = new Val(nums[i]);
        }

        // use 2 heaps & sliding window to get the median of every subarray of length x

        PriorityQueue<Val> left = new PriorityQueue<>(new Comparator<Val>(){
            public int compare(Val a, Val b) {
                return b.v - a.v;   // largest first
            }
        });
        PriorityQueue<Val> right = new PriorityQueue<>(new Comparator<Val>(){
            public int compare(Val a, Val b) {
                return a.v - b.v;   // smallest first
            }
        });

        int m = n - x + 1;
        long[] operations = new long[m];

        countLeft = 0;
        countRight = 0;
        sumLeft = 0;
        sumRight = 0;
        for (int i = 0; i < x; i++) {
            insert(valNums[i], left, right);
        }

        int median = getMedian(right);

        // use simple math to calculate # of operations needed to get every element to median
        operations[0] = countLeft * median - sumLeft + sumRight - countRight * median;

        for (int r = x; r < n; r++) {
            valNums[r-x].used = true;
            if (valNums[r-x].inLeft) {
                countLeft--;
                sumLeft -= valNums[r-x].v;
            } else {
                countRight--;
                sumRight -= valNums[r-x].v;
            }

            insert(valNums[r], left, right);

            median = getMedian(right);
            operations[r-x+1] = countLeft * median - sumLeft + sumRight - countRight * median;
        }

        memo = new long[m][k+1];
        for (int i = 0; i < m; i++) {
            Arrays.fill(memo[i], -1);
        }

        // use dp to find the min number of operations to get k subarrays
        long val = dp(nums, 0, 0, x, k, operations);

        return val;
    }

    private long dp(int[] nums, int i, int myK, int x, int k, long[] operations) {
        if (myK == k) {
            return 0;
        }
        if (i >= memo.length) {
            return INF;
        }
        if (memo[i][myK] != -1) {
            return memo[i][myK];
        }

        // skip this number
        long ret = dp(nums, i+1, myK, x, k, operations);

        // take this subarray
        ret = Math.min(ret, operations[i] + dp(nums, i+x, myK+1, x, k, operations));

        return memo[i][myK] = ret;
    }

    private int getMedian(PriorityQueue<Val> right) {
        while (!right.isEmpty() && right.peek().used) {
            right.poll();
        }
        assert !right.isEmpty();
        return right.peek().v;
    }

    private void insert(Val v, PriorityQueue<Val> left, PriorityQueue<Val> right) {
        // if (left.isEmpty()) {
        //     if (right.isEmpty()) {
        //         left.add(v);
        //         v.inLeft = true;
        //         countLeft++;
        //         sumLeft += v.v;
        //     } else 

        //     }
        // }
        if (right.isEmpty() || v.v >= right.peek().v) {
            right.add(v);
            countRight++;
            sumRight += v.v;
        } else {
            left.add(v);
            v.inLeft = true;
            countLeft++;
            sumLeft += v.v;
        }
        
        rebalance(left, right);

        assert countRight - countLeft <= 1;
    }

    private void rebalance(PriorityQueue<Val> left, PriorityQueue<Val> right) {
        while (countLeft > countRight) {
            Val top = left.poll();
            if (top.used) {
                continue;
            }

            countLeft--;
            countRight++;
            sumLeft -= top.v;
            sumRight += top.v;
            top.inLeft = false;
            right.add(top);
        }

        while (countRight > countLeft + 1) {
            Val top = right.poll();
            if (top.used) {
                continue;
            }

            countRight--;
            countLeft++;
            sumRight -= top.v;
            sumLeft += top.v;
            top.inLeft = true;
            left.add(top);
        }
    }

    class Val {
        int v;
        boolean used, inLeft;
        Val (int v) {
            this.v = v;
        }
        Val (int v, boolean l) {
            this.v = v;
            inLeft = l;
        }

        public String toString() {
            return v + " " + used + " " + inLeft;
        }
    }
}