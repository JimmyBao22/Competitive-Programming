import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

class MaximumNumberofItemsFromSaleII {
    
    // https://leetcode.com/problems/maximum-number-of-items-from-sale-ii/?envType=daily-question&envId=2026-11-28

    private int n;
    private Map<Integer, Integer> multipleCounts;

    public int maximumSaleItems(int[][] items, int budget) {
        int n = items.length;

        // compute all multiples in a map so we can keep track of what items give extra copies
        multipleCounts = new HashMap<>();
        for (int i = 0; i < n; i++) {
            getDivisors(items[i][0]);
        }

        int totalCopies = 0;
        
        // greedy - always choose the item with the best price per copy
        PriorityQueue<Item> pq = new PriorityQueue<>(new Comparator<Item>() {
            public int compare(Item a, Item b) {
                return Double.compare(a.getValue(), b.getValue());
            }
        });

        for (int i = 0; i < n; i++) {
            int f = items[i][0];
            int p = items[i][1];
            Item cur = new Item(f, p, multipleCounts.get(f) - 1);   // ignore itself
            pq.add(cur);
        }

        while (budget > 0 && !pq.isEmpty()) {
            Item top = pq.poll();
            if (budget >= top.p) {
                if (top.free > 0) {
                    // keep using this until you're out of free copies
                    int copies = Math.min(budget / top.p, top.free);
                    budget -= copies * top.p;
                    totalCopies += copies * 2;
                    top.free -= copies;
                } else {
                    // you're always going to use this until you cant
                    totalCopies += (budget / top.p);
                    budget %= top.p;
                }
                pq.add(top);
            }
        }

        return totalCopies;
    }

    class Item {
        int f, p, free;
        Item (int f, int p, int free) {
            this.f = f;
            this.p = p;
            this.free = free;
        }

        // price per book
        double getValue() {
            if (free > 0) {
                return (double)p / 2;
            } else {
                return p;
            }
        }

        public String toString() {
            return f + " " + p + " " + free + " " + getValue();
        }
    }

    private void getDivisors(int a) {
        for (int i = 1; i * i <= a; i++) {
            if (a % i == 0) {
                multipleCounts.put(i, multipleCounts.getOrDefault(i, 0) + 1);
                if (i == (a / i)) continue;
                multipleCounts.put(a / i, multipleCounts.getOrDefault(a/i, 0) + 1);
            }
        }
    }
}