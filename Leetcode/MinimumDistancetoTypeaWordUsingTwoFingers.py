from math import inf

# https://leetcode.com/problems/minimum-distance-to-type-a-word-using-two-fingers/?envType=daily-question&envId=2026-04-12

class Solution:
    def minimumDistance(self, word: str) -> int:
        self.coordinates = []
        for i in range(26):
            self.coordinates.append((i % 6, i // 6))
        
        self.n = len(word)
        self.word = word
        
        # two fingers on keyboard
        # dp[index][left finger letter][right finger letter] = min total distance
        self.memo = [[[-1] * 26 for _ in range(26)] for _ in range(self.n)]

        min_total = inf
        for leftFinger in range(26):
            for rightFinger in range(26):
                min_total = min(min_total, self.dp(0, leftFinger, rightFinger))
            
        return min_total


    def dp(self, index, leftFinger, rightFinger):
        if index == self.n:
            return 0
        
        if self.memo[index][leftFinger][rightFinger] != -1:
            return self.memo[index][leftFinger][rightFinger]

        dist = inf

        current_letter = ord(self.word[index]) - ord('A')

        # use left finger to go to index letter
        dist = min(dist, 
            self.dp(index+1, current_letter, rightFinger) + self.calculate_distance(current_letter, leftFinger))

        # use right finger to go to index letter
        dist = min(dist, 
            self.dp(index+1, leftFinger, current_letter) + self.calculate_distance(current_letter, rightFinger))


        self.memo[index][leftFinger][rightFinger] = dist
        return dist


    def calculate_distance(self, letter1, letter2):
        cord1 = self.coordinates[letter1]
        cord2 = self.coordinates[letter2]
        return abs(cord1[0] - cord2[0]) + abs(cord1[1] - cord2[1])