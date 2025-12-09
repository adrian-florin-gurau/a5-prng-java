import java.util.BitSet;

public class A5 {
    public static final int R1_length = 19;
    public static final int R2_length = 22;
    public static final int R3_length = 23;
    public static final int R_length = R1_length + R2_length + R3_length;

    public static int R1_offset = 0;
    public static int R2_offset = R1_offset + R1_length;
    public static int R3_offset = R2_offset + R2_length;

    public static final int[] R1_tapBits = { 18, 17, 16, 13 };
    public static final int[] R2_tapBits = { 21, 20 };
    public static final int[] R3_tapBits = { 22, 21, 20, 7 };

    public static String toHexString(BitSet bitSet, int length) {
        if (length % 8 != 0) {
            throw new RuntimeException("Can't convert bitset to hex string.");
        }
        byte[] bytes = new byte[length / 8];
        for (int i = 0; i < length; i += 8) {
            byte B = 0;
            for (int j = 0; j < 8; j++) {
                if (bitSet.get(i + j)) {
                    B |= (byte) (1 << (7 - j));
                }
            }
            bytes[i / 8] = B;
        }
        StringBuilder sb = new StringBuilder();
        for(byte B : bytes)
        {
            sb.append(String.format("%02X", B));
        }
        return sb.toString();
    }

    public static void initialiseBitSet(BitSet bitSet, BitSet bits, int length) {
        for (int i = 0; i < length; i++) {
            bitSet.set(i, bits.get(i));
        }
    }

    public static String printBitSet(BitSet bitSet, int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(bitSet.get(i) ? "1" : "0");
        }
        return sb.toString();
    }

    public static boolean runRegisterTapSequence(BitSet bitSet, int registerLength, int registerOffset, int[] registerTapBits) {
        boolean result = false;
        for (int registerTapBit : registerTapBits) {
            boolean tapBit = bitSet.get(registerOffset + registerTapBit);
            result ^= tapBit;
        }
        return result;
    }

    public static boolean shiftRegister(BitSet bitSet, int registerLength, int registerOffset, boolean tapBit) {
        boolean result = bitSet.get(registerOffset);
        for (int i = registerOffset; i < registerOffset + registerLength - 1; i++) {
            bitSet.set(i, bitSet.get(i + 1));
        }
        bitSet.set(registerOffset + registerLength - 1, tapBit);
        return result;
    }

    public static BitSet runA5(int noOfIterations, BitSet bitSet) {
        BitSet sequence = new BitSet(noOfIterations);
        for (int i = 0; i < noOfIterations; i++) {
            boolean t1 = runRegisterTapSequence(bitSet, R1_length, R1_offset, R1_tapBits);
            boolean t2 = runRegisterTapSequence(bitSet, R2_length, R2_offset, R2_tapBits);
            boolean t3 = runRegisterTapSequence(bitSet, R3_length, R3_offset, R3_tapBits);
            boolean r1 = shiftRegister(bitSet, R1_length, R1_offset, t1);
            boolean r2 = shiftRegister(bitSet, R2_length, R2_offset, t2);
            boolean r3 = shiftRegister(bitSet, R3_length, R3_offset, t3);
            boolean r = r1 ^ r2 ^ r3;
            sequence.set(i, r);
        }
        return sequence;
    }

    public static void main(String[] args) {
        BitSet bitSet = new BitSet(R_length);
        byte[] seed = {(byte)0x55, (byte)0x0F, (byte)0xF0, (byte)0xAA, (byte)0x55, (byte)0x0F, (byte)0xF0, (byte)0xAA};
        int seedLength = seed.length * 8;
        initialiseBitSet(bitSet, BitSet.valueOf(seed), seedLength);
        System.out.println("BITSET (binary): " + printBitSet(bitSet, R_length));
        System.out.println("BITSET (hexa with padding): " + toHexString(bitSet, R_length));

        // MSB-first
        int noOfIterations = 100;
        BitSet A5 = runA5(noOfIterations, bitSet);
        System.out.println("A5/1-s MSB (binary): " + printBitSet(A5, noOfIterations));
        int paddedLength = ((noOfIterations + 7) / 8) * 8;
        BitSet padded = A5.get(0, paddedLength);
        System.out.println("A5/1-s MSB (hexa with padding): " + toHexString(padded, paddedLength));

        //LSB-first
        R3_offset = 0;
        R2_offset = R3_offset + R3_length;
        R1_offset = R2_offset + R2_length;
        int noOfIterations1 = 100;
        BitSet A51 = runA5(noOfIterations1, bitSet);
        System.out.println("A5/1-s LSB (binary): " + printBitSet(A51, noOfIterations1));
        int paddedLength1 = ((noOfIterations1 + 7) / 8) * 8;
        BitSet padded1 = A51.get(0, paddedLength1);
        System.out.println("A5/1-s LSB (hexa with padding): " + toHexString(padded1, paddedLength1));
    }
}