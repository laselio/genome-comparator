//java method from the C++ method created by Chat GPT. MurmurHash3 was written by Austin Appleby,
// and is placed in the public domain. The author hereby disclaims copyright to this source code.
package distances;

public final class MurmurHash3 {

    private static final int C1_32 = 0xcc9e2d51;
    private static final int C2_32 = 0x1b873593;

    private static final int C1_X86 = 0x239b961b;
    private static final int C2_X86 = 0xab0e9789;
    private static final int C3_X86 = 0x38b34ae5;
    private static final int C4_X86 = 0xa1e38b93;

    private static final long C1_X64 = 0x87c37b91114253d5L;
    private static final long C2_X64 = 0x4cf5ad432745937fL;

    private MurmurHash3() {}

    // -----------------------------------------
    // Helpers
    // -----------------------------------------

    private static int getIntLE(byte[] data, int offset) {
        return (data[offset] & 0xff)
                | ((data[offset + 1] & 0xff) << 8)
                | ((data[offset + 2] & 0xff) << 16)
                | ((data[offset + 3] & 0xff) << 24);
    }

    private static long getLongLE(byte[] data, int offset) {
        return (data[offset] & 0xffL)
                | ((data[offset + 1] & 0xffL) << 8)
                | ((data[offset + 2] & 0xffL) << 16)
                | ((data[offset + 3] & 0xffL) << 24)
                | ((data[offset + 4] & 0xffL) << 32)
                | ((data[offset + 5] & 0xffL) << 40)
                | ((data[offset + 6] & 0xffL) << 48)
                | ((data[offset + 7] & 0xffL) << 56);
    }

    private static int fmix32(int h) {
        h ^= h >>> 16;
        h *= 0x85ebca6b;
        h ^= h >>> 13;
        h *= 0xc2b2ae35;
        h ^= h >>> 16;
        return h;
    }

    private static long fmix64(long k) {
        k ^= k >>> 33;
        k *= 0xff51afd7ed558ccdL;
        k ^= k >>> 33;
        k *= 0xc4ceb9fe1a85ec53L;
        k ^= k >>> 33;
        return k;
    }

    // -----------------------------------------
    // MurmurHash3 x86 32-bit
    // -----------------------------------------

    public static int hash32(byte[] data, int seed) {

        int h1 = seed;
        int nblocks = data.length / 4;

        for (int i = 0; i < nblocks; i++) {

            int k1 = getIntLE(data, i * 4);

            k1 *= C1_32;
            k1 = Integer.rotateLeft(k1, 15);
            k1 *= C2_32;

            h1 ^= k1;
            h1 = Integer.rotateLeft(h1, 13);
            h1 = h1 * 5 + 0xe6546b64;
        }

        int tail = nblocks * 4;
        int k1 = 0;

        switch (data.length & 3) {
            case 3:
                k1 ^= (data[tail + 2] & 0xff) << 16;
            case 2:
                k1 ^= (data[tail + 1] & 0xff) << 8;
            case 1:
                k1 ^= data[tail] & 0xff;
                k1 *= C1_32;
                k1 = Integer.rotateLeft(k1, 15);
                k1 *= C2_32;
                h1 ^= k1;
        }

        h1 ^= data.length;
        return fmix32(h1);
    }

    // -----------------------------------------
    // MurmurHash3 x86 128-bit
    // -----------------------------------------

    public static int[] hash128x86(byte[] data, int seed) {

        int h1 = seed;
        int h2 = seed;
        int h3 = seed;
        int h4 = seed;

        int nblocks = data.length / 16;

        for (int i = 0; i < nblocks; i++) {

            int offset = i * 16;

            int k1 = getIntLE(data, offset);
            int k2 = getIntLE(data, offset + 4);
            int k3 = getIntLE(data, offset + 8);
            int k4 = getIntLE(data, offset + 12);

            k1 *= C1_X86;
            k1 = Integer.rotateLeft(k1, 15);
            k1 *= C2_X86;
            h1 ^= k1;

            h1 = Integer.rotateLeft(h1, 19);
            h1 += h2;
            h1 = h1 * 5 + 0x561ccd1b;

            k2 *= C2_X86;
            k2 = Integer.rotateLeft(k2, 16);
            k2 *= C3_X86;
            h2 ^= k2;

            h2 = Integer.rotateLeft(h2, 17);
            h2 += h3;
            h2 = h2 * 5 + 0x0bcaa747;

            k3 *= C3_X86;
            k3 = Integer.rotateLeft(k3, 17);
            k3 *= C4_X86;
            h3 ^= k3;

            h3 = Integer.rotateLeft(h3, 15);
            h3 += h4;
            h3 = h3 * 5 + 0x96cd1c35;

            k4 *= C4_X86;
            k4 = Integer.rotateLeft(k4, 18);
            k4 *= C1_X86;
            h4 ^= k4;

            h4 = Integer.rotateLeft(h4, 13);
            h4 += h1;
            h4 = h4 * 5 + 0x32ac3b17;
        }

        int tail = nblocks * 16;

        int k1 = 0, k2 = 0, k3 = 0, k4 = 0;

        switch (data.length & 15) {

            case 15: k4 ^= (data[tail + 14] & 0xff) << 16;
            case 14: k4 ^= (data[tail + 13] & 0xff) << 8;
            case 13:
                k4 ^= data[tail + 12] & 0xff;
                k4 *= C4_X86;
                k4 = Integer.rotateLeft(k4, 18);
                k4 *= C1_X86;
                h4 ^= k4;

            case 12: k3 ^= (data[tail + 11] & 0xff) << 24;
            case 11: k3 ^= (data[tail + 10] & 0xff) << 16;
            case 10: k3 ^= (data[tail + 9] & 0xff) << 8;
            case 9:
                k3 ^= data[tail + 8] & 0xff;
                k3 *= C3_X86;
                k3 = Integer.rotateLeft(k3, 17);
                k3 *= C4_X86;
                h3 ^= k3;

            case 8: k2 ^= (data[tail + 7] & 0xff) << 24;
            case 7: k2 ^= (data[tail + 6] & 0xff) << 16;
            case 6: k2 ^= (data[tail + 5] & 0xff) << 8;
            case 5:
                k2 ^= data[tail + 4] & 0xff;
                k2 *= C2_X86;
                k2 = Integer.rotateLeft(k2, 16);
                k2 *= C3_X86;
                h2 ^= k2;

            case 4: k1 ^= (data[tail + 3] & 0xff) << 24;
            case 3: k1 ^= (data[tail + 2] & 0xff) << 16;
            case 2: k1 ^= (data[tail + 1] & 0xff) << 8;
            case 1:
                k1 ^= data[tail] & 0xff;
                k1 *= C1_X86;
                k1 = Integer.rotateLeft(k1, 15);
                k1 *= C2_X86;
                h1 ^= k1;
        }

        h1 ^= data.length;
        h2 ^= data.length;
        h3 ^= data.length;
        h4 ^= data.length;

        h1 += h2 + h3 + h4;
        h2 += h1;
        h3 += h1;
        h4 += h1;

        h1 = fmix32(h1);
        h2 = fmix32(h2);
        h3 = fmix32(h3);
        h4 = fmix32(h4);

        h1 += h2 + h3 + h4;
        h2 += h1;
        h3 += h1;
        h4 += h1;

        return new int[]{h1, h2, h3, h4};
    }

    // -----------------------------------------
    // MurmurHash3 x64 128-bit
    // -----------------------------------------

    public static long[] hash128x64(byte[] data, int seed) {

        long h1 = seed & 0xffffffffL;
        long h2 = seed & 0xffffffffL;

        int nblocks = data.length / 16;

        for (int i = 0; i < nblocks; i++) {

            int offset = i * 16;

            long k1 = getLongLE(data, offset);
            long k2 = getLongLE(data, offset + 8);

            k1 *= C1_X64;
            k1 = Long.rotateLeft(k1, 31);
            k1 *= C2_X64;
            h1 ^= k1;

            h1 = Long.rotateLeft(h1, 27);
            h1 += h2;
            h1 = h1 * 5 + 0x52dce729;

            k2 *= C2_X64;
            k2 = Long.rotateLeft(k2, 33);
            k2 *= C1_X64;
            h2 ^= k2;

            h2 = Long.rotateLeft(h2, 31);
            h2 += h1;
            h2 = h2 * 5 + 0x38495ab5;
        }

        int tail = nblocks * 16;

        long k1 = 0;
        long k2 = 0;

        switch (data.length & 15) {

            case 15: k2 ^= (data[tail + 14] & 0xffL) << 48;
            case 14: k2 ^= (data[tail + 13] & 0xffL) << 40;
            case 13: k2 ^= (data[tail + 12] & 0xffL) << 32;
            case 12: k2 ^= (data[tail + 11] & 0xffL) << 24;
            case 11: k2 ^= (data[tail + 10] & 0xffL) << 16;
            case 10: k2 ^= (data[tail + 9] & 0xffL) << 8;
            case 9:
                k2 ^= data[tail + 8] & 0xffL;
                k2 *= C2_X64;
                k2 = Long.rotateLeft(k2, 33);
                k2 *= C1_X64;
                h2 ^= k2;

            case 8: k1 ^= (data[tail + 7] & 0xffL) << 56;
            case 7: k1 ^= (data[tail + 6] & 0xffL) << 48;
            case 6: k1 ^= (data[tail + 5] & 0xffL) << 40;
            case 5: k1 ^= (data[tail + 4] & 0xffL) << 32;
            case 4: k1 ^= (data[tail + 3] & 0xffL) << 24;
            case 3: k1 ^= (data[tail + 2] & 0xffL) << 16;
            case 2: k1 ^= (data[tail + 1] & 0xffL) << 8;
            case 1:
                k1 ^= data[tail] & 0xffL;
                k1 *= C1_X64;
                k1 = Long.rotateLeft(k1, 31);
                k1 *= C2_X64;
                h1 ^= k1;
        }

        h1 ^= data.length;
        h2 ^= data.length;

        h1 += h2;
        h2 += h1;

        h1 = fmix64(h1);
        h2 = fmix64(h2);

        h1 += h2;
        h2 += h1;

        return new long[]{h1, h2};
    }

    // -----------------------------------------
    // Convenience method: first 64 bits
    // -----------------------------------------

    public static long hash64(byte[] data, int seed) {
        return hash128x64(data, seed)[0];
    }
}
