package com.bainamigo.barcodegen;

/** Code 128 (subset B) encoder. Handles ASCII 32-126, e.g. "PRD-1001". No libraries. */
public class Code128 {

    // Bar/space widths for symbol values 0..106 (6 digits; stop has 7).
    private static final String[] PATTERNS = {
        "212222","222122","222221","121223","121322","131222","122213","122312","132212","221213",
        "221312","231212","112232","122132","122231","113222","123122","123221","223211","221132",
        "221231","213212","223112","312131","311222","321122","321221","312212","322112","322211",
        "212123","212321","232121","111323","131123","131321","112313","132113","132311","211313",
        "231113","231311","112133","112331","132131","113123","113321","133121","313121","211331",
        "231131","213113","213311","213131","311123","311321","331121","312113","312311","332111",
        "314111","221411","431111","111224","111422","121124","121421","141122","141221","112214",
        "112412","122114","122411","142112","142211","241211","221114","413111","241112","134111",
        "111242","121142","121241","114212","124112","124211","411212","421112","421211","212141",
        "214121","412121","111143","111341","131141","114113","114311","411113","411311","113141",
        "114131","311141","411131","211412","211214","211232","2331112"
    };

    private static final int START_B = 104;
    private static final int STOP = 106;

    public static boolean isValid(String s) {
        if (s == null || s.length() == 0) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 32 || c > 126) return false;
        }
        return true;
    }

    /** Returns alternating widths: bar, space, bar, space ... (starts with a bar). */
    public static int[] encode(String text) {
        int n = text.length();
        int[] codes = new int[n + 3];
        codes[0] = START_B;
        int sum = START_B;
        for (int i = 0; i < n; i++) {
            int v = text.charAt(i) - 32;
            codes[i + 1] = v;
            sum += v * (i + 1);
        }
        codes[n + 1] = sum % 103;
        codes[n + 2] = STOP;

        int total = 0;
        for (int c : codes) total += PATTERNS[c].length();
        int[] widths = new int[total];
        int k = 0;
        for (int c : codes) {
            String p = PATTERNS[c];
            for (int i = 0; i < p.length(); i++) widths[k++] = p.charAt(i) - '0';
        }
        return widths;
    }
}
