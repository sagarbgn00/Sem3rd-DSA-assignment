package assignment;

import java.util.*;

// Word Break: finds all ways to segment a string into valid dictionary words using DFS + memoization
public class WordBreakAllSentences {

    // Returns all valid segmentations of the input string
    public static List<String> wordBreak(String inputString, List<String> wordList) {
        Set<String> wordDict = new HashSet<>(wordList);
        Map<Integer, List<String>> memo = new HashMap<>();
        return findAllSegmentations(0, inputString, wordDict, memo);
    }

    // DFS with memoization: finds all valid sentences from startIndex to end
    private static List<String> findAllSegmentations(int startIndex, String fullString,
                                                      Set<String> wordDict, Map<Integer, List<String>> memo) {
        if (memo.containsKey(startIndex)) return memo.get(startIndex);

        List<String> resultSentences = new ArrayList<>();

        // Base case: reached end of string
        if (startIndex == fullString.length()) {
            resultSentences.add("");
            memo.put(startIndex, resultSentences);
            return resultSentences;
        }

        // Try every possible word starting at current index
        for (int endIndex = startIndex + 1; endIndex <= fullString.length(); endIndex++) {
            String word = fullString.substring(startIndex, endIndex);
            if (!wordDict.contains(word)) continue;

            // Recursively get all segmentations for the remaining string
            List<String> restSentences = findAllSegmentations(endIndex, fullString, wordDict, memo);

            // Combine current word with each remaining segmentation
            for (String remainingSentence : restSentences) {
                if (remainingSentence.isEmpty()) {
                    resultSentences.add(word);
                } else {
                    resultSentences.add(word + " " + remainingSentence);
                }
            }
        }

        memo.put(startIndex, resultSentences);
        return resultSentences;
    }

    public static void main(String[] args) {
        // Expected: [nepal trekking guide, nepaltrekking guide]
        System.out.println(wordBreak("nepaltrekkingguide",
                Arrays.asList("nepal", "trekking", "guide", "nepaltrekking")));
    }
}