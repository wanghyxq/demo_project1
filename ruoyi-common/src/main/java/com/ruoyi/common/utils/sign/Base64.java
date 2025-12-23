package com.ruoyi.common.utils.sign;

/**
 * Base64工具类
 * 
 * @author ruoyi
 */
public final class Base64
{
    static private final int     BASELENGTH           = 128;
    static private final int     LOOKUPLENGTH         = 64;
    static private final int     TWENTYFOURBITGROUP   = 24;
    static private final int     EIGHTBIT             = 8;
    static private final int     SIXTEENBIT           = 16;
    static private final int     FOURBYTE             = 4;
    static private final int     SIGN                 = -128;
    static private final char    PAD                  = '=';
    static final private byte[]  base64Alphabet       = new byte[BASELENGTH];
    static final private char[]  lookUpBase64Alphabet = new char[LOOKUPLENGTH];

    static
    {
        for (int i = 0; i < BASELENGTH; ++i)
        {
            base64Alphabet[i] = -1;
        }
        for (int i = 'Z'; i >= 'A'; i--)
        {
            base64Alphabet[i] = (byte) (i - 'A');
        }
        for (int i = 'z'; i >= 'a'; i--)
        {
            base64Alphabet[i] = (byte) (i - 'a' + 26);
        }

        for (int i = '9'; i >= '0'; i--)
        {
            base64Alphabet[i] = (byte) (i - '0' + 52);
        }

        base64Alphabet['+'] = 62;
        base64Alphabet['/'] = 63;

        for (int i = 0; i <= 25; i++)
        {
            lookUpBase64Alphabet[i] = (char) ('A' + i);
        }

        for (int i = 26, j = 0; i <= 51; i++, j++)
        {
            lookUpBase64Alphabet[i] = (char) ('a' + j);
        }

        for (int i = 52, j = 0; i <= 61; i++, j++)
        {
            lookUpBase64Alphabet[i] = (char) ('0' + j);
        }
        lookUpBase64Alphabet[62] = (char) '+';
        lookUpBase64Alphabet[63] = (char) '/';
    }

    private static boolean isWhiteSpace(char octect)
    {
        return (octect == 0x20 || octect == 0xd || octect == 0xa || octect == 0x9);
    }

    private static boolean isPad(char octect)
    {
        return (octect == PAD);
    }

    private static boolean isData(char octect)
    {
        return (octect < BASELENGTH && base64Alphabet[octect] != -1);
    }

    /**
     * Encodes hex octects into Base64
     *
     * @param binaryData Array containing binaryData
     * @return Encoded Base64 array
     */
    public static String encode(byte[] binaryData)
    {
        if (binaryData == null)
        {
            return null;
        }

        int lengthDataBits = binaryData.length * EIGHTBIT;
        if (lengthDataBits == 0)
        {
            return "";
        }

        int fewerThan24bits = lengthDataBits % TWENTYFOURBITGROUP;
        int numberTriplets = lengthDataBits / TWENTYFOURBITGROUP;
        int numberQuartet = fewerThan24bits != 0 ? numberTriplets + 1 : numberTriplets;
        char encodedData[] = null;

        encodedData = new char[numberQuartet * 4];

        byte k = 0, l = 0, b1 = 0, b2 = 0, b3 = 0;

        int encodedIndex = 0;
        int dataIndex = 0;

        // 处理完整的24位三元组
        encodedIndex = encodeCompleteTriplets(binaryData, numberTriplets, encodedData, encodedIndex, dataIndex);

        // 处理剩余不足24位的情况
        encodeRemainingBits(binaryData, fewerThan24bits, encodedData, encodedIndex, numberTriplets);

        return new String(encodedData);
    }

    /**
     * 处理完整的24位三元组
     */
    private static int encodeCompleteTriplets(byte[] binaryData, int numberTriplets,
                                              char[] encodedData, int encodedIndex, int dataIndex) {
        for (int i = 0; i < numberTriplets; i++) {
            byte b1 = binaryData[dataIndex++];
            byte b2 = binaryData[dataIndex++];
            byte b3 = binaryData[dataIndex++];

            byte k = (byte) (b1 & 0x03);
            byte l = (byte) (b2 & 0x0f);

            // 计算6位值（内联保留位运算逻辑）
            byte val1 = ((b1 & SIGN) == 0) ? (byte) (b1 >> 2) : (byte) ((b1 >> 2) ^ 0xc0);
            byte val2 = ((b2 & SIGN) == 0) ? (byte) (b2 >> 4) : (byte) ((b2 >> 4) ^ 0xf0);
            byte val3 = ((b3 & SIGN) == 0) ? (byte) (b3 >> 6) : (byte) ((b3 >> 6) ^ 0xfc);

            encodedData[encodedIndex++] = lookUpBase64Alphabet[val1];
            encodedData[encodedIndex++] = lookUpBase64Alphabet[val2 | (k << 4)];
            encodedData[encodedIndex++] = lookUpBase64Alphabet[(l << 2) | val3];
            encodedData[encodedIndex++] = lookUpBase64Alphabet[b3 & 0x3f];
        }
        return encodedIndex;
    }

    /**
     * 处理剩余不足24位的情况（8位或16位）
     */
    private static void encodeRemainingBits(byte[] binaryData, int fewerThan24bits,
                                            char[] encodedData, int encodedIndex, int numberTriplets) {
        if (fewerThan24bits == EIGHTBIT) {
            byte b1 = binaryData[numberTriplets * 3];
            byte k = (byte) (b1 & 0x03);
            byte val1 = ((b1 & SIGN) == 0) ? (byte) (b1 >> 2) : (byte) ((b1 >> 2) ^ 0xc0);

            encodedData[encodedIndex] = lookUpBase64Alphabet[val1];
            encodedData[encodedIndex + 1] = lookUpBase64Alphabet[k << 4];
            encodedData[encodedIndex + 2] = PAD;
            encodedData[encodedIndex + 3] = PAD;
        } else if (fewerThan24bits == SIXTEENBIT) {
            byte b1 = binaryData[numberTriplets * 3];
            byte b2 = binaryData[numberTriplets * 3 + 1];
            byte l = (byte) (b2 & 0x0f);
            byte k = (byte) (b1 & 0x03);

            byte val1 = ((b1 & SIGN) == 0) ? (byte) (b1 >> 2) : (byte) ((b1 >> 2) ^ 0xc0);
            byte val2 = ((b2 & SIGN) == 0) ? (byte) (b2 >> 4) : (byte) ((b2 >> 4) ^ 0xf0);

            encodedData[encodedIndex] = lookUpBase64Alphabet[val1];
            encodedData[encodedIndex + 1] = lookUpBase64Alphabet[val2 | (k << 4)];
            encodedData[encodedIndex + 2] = lookUpBase64Alphabet[l << 2];
            encodedData[encodedIndex + 3] = PAD;
        }
    }

    /**
     * Decodes Base64 data into octects
     *
     * @param encoded string containing Base64 data
     * @return Array containind decoded data.
     */
    public static byte[] decode(String encoded)
    {
        if (encoded == null)
        {
            return null;
        }

        char[] base64Data = encoded.toCharArray();
        // remove white spaces
        int len = removeWhiteSpace(base64Data);

        if (len % FOURBYTE != 0)
        {
            return null;// should be divisible by four
        }

        int numberQuadruple = (len / FOURBYTE);

        if (numberQuadruple == 0)
        {
            return new byte[0];
        }

        byte[] decodedData = new byte[numberQuadruple * 3];
        int encodedIndex = 0;
        int dataIndex = 0;

        decodedData = new byte[(numberQuadruple) * 3];

        // 处理除最后一个外的所有四元组
        encodedIndex = processFullQuadruples(base64Data, numberQuadruple, decodedData, encodedIndex, dataIndex);
        if (encodedIndex == -1) {
            return null; // 验证失败
        }

        // 处理最后一个四元组（可能包含填充符）
        return processLastQuadruple(base64Data, numberQuadruple, decodedData, encodedIndex, dataIndex);
    }

    /**
     * 处理完整的四元组（除最后一个外）
     */
    private static int processFullQuadruples(char[] base64Data, int numberQuadruple,
                                             byte[] decodedData, int encodedIndex, int dataIndex) {
        for (int i = 0; i < numberQuadruple - 1; i++) {
            // 验证四元组中的每个字符都是有效数据
            char d1 = base64Data[dataIndex++];
            char d2 = base64Data[dataIndex++];
            char d3 = base64Data[dataIndex++];
            char d4 = base64Data[dataIndex++];
            if (!isData(d1) || !isData(d2) || !isData(d3) || !isData(d4)) {
                return -1; // 验证失败标记
            }

            // 解码并填充数据
            byte b1 = base64Alphabet[d1];
            byte b2 = base64Alphabet[d2];
            byte b3 = base64Alphabet[d3];
            byte b4 = base64Alphabet[d4];

            decodedData[encodedIndex++] = (byte) (b1 << 2 | b2 >> 4);
            decodedData[encodedIndex++] = (byte) (((b2 & 0xf) << 4) | ((b3 >> 2) & 0xf));
            decodedData[encodedIndex++] = (byte) (b3 << 6 | b4);
        }
        return encodedIndex;
    }

    /**
     * 处理最后一个四元组（可能包含填充符）
     */
    private static byte[] processLastQuadruple(char[] base64Data, int numberQuadruple,
                                               byte[] decodedData, int encodedIndex, int dataIndex) {
        // 读取最后一个四元组的前两个字符并验证
        char d1 = base64Data[dataIndex++];
        char d2 = base64Data[dataIndex++];
        if (!isData(d1) || !isData(d2)) {
            return null;
        }

        byte b1 = base64Alphabet[d1];
        byte b2 = base64Alphabet[d2];
        char d3 = base64Data[dataIndex++];
        char d4 = base64Data[dataIndex++];

        // 处理包含填充符的情况
        if (!isData(d3) || !isData(d4)) {
            return handlePaddedCase(b1, b2, d3, d4, decodedData, numberQuadruple);
        }

        // 无填充符的完整四元组
        byte b3 = base64Alphabet[d3];
        byte b4 = base64Alphabet[d4];
        decodedData[encodedIndex++] = (byte) (b1 << 2 | b2 >> 4);
        decodedData[encodedIndex++] = (byte) (((b2 & 0xf) << 4) | ((b3 >> 2) & 0xf));
        decodedData[encodedIndex++] = (byte) (b3 << 6 | b4);

        return decodedData;
    }

    /**
     * 处理包含填充符的特殊情况
     */
    private static byte[] handlePaddedCase(byte b1, byte b2, char d3, char d4,
                                           byte[] decodedData, int numberQuadruple) {
        // 两个填充符的情况
        if (isPad(d3) && isPad(d4)) {
            if ((b2 & 0xf) != 0) {
                return null; // 最后4位必须为0
            }
            byte[] tmp = new byte[(numberQuadruple - 1) * 3 + 1];
            System.arraycopy(decodedData, 0, tmp, 0, (numberQuadruple - 1) * 3);
            tmp[tmp.length - 1] = (byte) (b1 << 2 | b2 >> 4);
            return tmp;
        }

        // 仅最后一个是填充符的情况
        if (!isPad(d3) && isPad(d4)) {
            byte b3 = base64Alphabet[d3];
            if ((b3 & 0x3) != 0) {
                return null; // 最后2位必须为0
            }
            byte[] tmp = new byte[(numberQuadruple - 1) * 3 + 2];
            System.arraycopy(decodedData, 0, tmp, 0, (numberQuadruple - 1) * 3);
            tmp[tmp.length - 2] = (byte) (b1 << 2 | b2 >> 4);
            tmp[tmp.length - 1] = (byte) (((b2 & 0xf) << 4) | ((b3 >> 2) & 0xf));
            return tmp;
        }

        // 其他无效填充情况
        return null;
    }

    /**
     * remove WhiteSpace from MIME containing encoded Base64 data.
     *
     * @param data the byte array of base64 data (with WS)
     * @return the new length
     */
    private static int removeWhiteSpace(char[] data)
    {
        if (data == null)
        {
            return 0;
        }

        // count characters that's not whitespace
        int newSize = 0;
        int len = data.length;
        for (int i = 0; i < len; i++)
        {
            if (!isWhiteSpace(data[i]))
            {
                data[newSize++] = data[i];
            }
        }
        return newSize;
    }
}
