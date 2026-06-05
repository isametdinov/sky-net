package skynet.algorithms;

import java.util.ArrayList;
import java.util.List;

/**
 * Knuth-Morris-Pratt (KMP) Pattern Matching Algorithm.
 *
 * Used to search for specific passenger names within large manifests.
 *
 * Time Complexity:  O(n + m)  where n = text length, m = pattern length
 * Space Complexity: O(m)      for the failure function (LPS table)
 *
 * KMP avoids redundant comparisons by pre-computing the longest proper
 * prefix which is also a suffix (LPS array), allowing the pattern pointer
 * to skip characters rather than restarting from 0.
 *
 * Comparison with Naive Search:
 *   Naive: O(n·m)   — acceptable for short texts
 *   KMP:   O(n + m) — essential for large passenger manifests (n >> 1000)
 */
public class KMP {

    /**
     * Build the Longest Proper Prefix-Suffix (LPS) array.
     * @param pattern the search pattern
     * @return LPS array of length m
     */
    public static int[] buildLPS(String pattern) {
        int   m   = pattern.length();
        int[] lps = new int[m];
        int   len = 0; // length of previous longest prefix-suffix
        int   i   = 1;

        lps[0] = 0; // by definition

        while (i < m) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else {
                if (len != 0) len = lps[len - 1];
                else          { lps[i] = 0; i++; }
            }
        }
        return lps;
    }

    /**
     * Search for all occurrences of {@code pattern} in {@code text}.
     * Case-insensitive.
     *
     * @return list of starting indices where pattern was found
     */
    public static List<Integer> search(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();
        if (text == null || pattern == null || pattern.isEmpty()) return matches;

        String tLower = text.toLowerCase();
        String pLower = pattern.toLowerCase();

        int   n   = tLower.length();
        int   m   = pLower.length();
        int[] lps = buildLPS(pLower);

        int i = 0; // text index
        int j = 0; // pattern index

        while (i < n) {
            if (tLower.charAt(i) == pLower.charAt(j)) {
                i++; j++;
            }
            if (j == m) {
                matches.add(i - j);
                j = lps[j - 1];
            } else if (i < n && tLower.charAt(i) != pLower.charAt(j)) {
                if (j != 0) j = lps[j - 1];
                else        i++;
            }
        }
        return matches;
    }

    /**
     * Check if text contains the pattern (at least one match).
     */
    public static boolean contains(String text, String pattern) {
        return !search(text, pattern).isEmpty();
    }

    /**
     * Search a list of passenger names; return matching names.
     */
    public static List<String> searchManifest(List<String> names, String pattern) {
        List<String> results = new ArrayList<>();
        for (String name : names) {
            if (contains(name, pattern)) results.add(name);
        }
        return results;
    }
}
