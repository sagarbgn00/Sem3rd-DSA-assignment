package assignment;

import java.util.Arrays;

// Computes max profit from at most K stock buy/sell transactions using DP
public class StockMaxProfitKTransactions {

    public static int maxProfit(int maxTransactions, int[] dailyPrices) {
        int numDays = dailyPrices.length;
        if (numDays == 0 || maxTransactions == 0) return 0;

        // If enough transactions, just sum all positive differences
        if (maxTransactions >= numDays / 2) {
            int maxProfitUnlimited = 0;
            for (int day = 1; day < numDays; day++) {
                if (dailyPrices[day] > dailyPrices[day - 1]) {
                    maxProfitUnlimited += dailyPrices[day] - dailyPrices[day - 1];
                }
            }
            return maxProfitUnlimited;
        }

        // DP: prevProfit = best with (t-1) transactions, currProfit = best with t
        int[] prevProfit = new int[numDays];
        int[] currProfit = new int[numDays];

        for (int transaction = 1; transaction <= maxTransactions; transaction++) {
            // Best effective buy price considering prior transactions
            int maxBuyDiff = -dailyPrices[0];
            currProfit[0] = 0;

            for (int day = 1; day < numDays; day++) {
                // Max of: carry forward, or sell today at best buy opportunity
                currProfit[day] = Math.max(currProfit[day - 1], dailyPrices[day] + maxBuyDiff);
                maxBuyDiff = Math.max(maxBuyDiff, prevProfit[day - 1] - dailyPrices[day]);
            }

            // Swap arrays for next round
            int[] swapTemp = prevProfit;
            prevProfit = currProfit;
            currProfit = swapTemp;
            Arrays.fill(currProfit, 0);
        }

        return prevProfit[numDays - 1];
    }

    public static void main(String[] args) {
        // prices=[2000,4000,1000], k=2 -> profit=2000
        System.out.println(maxProfit(2, new int[]{2000, 4000, 1000}));
    }
}