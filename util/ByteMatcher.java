package panoply.util;

public class ByteMatcher {

//Boyer-Moore matching algorithm
public static int match (byte[] text, byte[] p) {
    /*
     * Compute last[] table
     */


		int last[] = new int[256];


		for (int i = 0; i < 256; i++) {
			last[i] = -1;
		}


		for (int i = 0; i < p.length; i++) {
			last[((int) p[i]) & 0xFF] = i;
		}


		/*
		 * Do matching
		 */


		int
		 i = p.length - 1,
		 j = p.length - 1;
		while (i < text.length) {
			if (text[i] == p[j]) {
				if (j == 0)
					return i;	/* match! */
				i--;
				j--;
			}
			else {
				int
				 n, /* how many characters skip */
				 l = last[((int) text[i] & 0xFF)];
				n = j - l;
				if (n < 0)
					n = 1;
				i = i + (p.length - 1) - j + n;
				j = p.length - 1;
			}
		}


		return -1;
	}


}

