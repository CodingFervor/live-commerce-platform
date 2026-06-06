package com.live.common.core.util;

import cn.hutool.crypto.symmetric.AES;
import cn.hutool.core.util.HexUtil;

public class AESUtil {

    private static final byte[] DEFAULT_KEY = HexUtil.decodeHex("0123456789abcdef0123456789abcdef");
    private static final AES AES_ENGINE = new AES(DEFAULT_KEY);

    public static String encrypt(String plainText) {
        return AES_ENGINE.encryptHex(plainText);
    }

    public static String decrypt(String cipherText) {
        return AES_ENGINE.decryptStr(cipherText);
    }
}
