/*  
    Copyright (c) 2008-2014 Petr Svenda <petr@svenda.com>

     LICENSE TERMS

     The free distribution and use of this software in both source and binary
     form is allowed (with or without changes) provided that:

       1. distributions of this source code include the above copyright
          notice, this list of conditions and the following disclaimer;

       2. distributions in binary form include the above copyright
          notice, this list of conditions and the following disclaimer
          in the documentation and/or other associated materials;

       3. the copyright holder's name is not used to endorse products
          built using this software without specific written permission.

     ALTERNATIVELY, provided that this notice is retained in full, this product
     may be distributed under the terms of the GNU General Public License (GPL),
     in which case the provisions of the GPL apply INSTEAD OF those given above.

     DISCLAIMER

     This software is provided 'as is' with no explicit or implied warranties
     in respect of its properties, including, but not limited to, correctness
     and/or fitness for purpose.

    Please, report any bugs to author <petr@svenda.com>
/**/

package algtestjclient;

/* Import 'ALGTEST_JCLIENT_VERSION' variable - possibly replace with actual import of those variables later? */
import algtest.Consts;
import algtest.JCConsts;
import cardTools.Util;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;
import javacard.framework.ISO7816;
import javax.smartcardio.CardTerminal;
import javax.smartcardio.ResponseAPDU;

/**
 * AlgTest class to test smart card supported algorithms using multiple APDU's each testing one algorithm.
 * Requires 'AlgTestSinglePerApdu' applet installed on card.
 * Supports running without connected card using jCardSim. (www.jcardsim.org)
 * @author lukas.srom, github.com/petrs
 * @version 1.0
 */
public class SingleModeTest {
    public static CardMngr cardManager = null;
    
    /* Argument constants for choosing algorithm to test. */
    public static final String TEST_ALL_ALGORITHMS = "ALL_ALGS";
    
    public static final String TEST_CLASS_CIPHER = "CLASS_CIPHER";
    public static final String TEST_CLASS_CHECKSUM = "CLASS_CHECKSUM";
    public static final String TEST_CLASS_SIGNATURE = "CLASS_SIGNATURE";
    public static final String TEST_CLASS_KEYBUILDER = "CLASS_KEYBUILDER";
    public static final String TEST_CLASS_MESSAGEDIGEST = "CLASS_MESSAGEDIGEST";
    public static final String TEST_CLASS_OWNERPINBUILDER = "CLASS_OWNERPINBUILDER";
    public static final String TEST_CLASS_RANDOMDATA = "CLASS_RANDOMDATA";
    public static final String TEST_CLASS_KEYAGREEMENT = "CLASS_KEYAGREEMENT";
    public static final String TEST_CLASS_KEYPAIR_ALG_RSA = "CLASS_KEYPAIR_ALG_RSA";
    public static final String TEST_CLASS_KEYPAIR_ALG_RSA_CRT = "CLASS_KEYPAIR_ALG_RSA_CRT";
    public static final String TEST_CLASS_KEYPAIR_ALG_DSA = "CLASS_KEYPAIR_ALG_DSA";
    public static final String TEST_CLASS_KEYPAIR_ALG_EC_F2M = "CLASS_KEYPAIR_ALG_EC_F2M";
    public static final String TEST_CLASS_KEYPAIR_ALG_EC_FP = "CLASS_KEYPAIR_ALG_EC_FP";
    public static final String TEST_RSA_PUBLIC_EXPONENT_SUPPORT = "RSA_PUBLIC_EXP";
    
    /* APDU auxiliary variables. */
    public static final byte OFFSET_CLA = 0x00;
    public static final byte OFFSET_INS = 0x01;
    public static final byte OFFSET_P1 = 0x02;
    public static final byte OFFSET_P2 = 0x03;
    public static final byte OFFSET_LC = 0x04;
    public static final byte OFFSET_DATA = 0x05;
    public static final byte HEADER_LENGTH = 0x05;
    

    
    /* Response values - send back by on card application as response to command APDU. */
    public static final short   UNKNOWN_ERROR       = -1;
    public static final short   SUPP_ALG_SUPPORTED  = 0;
    public static final short 	ILLEGAL_USE         = 5;
    public static final short 	ILLEGAL_VALUE       = 1;
    public static final short 	INVALID_INIT        = 4;
    public static final short 	NO_SUCH_ALGORITHM   = 3;
    public static final short 	UNINITIALIZED_KEY   = 2; 
    
    
    public static final String SIGNATURE_STR[] = {"javacard.crypto.Signature", 
        "ALG_DES_MAC4_NOPAD#&le;2.1", "ALG_DES_MAC8_NOPAD#&le;2.1", 
        "ALG_DES_MAC4_ISO9797_M1#&le;2.1", "ALG_DES_MAC8_ISO9797_M1#&le;2.1", "ALG_DES_MAC4_ISO9797_M2#&le;2.1", "ALG_DES_MAC8_ISO9797_M2#&le;2.1", 
        "ALG_DES_MAC4_PKCS5#&le;2.1", "ALG_DES_MAC8_PKCS5#&le;2.1", "ALG_RSA_SHA_ISO9796#&le;2.1", "ALG_RSA_SHA_PKCS1#&le;2.1", "ALG_RSA_MD5_PKCS1#&le;2.1", 
        "ALG_RSA_RIPEMD160_ISO9796#&le;2.1", "ALG_RSA_RIPEMD160_PKCS1#&le;2.1", "ALG_DSA_SHA#&le;2.1", "ALG_RSA_SHA_RFC2409#&le;2.1", 
        "ALG_RSA_MD5_RFC2409#&le;2.1", "ALG_ECDSA_SHA#2.2.0", "ALG_AES_MAC_128_NOPAD#2.2.0", "ALG_DES_MAC4_ISO9797_1_M2_ALG3#2.2.0", 
        "ALG_DES_MAC8_ISO9797_1_M2_ALG3#2.2.0", "ALG_RSA_SHA_PKCS1_PSS#2.2.0", "ALG_RSA_MD5_PKCS1_PSS#2.2.0", "ALG_RSA_RIPEMD160_PKCS1_PSS#2.2.0", 
        // 2.2.2
        "ALG_HMAC_SHA1#2.2.2", "ALG_HMAC_SHA_256#2.2.2", "ALG_HMAC_SHA_384#2.2.2", "ALG_HMAC_SHA_512#2.2.2", "ALG_HMAC_MD5#2.2.2", "ALG_HMAC_RIPEMD160#2.2.2", 
        "ALG_RSA_SHA_ISO9796_MR#2.2.2", "ALG_RSA_RIPEMD160_ISO9796_MR#2.2.2", "ALG_SEED_MAC_NOPAD#2.2.2", 
        //3.0.1
        "ALG_ECDSA_SHA_256#3.0.1", "ALG_ECDSA_SHA_384#3.0.1", "ALG_AES_MAC_192_NOPAD#3.0.1", "ALG_AES_MAC_256_NOPAD#3.0.1", "ALG_ECDSA_SHA_224#3.0.1", "ALG_ECDSA_SHA_512#3.0.1", 
        "ALG_RSA_SHA_224_PKCS1#3.0.1", "ALG_RSA_SHA_256_PKCS1#3.0.1", "ALG_RSA_SHA_384_PKCS1#3.0.1", "ALG_RSA_SHA_512_PKCS1#3.0.1", 
        "ALG_RSA_SHA_224_PKCS1_PSS#3.0.1", "ALG_RSA_SHA_256_PKCS1_PSS#3.0.1", "ALG_RSA_SHA_384_PKCS1_PSS#3.0.1", "ALG_RSA_SHA_512_PKCS1_PSS#3.0.1",
        //3.0.4
        "ALG_DES_MAC4_ISO9797_1_M1_ALG3#3.0.4", "ALG_DES_MAC8_ISO9797_1_M1_ALG3#3.0.4",
        //3.0.5
        "ALG_AES_CMAC_128#3.0.5"
    };
    public static final int SIGNATURE_STR_LAST_INDEX = JCConsts.Signature_ALG_AES_CMAC_128;
    
    
    public static final Map<Integer, String> MODULAR_SIG_CIPHER_STR_MAP; 
    static {
        MODULAR_SIG_CIPHER_STR_MAP = new HashMap<>();
        //3.0.4
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_DES_MAC4), "SIG_CIPHER_DES_MAC4#3.0.4");
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_DES_MAC8), "SIG_CIPHER_DES_MAC8#3.0.4");
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_RSA), "SIG_CIPHER_RSA#3.0.4");
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_DSA), "SIG_CIPHER_DSA#3.0.4");
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_ECDSA), "SIG_CIPHER_ECDSA#3.0.4");
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_AES_MAC128), "SIG_CIPHER_AES_MAC128#3.0.4");
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_HMAC), "SIG_CIPHER_HMAC#3.0.4");
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_KOREAN_SEED_MAC), "SIG_CIPHER_KOREAN_SEED_MAC#3.0.4");
        //3.0.5
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_ECDSA_PLAIN), "SIG_CIPHER_ECDSA_PLAIN#3.0.5");
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_AES_CMAC128), "SIG_CIPHER_AES_CMAC128#3.0.5");
        //3.1
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_SM2), "SIG_CIPHER_SM2#3.1");
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_SM4_MAC128), "SIG_CIPHER_SM4_MAC128#3.1");
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_EDDSA), "SIG_CIPHER_EDDSA#3.1");
        MODULAR_SIG_CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Signature_SIG_CIPHER_EDDSAPH), "SIG_CIPHER_EDDSAPH#3.1");
    }
    
    
    public static final String CIPHER_STR[] = {"javacardx.crypto.Cipher", 
        "ALG_DES_CBC_NOPAD#&le;2.1", "ALG_DES_CBC_ISO9797_M1#&le;2.1", "ALG_DES_CBC_ISO9797_M2#&le;2.1", "ALG_DES_CBC_PKCS5#&le;2.1", 
        "ALG_DES_ECB_NOPAD#&le;2.1", "ALG_DES_ECB_ISO9797_M1#&le;2.1", "ALG_DES_ECB_ISO9797_M2#&le;2.1", "ALG_DES_ECB_PKCS5#&le;2.1",
        "ALG_RSA_ISO14888#&le;2.1", "ALG_RSA_PKCS1#&le;2.1", "ALG_RSA_ISO9796#&le;2.1", 
        //2.1.1
        "ALG_RSA_NOPAD#2.1.1", 
        //2.2.0
        "ALG_AES_BLOCK_128_CBC_NOPAD#2.2.0", "ALG_AES_BLOCK_128_ECB_NOPAD#2.2.0", "ALG_RSA_PKCS1_OAEP#2.2.0", 
        //2.2.2
        "ALG_KOREAN_SEED_ECB_NOPAD#2.2.2", "ALG_KOREAN_SEED_CBC_NOPAD#2.2.2",
        //3.0.1
        "ALG_AES_BLOCK_192_CBC_NOPAD#3.0.1", "ALG_AES_BLOCK_192_ECB_NOPAD#3.0.1", "ALG_AES_BLOCK_256_CBC_NOPAD#3.0.1", "ALG_AES_BLOCK_256_ECB_NOPAD#3.0.1", 
        "ALG_AES_CBC_ISO9797_M1#3.0.1", "ALG_AES_CBC_ISO9797_M2#3.0.1", "ALG_AES_CBC_PKCS5#3.0.1", "ALG_AES_ECB_ISO9797_M1#3.0.1", "ALG_AES_ECB_ISO9797_M2#3.0.1", "ALG_AES_ECB_PKCS5#3.0.1",
        //3.1
        "ALG_AES_CFB#3.1", "ALG_AES_XTS#3.1",
    }; 
    public static final int CIPHER_STR_LAST_INDEX = JCConsts.Cipher_ALG_AES_XTS;
    
    public static final Map<Integer, String> CIPHER_STR_MAP;
    static {
        CIPHER_STR_MAP = new HashMap<>();
        //3.0.5
        CIPHER_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_ALG_AES_CTR), "ALG_AES_CTR#3.0.5"); 
    }

    public static final Map<Integer, String> MODULAR_CIPHER_CIPHERALG_STR_MAP; 
    static {
        MODULAR_CIPHER_CIPHERALG_STR_MAP = new HashMap<>();
        //3.0.4
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_AES_CBC), "CIPHER_AES_CBC#3.0.4");
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_AES_ECB), "CIPHER_AES_ECB#3.0.4");
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_DES_CBC), "CIPHER_DES_CBC#3.0.4");
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_DES_ECB), "CIPHER_DES_ECB#3.0.4");
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_KOREAN_SEED_CBC), "CIPHER_KOREAN_SEED_CBC#3.0.4");
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_KOREAN_SEED_ECB), "CIPHER_KOREAN_SEED_ECB#3.0.4");
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_RSA), "CIPHER_RSA#3.0.4");
        //3.1
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_AES_CTR), "CIPHER_AES_CTR#3.1");
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_AES_CFB), "CIPHER_AES_CFB#3.1");
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_AES_XTS), "CIPHER_AES_XTS#3.1");
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_SM4_ECB), "CIPHER_SM4_ECB#3.1");
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_SM4_CBC), "CIPHER_SM4_CBC#3.1");
        MODULAR_CIPHER_CIPHERALG_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_CIPHER_SM2), "CIPHER_SM2#3.1");
    }
    public static final Map<Integer, String> MODULAR_CIPHER_CIPHERPAD_STR_MAP; 
    static {
        MODULAR_CIPHER_CIPHERPAD_STR_MAP = new HashMap<>();
        //3.0.4
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_NULL), "PAD_NULL#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_NOPAD), "PAD_NOPAD#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_ISO9797_M1), "PAD_ISO9797_M1#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_ISO9797_M2), "PAD_ISO9797_M2#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_ISO9797_1_M1_ALG3), "PAD_ISO9797_1_M1_ALG3#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_ISO9797_1_M2_ALG3), "PAD_ISO9797_1_M2_ALG3#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS5), "PAD_PKCS5#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS1), "PAD_PKCS1#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS1_PSS), "PAD_PKCS1_PSS#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS1_OAEP), "PAD_PKCS1_OAEP#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_ISO9796), "PAD_ISO9796#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_ISO9796_MR), "PAD_ISO9796_MR#3.0.4");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_RFC2409), "PAD_RFC2409#3.0.4");

        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS1_OAEP_SHA224), "PAD_PKCS1_OAEP_SHA224#3.0.5");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS1_OAEP_SHA256), "PAD_PKCS1_OAEP_SHA256#3.0.5");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS1_OAEP_SHA384), "PAD_PKCS1_OAEP_SHA384#3.0.5");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS1_OAEP_SHA512), "PAD_PKCS1_OAEP_SHA512#3.0.5");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS1_OAEP_SHA3_224), "PAD_PKCS1_OAEP_SHA3_224#3.0.5");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS1_OAEP_SHA3_256), "PAD_PKCS1_OAEP_SHA3_256#3.0.5");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS1_OAEP_SHA3_384), "PAD_PKCS1_OAEP_SHA3_384#3.0.5");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_PKCS1_OAEP_SHA3_512), "PAD_PKCS1_OAEP_SHA3_512#3.0.5");

        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_ISO9796_MR_SCHEME_2), "PAD_ISO9796_MR_SCHEME_2#3.1");
        MODULAR_CIPHER_CIPHERPAD_STR_MAP.put(Integer.valueOf(JCConsts.Cipher_PAD_ISO9796_MR_SCHEME_3), "PAD_ISO9796_MR_SCHEME_3#3.1");
    }

    
    
    public static final String KEYAGREEMENT_STR[] = {"javacard.security.KeyAgreement", 
        //2.2.1
        "ALG_EC_SVDP_DH/ALG_EC_SVDP_DH_KDF#2.2.1", "ALG_EC_SVDP_DHC/ALG_EC_SVDP_DHC_KDF#2.2.1",
        //3.0.1
        //was incorrectly like this: "ALG_EC_SVDP_DH_KDF#3.0.1", "ALG_EC_SVDP_DH_PLAIN#3.0.1", "ALG_EC_SVDP_DHC_KDF#3.0.1", "ALG_EC_SVDP_DHC_PLAIN#3.0.1",
        "ALG_EC_SVDP_DH_PLAIN#3.0.1", "ALG_EC_SVDP_DHC_PLAIN#3.0.1", 
        //3.0.5    
        "ALG_EC_PACE_GM#3.0.5", "ALG_EC_SVDP_DH_PLAIN_XY#3.0.5", "ALG_DH_PLAIN#3.0.5",
        //3.1    
        "ALG_XDH#3.1", "ALG_SM2#3.1"
    };
    public static final int KEYAGREEMENT_STR_LAST_INDEX = JCConsts.KeyAgreement_ALG_SM2;
    
    public static final String BIOBUILDER_STR[] = {"javacardx.biometry.BioBuilder",
        //2.2.2
        "FACIAL_FEATURE#2.2.2", "VOICE_PRINT#2.2.2", "FINGERPRINT#2.2.2", "IRIS_SCAN#2.2.2", "RETINA_SCAN#2.2.2", "HAND_GEOMETRY#2.2.2",
        "SIGNATURE#2.2.2", "KEYSTROKES#2.2.2", "LIP_MOVEMENT#2.2.2", "THERMAL_FACE#2.2.2", "THERMAL_HAND#2.2.2", "GAIT_STYLE#2.2.2",
        "BODY_ODOR#2.2.2", "DNA_SCAN#2.2.2", "EAR_GEOMETRY#2.2.2", "FINGER_GEOMETRY#2.2.2", "PALM_GEOMETRY#2.2.2", "VEIN_PATTERN#2.2.2"
        // ommit as password has constant 31 which is not continuious with previous ones "PASSWORD#2.2.2"
    };
    
    public static final String AEADCIPHER_STR[] = {"javacardx.crypto.AEADCipher",
        //3.0.5
        "CIPHER_AES_CCM#3.0.5", "CIPHER_AES_GCM#3.0.5", "ALG_AES_CCM#3.0.5", "ALG_AES_GCM#3.0.5"
    };
    // Order follows PQC_NAMES: expanded private key, then ATTR_SEED key, for each parameter set
    public static final String PQCKEYFACTORY_STR[] = {"javacardx.security.pqc.PQCKeyFactory",
        //3.2
        "ML_KEM_512#3.2", "ML_KEM_512 ATTR_SEED#3.2", "ML_KEM_768#3.2", "ML_KEM_768 ATTR_SEED#3.2", "ML_KEM_1024#3.2", "ML_KEM_1024 ATTR_SEED#3.2",
        "ML_DSA_44#3.2", "ML_DSA_44 ATTR_SEED#3.2", "ML_DSA_65#3.2", "ML_DSA_65 ATTR_SEED#3.2", "ML_DSA_87#3.2", "ML_DSA_87 ATTR_SEED#3.2"
    };
    public static final String KEM_STR[] = {"javacardx.crypto.kem.KEM ALG_ML_KEM",
        //3.2
        "ML_KEM_512#3.2", "ML_KEM_768#3.2", "ML_KEM_1024#3.2"
    };
    public static final String SIGNATURE_MLDSA_STR[] = {"javacard.security.Signature ML-DSA",
        //3.2
        "SIG_CIPHER_ML_DSA PAD_NULL ALG_NULL#3.2", "SIG_CIPHER_ML_DSA_EXTERNAL_MU PAD_NULL ALG_NULL#3.2",
        "SIG_CIPHER_ML_DSA_EXPAND_SEED PAD_NULL ALG_NULL#3.2", "SIG_CIPHER_ML_DSA_EXTERNAL_MU_EXPAND_SEED PAD_NULL ALG_NULL#3.2"
    };    
    
    /**
     * String array used in KeyBuilder testing for printing alg names.
     */
    public static final String KEYBUILDER_STR[] = {
        "javacard.security.KeyBuilder", 
        "TYPE_DES_TRANSIENT_RESET#&le;2.1", "TYPE_DES_TRANSIENT_DESELECT#&le;2.1", "TYPE_DES LENGTH_DES#&le;2.1", "TYPE_DES LENGTH_DES3_2KEY#&le;2.1", "TYPE_DES LENGTH_DES3_3KEY#&le;2.1",
        //2.2.0
        "TYPE_AES_TRANSIENT_RESET#2.2.0", "TYPE_AES_TRANSIENT_DESELECT#2.2.0", "TYPE_AES LENGTH_AES_128#2.2.0", "TYPE_AES LENGTH_AES_192#2.2.0", "TYPE_AES LENGTH_AES_256#2.2.0",
        "TYPE_RSA_PUBLIC LENGTH_RSA_512#&le;2.1", "TYPE_RSA_PUBLIC LENGTH_RSA_736#2.2.0", "TYPE_RSA_PUBLIC LENGTH_RSA_768#2.2.0", "TYPE_RSA_PUBLIC LENGTH_RSA_896#2.2.0",
            "TYPE_RSA_PUBLIC LENGTH_RSA_1024#&le;2.1", "TYPE_RSA_PUBLIC LENGTH_RSA_1280#2.2.0", "TYPE_RSA_PUBLIC LENGTH_RSA_1536#2.2.0", "TYPE_RSA_PUBLIC LENGTH_RSA_1984#2.2.0", "TYPE_RSA_PUBLIC LENGTH_RSA_2048#&le;2.1", "TYPE_RSA_PUBLIC LENGTH_RSA_3072#never#0", "TYPE_RSA_PUBLIC LENGTH_RSA_4096#3.0.1",
        "TYPE_RSA_PRIVATE LENGTH_RSA_512#&le;2.1", "TYPE_RSA_PRIVATE LENGTH_RSA_736#2.2.0", "TYPE_RSA_PRIVATE LENGTH_RSA_768#2.2.0", "TYPE_RSA_PRIVATE LENGTH_RSA_896#2.2.0",
            "TYPE_RSA_PRIVATE LENGTH_RSA_1024#&le;2.1", "TYPE_RSA_PRIVATE LENGTH_RSA_1280#2.2.0", "TYPE_RSA_PRIVATE LENGTH_RSA_1536#2.2.0", "TYPE_RSA_PRIVATE LENGTH_RSA_1984#2.2.0", "TYPE_RSA_PRIVATE LENGTH_RSA_2048#&le;2.1", "TYPE_RSA_PRIVATE LENGTH_RSA_3072#never#0", "TYPE_RSA_PRIVATE LENGTH_RSA_4096#3.0.1", 
            "TYPE_RSA_PRIVATE_TRANSIENT_RESET#3.0.1", "TYPE_RSA_PRIVATE_TRANSIENT_DESELECT#3.0.1",
        "TYPE_RSA_CRT_PRIVATE LENGTH_RSA_512#&le;2.1", "TYPE_RSA_CRT_PRIVATE LENGTH_RSA_736#2.2.0", "TYPE_RSA_CRT_PRIVATE LENGTH_RSA_768#2.2.0", "TYPE_RSA_CRT_PRIVATE LENGTH_RSA_896#2.2.0",
            "TYPE_RSA_CRT_PRIVATE LENGTH_RSA_1024#&le;2.1", "TYPE_RSA_CRT_PRIVATE LENGTH_RSA_1280#2.2.0", "TYPE_RSA_CRT_PRIVATE LENGTH_RSA_1536#2.2.0", "TYPE_RSA_CRT_PRIVATE LENGTH_RSA_1984#2.2.0", "TYPE_RSA_CRT_PRIVATE LENGTH_RSA_2048#&le;2.1", "TYPE_RSA_CRT_PRIVATE LENGTH_RSA_3072#never#0", "TYPE_RSA_CRT_PRIVATE LENGTH_RSA_4096#3.0.1",
            "TYPE_RSA_CRT_PRIVATE_TRANSIENT_RESET#3.0.1", "TYPE_RSA_CRT_PRIVATE_TRANSIENT_DESELECT#3.0.1",
        "TYPE_DSA_PRIVATE LENGTH_DSA_512#&le;2.1", "TYPE_DSA_PRIVATE LENGTH_DSA_768#&le;2.1", "TYPE_DSA_PRIVATE LENGTH_DSA_1024#&le;2.1", "TYPE_DSA_PRIVATE_TRANSIENT_RESET#3.0.1", "TYPE_DSA_PRIVATE_TRANSIENT_DESELECT#3.0.1", 
        "TYPE_DSA_PUBLIC LENGTH_DSA_512#&le;2.1", "TYPE_DSA_PUBLIC LENGTH_DSA_768#&le;2.1", "TYPE_DSA_PUBLIC LENGTH_DSA_1024#&le;2.1", 
        "TYPE_EC_F2M_PRIVATE LENGTH_EC_F2M_113#2.2.0", "TYPE_EC_F2M_PRIVATE LENGTH_EC_F2M_131#2.2.0", "TYPE_EC_F2M_PRIVATE LENGTH_EC_F2M_163#2.2.0", "TYPE_EC_F2M_PRIVATE LENGTH_EC_F2M_193#2.2.0", "TYPE_EC_F2M_PRIVATE_TRANSIENT_RESET#3.0.1", "TYPE_EC_F2M_PRIVATE_TRANSIENT_DESELECT#3.0.1",
        "TYPE_EC_FP_PRIVATE LENGTH_EC_FP_112#2.2.0", "TYPE_EC_FP_PRIVATE LENGTH_EC_FP_128#2.2.0", "TYPE_EC_FP_PRIVATE LENGTH_EC_FP_160#2.2.0", "TYPE_EC_FP_PRIVATE LENGTH_EC_FP_192#2.2.0", "TYPE_EC_FP_PRIVATE LENGTH_EC_FP_224#3.0.1", "TYPE_EC_FP_PRIVATE LENGTH_EC_FP_256#3.0.1", "TYPE_EC_FP_PRIVATE LENGTH_EC_FP_320#never#0", "TYPE_EC_FP_PRIVATE LENGTH_EC_FP_384#3.0.1", "TYPE_EC_FP_PRIVATE LENGTH_EC_FP_512#never#0", "TYPE_EC_FP_PRIVATE LENGTH_EC_FP_521#3.0.4", "TYPE_EC_FP_PRIVATE LENGTH_EC_FP_640#never#0", "TYPE_EC_FP_PRIVATE_TRANSIENT_RESET#3.0.1", "TYPE_EC_FP_PRIVATE_TRANSIENT_DESELECT#3.0.1",
        "TYPE_KOREAN_SEED_TRANSIENT_RESET#2.2.2", "TYPE_KOREAN_SEED_TRANSIENT_DESELECT#2.2.2", "TYPE_KOREAN_SEED LENGTH_KOREAN_SEED_128#2.2.2", 
        "TYPE_HMAC_TRANSIENT_RESET#2.2.2", "TYPE_HMAC_TRANSIENT_DESELECT#2.2.2", "TYPE_HMAC LENGTH_HMAC_SHA_1_BLOCK_64#2.2.2", "TYPE_HMAC LENGTH_HMAC_SHA_256_BLOCK_64#2.2.2", "TYPE_HMAC LENGTH_HMAC_SHA_384_BLOCK_64#2.2.2", "TYPE_HMAC LENGTH_HMAC_SHA_512_BLOCK_64#2.2.2"
    };
    
   public static final Map<Integer, String> MODULAR_KEYBUILDER_ALGTYPE_STR_MAP; // BUGBUG: unused now
    static {
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP = new HashMap<>();
        //3.0.4
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_DES), "ALG_TYPE_DES#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_AES), "ALG_TYPE_AES#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_DSA_PUBLIC), "ALG_TYPE_DSA_PUBLIC#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_DSA_PRIVATE), "ALG_TYPE_DSA_PRIVATE#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_EC_F2M_PUBLIC), "ALG_TYPE_EC_F2M_PUBLIC#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_EC_F2M_PRIVATE), "ALG_TYPE_EC_F2M_PRIVATE#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_EC_FP_PUBLIC), "ALG_TYPE_EC_FP_PUBLIC#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_EC_FP_PRIVATE), "TYPE_EC_FP_PRIVATE#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_HMAC), "ALG_TYPE_HMAC#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_KOREAN_SEED), "ALG_TYPE_KOREAN_SEED#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_RSA_PUBLIC), "ALG_TYPE_RSA_PUBLIC#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_RSA_PRIVATE), "ALG_TYPE_RSA_PRIVATE#3.0.4");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_RSA_CRT_PRIVATE), "ALG_TYPE_RSA_CRT_PRIVATE#3.0.4");
        //3.0.5
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_DH_PUBLIC), "ALG_TYPE_DH_PUBLIC#3.0.5");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_DH_PRIVATE), "ALG_TYPE_DH_PRIVATE#3.0.5");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_EC_F2M_PARAMETERS), "ALG_TYPE_EC_F2M_PARAMETERS#3.0.5");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_EC_FP_PARAMETERS), "ALG_TYPE_EC_FP_PARAMETERS#3.0.5");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_DSA_PARAMETERS), "ALG_TYPE_DSA_PARAMETERS#3.0.5");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_DH_PARAMETERS), "ALG_TYPE_DH_PARAMETERS#3.0.5");
        //3.1
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_GENERIC_SECRET), "ALG_TYPE_GENERIC_SECRET#3.1");
        MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.put(Integer.valueOf(JCConsts.KeyBuilder_ALG_TYPE_SM4), "ALG_TYPE_SM4#3.1");
    }
    
    public static final String KEYPAIR_RSA_STR[] = {"javacard.security.KeyPair ALG_RSA on-card generation", 
        "ALG_RSA LENGTH_RSA_512#2.1.1", "ALG_RSA LENGTH_RSA_736#2.2.0", "ALG_RSA LENGTH_RSA_768#2.1.1", "ALG_RSA LENGTH_RSA_896#2.2.0",
        "ALG_RSA LENGTH_RSA_1024#2.1.1", "ALG_RSA LENGTH_RSA_1280#2.2.0", "ALG_RSA LENGTH_RSA_1536#2.2.0", "ALG_RSA LENGTH_RSA_1984#2.2.0", "ALG_RSA LENGTH_RSA_2048#2.1.1", 
        "ALG_RSA LENGTH_RSA_3072#never#0", "ALG_RSA LENGTH_RSA_4096#3.0.1"
        };

    public static final String KEYPAIR_RSACRT_STR[] = {"javacard.security.KeyPair ALG_RSA_CRT on-card generation", 
        "ALG_RSA_CRT LENGTH_RSA_512#2.1.1", "ALG_RSA_CRT LENGTH_RSA_736#2.2.0", "ALG_RSA_CRT LENGTH_RSA_768#2.1.1", "ALG_RSA_CRT LENGTH_RSA_896#2.2.0",
        "ALG_RSA_CRT LENGTH_RSA_1024#2.1.1", "ALG_RSA_CRT LENGTH_RSA_1280#2.2.0", "ALG_RSA_CRT LENGTH_RSA_1536#2.2.0", "ALG_RSA_CRT LENGTH_RSA_1984#2.2.0", "ALG_RSA_CRT LENGTH_RSA_2048#2.1.1", 
        "ALG_RSA_CRT LENGTH_RSA_3072#never#0", "ALG_RSA_CRT LENGTH_RSA_4096#3.0.1"
        };    
  
    public static final String KEYPAIR_DSA_STR[] = {"javacard.security.KeyPair ALG_DSA on-card generation", 
        "ALG_DSA LENGTH_DSA_512#2.1.1", "ALG_DSA LENGTH_DSA_768#2.1.1", "ALG_DSA LENGTH_DSA_1024#2.1.1"
    };
  
    public static final String KEYPAIR_EC_F2M_STR[] = {"javacard.security.KeyPair ALG_EC_F2M on-card generation", 
        "ALG_EC_F2M LENGTH_EC_F2M_113#2.2.1", "ALG_EC_F2M LENGTH_EC_F2M_131#2.2.1", "ALG_EC_F2M LENGTH_EC_F2M_163#2.2.1", "ALG_EC_F2M LENGTH_EC_F2M_193#2.2.1"
    };
 
    public static final String KEYPAIR_EC_FP_STR[] = {"javacard.security.KeyPair ALG_EC_FP on-card generation", 
//        "ALG_EC_FP LENGTH_EC_FP_112#2.2.1", "ALG_EC_FP LENGTH_EC_FP_128#2.2.1", "ALG_EC_FP LENGTH_EC_FP_160#2.2.1", "ALG_EC_FP LENGTH_EC_FP_192#2.2.1", "ALG_EC_FP LENGTH_EC_FP_224#3.0.1", "ALG_EC_FP LENGTH_EC_FP_256#3.0.1", "ALG_EC_FP LENGTH_EC_FP_320#never#0", "ALG_EC_FP LENGTH_EC_FP_384#3.0.1", "ALG_EC_FP LENGTH_EC_FP_512#never#0", "ALG_EC_FP LENGTH_EC_FP_521#3.0.4"
        "ALG_EC_FP LENGTH_EC_FP_112#2.2.1", "ALG_EC_FP LENGTH_EC_FP_128#2.2.1", "ALG_EC_FP LENGTH_EC_FP_160#2.2.1", "ALG_EC_FP LENGTH_EC_FP_192#2.2.1", "ALG_EC_FP LENGTH_EC_FP_224#3.0.1", "ALG_EC_FP LENGTH_EC_FP_256#3.0.1", "ALG_EC_FP LENGTH_EC_FP_384#3.0.1", "ALG_EC_FP LENGTH_EC_FP_521#3.0.4"
    };
    
    public static final String MESSAGEDIGEST_STR[] = {"javacard.security.MessageDigest", 
        "ALG_SHA#&le;2.1", "ALG_MD5#&le;2.1", "ALG_RIPEMD160#&le;2.1", 
        //2.2.2
        "ALG_SHA_256#2.2.2", "ALG_SHA_384#2.2.2", "ALG_SHA_512#2.2.2", 
        //3.0.1
        "ALG_SHA_224#3.0.1",
        //3.0.5
        "ALG_SHA3_224#3.0.5", "ALG_SHA3_256#3.0.5", "ALG_SHA3_384#3.0.5", "ALG_SHA3_512#3.0.5", 
        //3.1
        "ALG_SM3#3.1"    
    }; 
    public static final int MESSAGEDIGEST_STR_LAST_INDEX = JCConsts.MessageDigest_ALG_SM3;    
            
    public static final Map<Integer, String> MESSAGEDIGEST_STR_MAP;
    static {
        MESSAGEDIGEST_STR_MAP = new HashMap<>();
        //3.0.4
        MESSAGEDIGEST_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_NULL), "ALG_NULL#3.0.4"); 
    }
    
    public static final Map<Integer, String> MODULAR_MESSAGEDIGEST_ALG_STR_MAP; 
    static {
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP = new HashMap<>();

        //3.0.4
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_NULL), "ALG_NULL#3.0.4");
        // JC2.1
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_SHA), "ALG_SHA#&le;2.1");
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_MD5), "ALG_MD5#&le;2.1");
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_RIPEMD160), "ALG_RIPEMD160#&le;2.1");
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_SHA_256), "ALG_SHA_256#2.2.2");
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_SHA_384), "ALG_SHA_384#2.2.2");
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_SHA_512), "ALG_SHA_512#2.2.2");
        // JC3.0.1
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_SHA_224), "ALG_SHA_224#3.0.1");
        // JC3.0.5
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_SHA3_224), "ALG_SHA3_224#3.0.5");
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_SHA3_256), "ALG_SHA3_256#3.0.5");
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_SHA3_384), "ALG_SHA3_384#3.0.5");
        MODULAR_MESSAGEDIGEST_ALG_STR_MAP.put(Integer.valueOf(JCConsts.MessageDigest_ALG_SHA3_512), "ALG_SHA3_512#3.0.5");
    }
    
    public static final Map<Integer, String> OWNERPINBUILDER_STR_MAP;
    static {
        OWNERPINBUILDER_STR_MAP = new HashMap<>();
        //3.0.5
        OWNERPINBUILDER_STR_MAP.put(Integer.valueOf(JCConsts.OwnerPINBuilder_OWNER_PIN), "OWNER_PIN#3.0.5"); 
        OWNERPINBUILDER_STR_MAP.put(Integer.valueOf(JCConsts.OwnerPINBuilder_OWNER_PIN_X), "OWNER_PIN_X#3.0.5"); 
        OWNERPINBUILDER_STR_MAP.put(Integer.valueOf(JCConsts.OwnerPINBuilder_OWNER_PIN_X_WITH_PREDECREMENT), "OWNER_PIN_X_WITH_PREDECREMENT#3.0.5"); 
    }
        
    public static final String RANDOMDATA_STR[] = {"javacard.security.RandomData", 
        "ALG_PSEUDO_RANDOM#&le;2.1", "ALG_SECURE_RANDOM#&le;2.1",
        //3.0.5
        "ALG_TRNG#3.0.5", "ALG_ALG_PRESEEDED_DRBG#3.0.5", "ALG_FAST#3.0.5", "ALG_KEYGENERATION#3.0.5"
    }; 
    public static final int RANDOMDATA_STR_LAST_INDEX = JCConsts.RandomData_ALG_KEYGENERATION;
            
    public static final String CHECKSUM_STR[] = {"javacard.security.Checksum", "ALG_ISO3309_CRC16#2.2.1", "ALG_ISO3309_CRC32#2.2.1"}; 
    public static final int CHECKSUM_STR_LAST_INDEX = JCConsts.Checksum_ALG_ISO3309_CRC32;
    
    
    public static final String JCSYSTEM_STR[] = {"javacard.framework.JCSystem", "JCSystem.getVersion()[Major.Minor]#&le;2.1", 
        "JCSystem.isObjectDeletionSupported#2.2.0", "JCSystem.MEMORY_TYPE_PERSISTENT#2.2.1", "JCSystem.MEMORY_TYPE_TRANSIENT_RESET#2.2.1", 
        "JCSystem.MEMORY_TYPE_TRANSIENT_DESELECT#2.2.1", "JCSystem.getMaxCommitCapacity()#2.1", 
        "APDU.getInBlockSize()#2.1", "APDU.getOutBlockSize()#2.1", "APDU.getProtocol()#2.1", "APDU.getNAD()#2.1"}; 

    public static final String RAWRSA_1024_STR[] = {"Variable RSA 1024 - support for variable public exponent. If supported, user-defined fast modular exponentiation can be executed on the smart card via cryptographic coprocessor. This is very specific feature and you will probably not need it", 
        "Allocate RSA 1024 objects", "Set random modulus", "Set random public exponent", "Initialize cipher with public key with random exponent", "Use random public exponent"}; 

    public static final String PACKAGE_AID_STR[] = {"<a name=\"package_support\"></a>Package AID support test - a direct testing of supported packages from the standard JavaCard API including its version. Important: Not all constants/classes listed in supported package are necessarily supported by the specific card.",
        "000107A0000000620001#2.1", // java.lang
        "000107A0000000620002#2.2.0",  // java.io
        "000107A0000000620003#2.2.0", // java.rmi
        // javacard.framework
        "000107A0000000620101#2.1", "010107A0000000620101#2.2.0", "020107A0000000620101#2.2.1",
        "030107A0000000620101#2.2.2", "040107A0000000620101#3.0.1", "050107A0000000620101#3.0.4",
        "060107A0000000620101#3.0.5",
        // javacard.framework.service
        "000108A000000062010101#2.2.0",
        // javacard.security
        "000107A0000000620102#2.1", "010107A0000000620102#2.1.1", "020107A0000000620102#2.2.1",
        "030107A0000000620102#2.2.2", "040107A0000000620102#3.0.1", "050107A0000000620102#3.0.4",
        "060107A0000000620102#3.0.5",
        // javacardx.crypto
        "000107A0000000620201#2.1", "010107A0000000620201#2.1.1", "020107A0000000620201#2.2.1",
        "030107A0000000620201#2.2.2", "040107A0000000620201#3.0.1", "050107A0000000620201#3.0.4",
        "060107A0000000620201#3.0.5",
        // javacardx.biometry (starting directly from version 1.2 - previous versions all from 2.2.2)
        "000107A0000000620202#2.2.2", "010107A0000000620202#2.2.2", "020107A0000000620202#2.2.2",
        "030107A0000000620202#3.0.5",
        "000107A0000000620203#2.2.2",  // javacardx.external
        "000107A0000000620204#3.0.5",  // javacardx.biometry1toN
        "000107A0000000620205#3.0.5",  // javacardx.security
        // javacardx.framework.util
        "000108A000000062020801#2.2.2", "010108A000000062020801#3.0.5",
        "000109A00000006202080101#2.2.2",  // javacardx.framework.util.intx
        "000108A000000062020802#2.2.2",  // javacardx.framework.math
        "000108A000000062020803#2.2.2",  // javacardx.framework.tlv
        "000108A000000062020804#3.0.4",  // javacardx.framework.string
        "000107A0000000620209#2.2.2",  // javacardx.apdu
        "000108A000000062020901#3.0.5",  // javacardx.apdu.util
        // org.globalplatform
        "000106A00000015100#GP2.1.1", "010106A00000015100#GP2.2", "020106A00000015100#GP2.2",
        "030106A00000015100#GP2.2", "040106A00000015100#GP2.2", "050106A00000015100#GP2.2.1",
        "060106A00000015100#GP2.2.1",
        // org.globalplatform.contactless
        "000106A00000015102#GP 2.2.1", "010106A00000015102#GP 2.2.1", "020106A00000015102#GP 2.2.1",
        "030106A00000015102#GP 2.3", "040106A00000015102#GP 2.3", "050106A00000015102#GP 2.3",
        "060106A00000015102#GP 2.3",
        // org.globalplatform.securechannel
        "000106A00000015103#GP 2.2.1", "010106A00000015103#GP 2.2.1", "020106A00000015103#GP 2.2.1",
        "030106A00000015103#GP 2.3", "040106A00000015103#GP 2.3",
        // org.globalplatform.securechannel.provider
        "000106A00000015104#GP 2.2.1", "010106A00000015104#GP 2.2.1", "020106A00000015104#GP 2.2.1",
        // org.globalplatform.privacy
        "000106A00000015105#GP 2.2.1", "010106A00000015105#GP 2.2.1", "020106A00000015105#GP 2.2.1",
        // org.globalplatform.filesystem
        "000106A00000015106#GP 2.2.1", "010106A00000015106#GP 2.2.1", "020106A00000015106#GP 2.2.1",
        // visa.openplatform
        "000107A0000000030000#OP 2.0"
        
    };

    public static final Map<String, String> PACKAGE_AID_NAMES_STR;
    static {
        PACKAGE_AID_NAMES_STR = new HashMap<>();
        PACKAGE_AID_NAMES_STR.put("000107A0000000620001", "java.lang v1.0"); 
        PACKAGE_AID_NAMES_STR.put("000107A0000000620002", "java.io v1.0");
        PACKAGE_AID_NAMES_STR.put("000107A0000000620003", "java.rmi v1.0");
        // javacard.framework
        PACKAGE_AID_NAMES_STR.put("000107A0000000620101", "javacard.framework v1.0");
        PACKAGE_AID_NAMES_STR.put("010107A0000000620101", "javacard.framework v1.1");
        PACKAGE_AID_NAMES_STR.put("020107A0000000620101", "javacard.framework v1.2");
        PACKAGE_AID_NAMES_STR.put("030107A0000000620101", "javacard.framework v1.3");
        PACKAGE_AID_NAMES_STR.put("040107A0000000620101", "javacard.framework v1.4");
        PACKAGE_AID_NAMES_STR.put("050107A0000000620101", "javacard.framework v1.5");
        PACKAGE_AID_NAMES_STR.put("060107A0000000620101", "javacard.framework v1.6");
        // javacard.framework.service
        PACKAGE_AID_NAMES_STR.put("000108A000000062010101", "javacard.framework.service v1.0");
        // javacard.security
        PACKAGE_AID_NAMES_STR.put("000107A0000000620102", "javacard.security v1.0");
        PACKAGE_AID_NAMES_STR.put("010107A0000000620102", "javacard.security v1.1");
        PACKAGE_AID_NAMES_STR.put("020107A0000000620102", "javacard.security v1.2");
        PACKAGE_AID_NAMES_STR.put("030107A0000000620102", "javacard.security v1.3");
        PACKAGE_AID_NAMES_STR.put("040107A0000000620102", "javacard.security v1.4");
        PACKAGE_AID_NAMES_STR.put("050107A0000000620102", "javacard.security v1.5");
        PACKAGE_AID_NAMES_STR.put("060107A0000000620102", "javacard.security v1.6");
        // javacardx.crypto
        PACKAGE_AID_NAMES_STR.put("000107A0000000620201", "javacardx.crypto v1.0");
        PACKAGE_AID_NAMES_STR.put("010107A0000000620201", "javacardx.crypto v1.1");
        PACKAGE_AID_NAMES_STR.put("020107A0000000620201", "javacardx.crypto v1.2");
        PACKAGE_AID_NAMES_STR.put("030107A0000000620201", "javacardx.crypto v1.3");
        PACKAGE_AID_NAMES_STR.put("040107A0000000620201", "javacardx.crypto v1.4");
        PACKAGE_AID_NAMES_STR.put("050107A0000000620201", "javacardx.crypto v1.5");
        PACKAGE_AID_NAMES_STR.put("060107A0000000620201", "javacardx.crypto v1.6");
        // javacardx.biometry (starting directly from version 1.2 - previous versions all from 2.2.2)
        PACKAGE_AID_NAMES_STR.put("000107A0000000620202", "javacardx.biometry v1.0");
        PACKAGE_AID_NAMES_STR.put("010107A0000000620202", "javacardx.biometry v1.1");
        PACKAGE_AID_NAMES_STR.put("020107A0000000620202", "javacardx.biometry v1.2");
        PACKAGE_AID_NAMES_STR.put("030107A0000000620202", "javacardx.biometry v1.3");

        PACKAGE_AID_NAMES_STR.put("000107A0000000620203", "javacardx.external v1.0");
        PACKAGE_AID_NAMES_STR.put("000107A0000000620204", "javacardx.biometry1toN v1.0");
        PACKAGE_AID_NAMES_STR.put("000107A0000000620205", "javacardx.security v1.0");
        // javacardx.framework.util
        PACKAGE_AID_NAMES_STR.put("000108A000000062020801", "javacardx.framework.util v1.0");
        PACKAGE_AID_NAMES_STR.put("010108A000000062020801", "javacardx.framework.util v1.1");
        PACKAGE_AID_NAMES_STR.put("000109A00000006202080101", "javacardx.framework.util.intx v1.0");
        PACKAGE_AID_NAMES_STR.put("000108A000000062020802", "javacardx.framework.math v1.0");
        PACKAGE_AID_NAMES_STR.put("000108A000000062020803", "javacardx.framework.tlv v1.0");
        PACKAGE_AID_NAMES_STR.put("000108A000000062020804", "javacardx.framework.string v1.0"); 
        PACKAGE_AID_NAMES_STR.put("000107A0000000620209", "javacardx.apdu v1.0");
        PACKAGE_AID_NAMES_STR.put("000108A000000062020901", "javacardx.apdu.util v1.0");
        // org.globalplatform
        PACKAGE_AID_NAMES_STR.put("000106A00000015100", "org.globalplatform v1.0");
        PACKAGE_AID_NAMES_STR.put("010106A00000015100", "org.globalplatform v1.1");
        PACKAGE_AID_NAMES_STR.put("020106A00000015100", "org.globalplatform v1.2");
        PACKAGE_AID_NAMES_STR.put("030106A00000015100", "org.globalplatform v1.3");
        PACKAGE_AID_NAMES_STR.put("040106A00000015100", "org.globalplatform v1.4");
        PACKAGE_AID_NAMES_STR.put("050106A00000015100", "org.globalplatform v1.5");
        PACKAGE_AID_NAMES_STR.put("060106A00000015100", "org.globalplatform v1.6");
        // org.globalplatform.contactless
        PACKAGE_AID_NAMES_STR.put("000106A00000015102", "org.globalplatform.contactless v1.0");
        PACKAGE_AID_NAMES_STR.put("010106A00000015102", "org.globalplatform.contactless v1.1");
        PACKAGE_AID_NAMES_STR.put("020106A00000015102", "org.globalplatform.contactless v1.2");
        PACKAGE_AID_NAMES_STR.put("030106A00000015102", "org.globalplatform.contactless v1.3");
        PACKAGE_AID_NAMES_STR.put("040106A00000015102", "org.globalplatform.contactless v1.4");
        PACKAGE_AID_NAMES_STR.put("050106A00000015102", "org.globalplatform.contactless v1.5");
        PACKAGE_AID_NAMES_STR.put("060106A00000015102", "org.globalplatform.contactless v1.6");
        // org.globalplatform.securechannel
        PACKAGE_AID_NAMES_STR.put("000106A00000015103", "org.globalplatform.securechannel v1.0");
        PACKAGE_AID_NAMES_STR.put("010106A00000015103", "org.globalplatform.securechannel v1.1");
        PACKAGE_AID_NAMES_STR.put("020106A00000015103", "org.globalplatform.securechannel v1.2");
        PACKAGE_AID_NAMES_STR.put("030106A00000015103", "org.globalplatform.securechannel v1.3");
        PACKAGE_AID_NAMES_STR.put("040106A00000015103", "org.globalplatform.securechannel v1.4");
        // org.globalplatform.securechannel.provider
        PACKAGE_AID_NAMES_STR.put("000106A00000015104", "org.globalplatform.securechannel.provider v1.0");
        PACKAGE_AID_NAMES_STR.put("010106A00000015104", "org.globalplatform.securechannel.provider v1.1");
        PACKAGE_AID_NAMES_STR.put("020106A00000015104", "org.globalplatform.securechannel.provider v1.2");
        // org.globalplatform.privacy
        PACKAGE_AID_NAMES_STR.put("000106A00000015105", "org.globalplatform.privacy v1.0");
        PACKAGE_AID_NAMES_STR.put("010106A00000015105", "org.globalplatform.privacy v1.1");
        PACKAGE_AID_NAMES_STR.put("020106A00000015105", "org.globalplatform.privacy v1.2");
        // org.globalplatform.filesystem
        PACKAGE_AID_NAMES_STR.put("000106A00000015106", "org.globalplatform.filesystem v1.0");
        PACKAGE_AID_NAMES_STR.put("010106A00000015106", "org.globalplatform.filesystem v1.1");
        PACKAGE_AID_NAMES_STR.put("020106A00000015106", "org.globalplatform.filesystem v1.2");
        // visa.openplatform
        PACKAGE_AID_NAMES_STR.put("000107A0000000030000", "visa.openplatform v1.0");
        PACKAGE_AID_NAMES_STR.put("010107A0000000030000", "visa.openplatform v1.1");
        
    }
    
    public static final String EXTENDEDAPDU_STR[] = {"javacardx.apdu.ExtendedLength", "Extended APDU#2.2.2"}; 

    public static final String BASIC_INFO[] = {"Basic info", "JavaCard support version"}; 
   
    public static final String[] ALL_CLASSES_STR[] = {
        BASIC_INFO, JCSYSTEM_STR, EXTENDEDAPDU_STR, CIPHER_STR, SIGNATURE_STR, MESSAGEDIGEST_STR, RANDOMDATA_STR, KEYBUILDER_STR, 
        KEYPAIR_RSA_STR, KEYPAIR_RSACRT_STR, KEYPAIR_DSA_STR, KEYPAIR_EC_F2M_STR, 
        KEYPAIR_EC_FP_STR, KEYAGREEMENT_STR, CHECKSUM_STR, RAWRSA_1024_STR, PACKAGE_AID_STR
    };
    
    
    /* Algorithms from class 'javacard.security.KeyPair'. */
    public static final byte ALG_RSA = 1;
    public static final byte ALG_RSA_CRT = 2;
    public static final byte ALG_DSA = 3;
    public static final byte ALG_EC_F2M = 4;
    public static final byte ALG_EC_FP = 5;
    
    public static final Map<String, KBTestCfg> KEYBUILDER_TEST_CFGS;
    static {
        KEYBUILDER_TEST_CFGS = new HashMap<>();
        KEYBUILDER_TEST_CFGS.put("TYPE_DES_TRANSIENT_RESET#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DES_TRANSIENT_RESET, (short) 64));
        KEYBUILDER_TEST_CFGS.put("TYPE_DES_TRANSIENT_DESELECT#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DES_TRANSIENT_DESELECT, (short) 64));
        KEYBUILDER_TEST_CFGS.put("TYPE_DES LENGTH_DES#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DES, (short) 64));
        KEYBUILDER_TEST_CFGS.put("TYPE_DES LENGTH_DES3_2KEY#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DES, (short) 128));
        KEYBUILDER_TEST_CFGS.put("TYPE_DES LENGTH_DES3_3KEY#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DES, (short) 192));
        KEYBUILDER_TEST_CFGS.put("TYPE_AES_TRANSIENT_RESET#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_AES_TRANSIENT_RESET, (short) 128));
        KEYBUILDER_TEST_CFGS.put("TYPE_AES_TRANSIENT_DESELECT#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_AES_TRANSIENT_DESELECT, (short) 128));
        KEYBUILDER_TEST_CFGS.put("TYPE_AES LENGTH_AES_128#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_AES, JCConsts.KeyBuilder_LENGTH_AES_128));
        KEYBUILDER_TEST_CFGS.put("TYPE_AES LENGTH_AES_192#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_AES, JCConsts.KeyBuilder_LENGTH_AES_192));
        KEYBUILDER_TEST_CFGS.put("TYPE_AES LENGTH_AES_256#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_AES, JCConsts.KeyBuilder_LENGTH_AES_256));
        KEYBUILDER_TEST_CFGS.put("TYPE_AES LENGTH_AES_512#3.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_AES, JCConsts.KeyBuilder_LENGTH_AES_512));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PUBLIC LENGTH_RSA_512#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PUBLIC, (short) 512));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PUBLIC LENGTH_RSA_736#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PUBLIC, (short) 736));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PUBLIC LENGTH_RSA_768#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PUBLIC, (short) 768));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PUBLIC LENGTH_RSA_896#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PUBLIC, (short) 896));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PUBLIC LENGTH_RSA_1024#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PUBLIC, (short) 1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PUBLIC LENGTH_RSA_1280#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PUBLIC, (short) 1280));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PUBLIC LENGTH_RSA_1536#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PUBLIC, (short) 1536));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PUBLIC LENGTH_RSA_1984#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PUBLIC, (short) 1984));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PUBLIC LENGTH_RSA_2048#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PUBLIC, (short) 2048));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PUBLIC LENGTH_RSA_3072#never#0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PUBLIC, (short) 3072));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PUBLIC LENGTH_RSA_4096#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PUBLIC, (short) 4096));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE LENGTH_RSA_512#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE, (short) 512));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE LENGTH_RSA_736#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE, (short) 736));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE LENGTH_RSA_768#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE, (short) 768));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE LENGTH_RSA_896#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE, (short) 896));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE LENGTH_RSA_1024#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE, (short) 1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE LENGTH_RSA_1280#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE, (short) 1280));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE LENGTH_RSA_1536#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE, (short) 1536));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE LENGTH_RSA_1984#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE, (short) 1984));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE LENGTH_RSA_2048#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE, (short) 2048));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE LENGTH_RSA_3072#never#0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE, (short) 3072));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE LENGTH_RSA_4096#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE, (short) 4096));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE_TRANSIENT_RESET#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE_TRANSIENT_RESET, (short) 1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_PRIVATE_TRANSIENT_DESELECT#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_PRIVATE_TRANSIENT_DESELECT, (short) 1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE LENGTH_RSA_512#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE, (short) 512));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE LENGTH_RSA_736#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE, (short) 736));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE LENGTH_RSA_768#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE, (short) 768));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE LENGTH_RSA_896#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE, (short) 896));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE LENGTH_RSA_1024#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE, (short) 1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE LENGTH_RSA_1280#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE, (short) 1280));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE LENGTH_RSA_1536#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE, (short) 1536));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE LENGTH_RSA_1984#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE, (short) 1984));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE LENGTH_RSA_2048#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE, (short) 2048));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE LENGTH_RSA_3072#never#0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE, (short) 3072));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE LENGTH_RSA_4096#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE, (short) 4096));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE_TRANSIENT_RESET#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE_TRANSIENT_RESET, (short) 1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_RSA_CRT_PRIVATE_TRANSIENT_DESELECT#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_RSA_CRT_PRIVATE_TRANSIENT_DESELECT, (short) 1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_DSA_PRIVATE LENGTH_DSA_512#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DSA_PRIVATE, (short) 512));
        KEYBUILDER_TEST_CFGS.put("TYPE_DSA_PRIVATE LENGTH_DSA_768#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DSA_PRIVATE, (short) 768));
        KEYBUILDER_TEST_CFGS.put("TYPE_DSA_PRIVATE LENGTH_DSA_1024#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DSA_PRIVATE, (short) 1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_DSA_PRIVATE_TRANSIENT_RESET#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DSA_PRIVATE_TRANSIENT_RESET, (short) 1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_DSA_PRIVATE_TRANSIENT_DESELECT#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DSA_PRIVATE_TRANSIENT_DESELECT, (short) 1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_DSA_PUBLIC LENGTH_DSA_512#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DSA_PUBLIC, (short) 512));
        KEYBUILDER_TEST_CFGS.put("TYPE_DSA_PUBLIC LENGTH_DSA_768#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DSA_PUBLIC, (short) 768));
        KEYBUILDER_TEST_CFGS.put("TYPE_DSA_PUBLIC LENGTH_DSA_1024#&le;2.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DSA_PUBLIC, (short) 1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_F2M_PRIVATE LENGTH_EC_F2M_113#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_F2M_PRIVATE, (short) 113));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_F2M_PRIVATE LENGTH_EC_F2M_131#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_F2M_PRIVATE, (short) 131));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_F2M_PRIVATE LENGTH_EC_F2M_163#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_F2M_PRIVATE, (short) 163));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_F2M_PRIVATE LENGTH_EC_F2M_193#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_F2M_PRIVATE, (short) 193));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_F2M_PRIVATE_TRANSIENT_RESET#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_F2M_PRIVATE_TRANSIENT_RESET, (short) 193));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_F2M_PRIVATE_TRANSIENT_DESELECT#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_F2M_PRIVATE_TRANSIENT_DESELECT, (short) 193));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE LENGTH_EC_FP_112#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE, (short) 112));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE LENGTH_EC_FP_128#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE, (short) 128));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE LENGTH_EC_FP_160#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE, (short) 160));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE LENGTH_EC_FP_192#2.2.0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE, (short) 192));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE LENGTH_EC_FP_224#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE, (short) 224));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE LENGTH_EC_FP_256#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE, (short) 256));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE LENGTH_EC_FP_320#never#0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE, (short) 320));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE LENGTH_EC_FP_384#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE, (short) 384));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE LENGTH_EC_FP_512#never#0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE, (short) 512));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE LENGTH_EC_FP_521#3.0.4", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE, (short) 521));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE LENGTH_EC_FP_640#never#0", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE, (short) 640));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE_TRANSIENT_RESET#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE_TRANSIENT_RESET, (short) 256));
        KEYBUILDER_TEST_CFGS.put("TYPE_EC_FP_PRIVATE_TRANSIENT_DESELECT#3.0.1", new KBTestCfg(JCConsts.KeyBuilder_TYPE_EC_FP_PRIVATE_TRANSIENT_DESELECT, (short) 256));
        KEYBUILDER_TEST_CFGS.put("TYPE_KOREAN_SEED_TRANSIENT_RESET#2.2.2", new KBTestCfg(JCConsts.KeyBuilder_TYPE_KOREAN_SEED_TRANSIENT_RESET, (short) 128));
        KEYBUILDER_TEST_CFGS.put("TYPE_KOREAN_SEED_TRANSIENT_DESELECT#2.2.2", new KBTestCfg(JCConsts.KeyBuilder_TYPE_KOREAN_SEED_TRANSIENT_DESELECT, (short) 128));
        KEYBUILDER_TEST_CFGS.put("TYPE_KOREAN_SEED LENGTH_KOREAN_SEED_128#2.2.2", new KBTestCfg(JCConsts.KeyBuilder_TYPE_KOREAN_SEED, (short) 128));
        KEYBUILDER_TEST_CFGS.put("TYPE_HMAC_TRANSIENT_RESET#2.2.2", new KBTestCfg(JCConsts.KeyBuilder_TYPE_HMAC_TRANSIENT_RESET, (short) 64));
        KEYBUILDER_TEST_CFGS.put("TYPE_HMAC_TRANSIENT_DESELECT#2.2.2", new KBTestCfg(JCConsts.KeyBuilder_TYPE_HMAC_TRANSIENT_DESELECT, (short) 64));
        KEYBUILDER_TEST_CFGS.put("TYPE_HMAC LENGTH_HMAC_SHA_1_BLOCK_64#2.2.2", new KBTestCfg(JCConsts.KeyBuilder_TYPE_HMAC, (short) 64));
        KEYBUILDER_TEST_CFGS.put("TYPE_HMAC LENGTH_HMAC_SHA_256_BLOCK_64#2.2.2", new KBTestCfg(JCConsts.KeyBuilder_TYPE_HMAC, (short) 64));
        KEYBUILDER_TEST_CFGS.put("TYPE_HMAC LENGTH_HMAC_SHA_384_BLOCK_64#2.2.2", new KBTestCfg(JCConsts.KeyBuilder_TYPE_HMAC, (short) 64));
        KEYBUILDER_TEST_CFGS.put("TYPE_HMAC LENGTH_HMAC_SHA_512_BLOCK_64#2.2.2", new KBTestCfg(JCConsts.KeyBuilder_TYPE_HMAC, (short) 64));
        KEYBUILDER_TEST_CFGS.put("TYPE_HMAC LENGTH_HMAC_SHA_384_BLOCK_128#2.2.2", new KBTestCfg(JCConsts.KeyBuilder_TYPE_HMAC, (short) 128));
        KEYBUILDER_TEST_CFGS.put("TYPE_HMAC LENGTH_HMAC_SHA_512_BLOCK_128#2.2.2", new KBTestCfg(JCConsts.KeyBuilder_TYPE_HMAC, (short) 128));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PUBLIC LENGTH_DH_1024#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PUBLIC, JCConsts.KeyBuilder_LENGTH_DH_1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PUBLIC LENGTH_DH_2048#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PUBLIC, JCConsts.KeyBuilder_LENGTH_DH_2048));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PUBLIC_TRANSIENT_DESELECT LENGTH_DH_1024#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PUBLIC_TRANSIENT_DESELECT, JCConsts.KeyBuilder_LENGTH_DH_1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PUBLIC_TRANSIENT_DESELECT LENGTH_DH_2048#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PUBLIC_TRANSIENT_DESELECT, JCConsts.KeyBuilder_LENGTH_DH_2048));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PUBLIC_TRANSIENT_RESET LENGTH_DH_1024#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PUBLIC_TRANSIENT_RESET, JCConsts.KeyBuilder_LENGTH_DH_1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PUBLIC_TRANSIENT_RESET LENGTH_DH_2048#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PUBLIC_TRANSIENT_RESET, JCConsts.KeyBuilder_LENGTH_DH_2048));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PRIVATE LENGTH_DH_1024#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PRIVATE, JCConsts.KeyBuilder_LENGTH_DH_1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PRIVATE LENGTH_DH_2048#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PRIVATE, JCConsts.KeyBuilder_LENGTH_DH_2048));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PRIVATE_TRANSIENT_DESELECT LENGTH_DH_1024#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PRIVATE_TRANSIENT_DESELECT, JCConsts.KeyBuilder_LENGTH_DH_1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PRIVATE_TRANSIENT_DESELECT LENGTH_DH_2048#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PRIVATE_TRANSIENT_DESELECT, JCConsts.KeyBuilder_LENGTH_DH_2048));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PRIVATE_TRANSIENT_DESELECT LENGTH_DH_1024#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PRIVATE_TRANSIENT_RESET, JCConsts.KeyBuilder_LENGTH_DH_1024));
        KEYBUILDER_TEST_CFGS.put("TYPE_DH_PRIVATE_TRANSIENT_DESELECT LENGTH_DH_2048#3.0.5", new KBTestCfg(JCConsts.KeyBuilder_TYPE_DH_PRIVATE_TRANSIENT_RESET, JCConsts.KeyBuilder_LENGTH_DH_2048));
    }
    
    
    /**
     * Byte array containing lengths of keys in 'javacard.security.KeyPair' class in hexadecimal form.
     * Every line is one key length value.
     */
    // BUGBUG: KEY_LENGTHS_HEX needs refactoring, this construction with absolute offsets is very fragile to any addition. Replace with KEYBUILDER_TEST_CFGS style 
    public static final byte[] KEY_LENGTHS_HEX = {
        // class EC FP [00 - 15]
        (byte) 0x00, (byte) 0x70, // [00,01] - 112
        (byte) 0x00, (byte) 0x80, // [02,03] - 128
        (byte) 0x00, (byte) 0xA0, // [04,05] - 160
        (byte) 0x00, (byte) 0xC0, // [06,07] - 192
        (byte) 0x00, (byte) 0xE0, // [08,09] - 224
        (byte) 0x01, (byte) 0x00, // [10,11] - 256
        (byte) 0x01, (byte) 0x80, // [12,13] - 384
        (byte) 0x02, (byte) 0x09, // [14,15] - 521
        // class EC F2M [16 - 23]
        (byte) 0x00, (byte) 0x71, // [16,17] - 113
        (byte) 0x00, (byte) 0x83, // [18,19] - 131
        (byte) 0x00, (byte) 0xA3, // [20,21] - 163
        (byte) 0x00, (byte) 0xC1, // [22,23] - 193
        // classes RSA, RSACRT [24 - 45]
        (byte) 0x02, (byte) 0x00, // [24,25] - 512
        (byte) 0x02, (byte) 0xE0, // [26,27] - 736
        (byte) 0x03, (byte) 0x00, // [28,29] - 768
        (byte) 0x03, (byte) 0x80, // [30,31] - 896
        (byte) 0x04, (byte) 0x00, // [32,33] - 1024
        (byte) 0x05, (byte) 0x00, // [34,35] - 1280
        (byte) 0x06, (byte) 0x00, // [36,37] - 1536
        (byte) 0x07, (byte) 0xC0, // [38,39] - 1984
        (byte) 0x08, (byte) 0x00, // [40,41] - 2048
        (byte) 0x0C, (byte) 0x00, // [42,43] - 3072
        (byte) 0x10, (byte) 0x00, // [44,45] - 4096
        // class DES [46 - 51]
        (byte) 0x00, (byte) 0x40, // [46,47] - 64
        (byte) 0x00, (byte) 0x80, // [48,49] - 128
        (byte) 0x00, (byte) 0xC0, // [50,51] - 192
        // class AES [52 - 57]
        (byte) 0x00, (byte) 0x80, // [52,53] - 128
        (byte) 0x00, (byte) 0xC0, // [54,55] - 192
        (byte) 0x01, (byte) 0x00, // [56,57] - 256
        // class HMAC [58 - 65]
        (byte) 0x00, (byte) 0x01, // [58,59] - 1
        (byte) 0x01, (byte) 0x00, // [60,61] - 256
        (byte) 0x01, (byte) 0x80, // [62,63] - 384
        (byte) 0x02, (byte) 0x00, // [64,65] - 512
    };    
    
    public final static int CLOCKS_PER_SEC = 1000;
    
    public final static byte[] RESET_APDU = {(byte) 0xb0, (byte) 0xe2, (byte) 0x00, (byte) 0x00, (byte) 0x00};
       
    static DirtyLogger m_SystemOutLogger = null;
    public SingleModeTest(DirtyLogger logger) throws Exception {
        m_SystemOutLogger = logger;
        cardManager = new CardMngr(m_SystemOutLogger);       
    }
    
    /**
     * Method containing 'menu'.
     * Calls all other methods in this class.
     * @throws IOException
     * @throws Exception
     * @return 
     */
    public Map<String, String> TestSingleAlg(String operation, Args cmdArgs, CardTerminal selectedReader) throws IOException, Exception{
        Map<String, String> results = new HashMap<>();
                
        Scanner br = new Scanner(System.in);  
                
        // Read card name if not provided
        String cardName = "";
        m_SystemOutLogger.print("Specify type of your card (e.g., NXP JCOP CJ2A081): ");
        if (cmdArgs.cardName.isEmpty()) {
            cardName = br.next();
            m_SystemOutLogger.println(String.format("%s", cardName));
            cardName += br.nextLine();
            if (cardName.isEmpty()) { cardName = "noname"; }            
        }
        else {
            cardName = cmdArgs.cardName;
            m_SystemOutLogger.println(String.format("%s", cmdArgs.cardName));
        }
        FileOutputStream file = cardManager.establishConnection(cardName, cardName + "_ALGSUPPORT_", selectedReader, cmdArgs);
        results.put("out_file_name", cardManager.m_currentFilePath);
        
        // Insert header with explanation of test results
        String message = "\n\nalgorithm_name; is_supported; time_elapsed; persistent_mem_allocated; ram_deselect_allocated; ram_reset_allocated;\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes()); 
        
        // Run required operation
        if (operation.compareTo(Args.OP_ALG_SUPPORT_BASIC) == 0) { testBasicAtOnce(file); }
        else if (operation.compareTo(Args.OP_ALG_SUPPORT_EXTENDED) == 0) { testAllAtOnce(file); }

        else {       
            long elapsedTimeWholeTest = -System.currentTimeMillis();
            testAllAtOnce(file);
            elapsedTimeWholeTest += System.currentTimeMillis();
            message = "\n\nTotal test time:; " + elapsedTimeWholeTest / 1000 + " seconds."; 
            m_SystemOutLogger.println(message);
            results.put("test_time", String.format("%d", elapsedTimeWholeTest / 1000));
            file.write(message.getBytes());

            CloseFile(file);
        }
        CloseFile(file);
        
        return results;
    }
    
    /**
     * Closes file given in parameter.
     * @param file FileOutputStream object to close.
     */
    public static void CloseFile(FileOutputStream file){
        try {
            if (file != null) file.close();
        } catch (IOException ex) {
            Logger.getLogger(SingleModeTest.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    /**
     * Prints to the file and on the screen message about skipping specified algorithm class.
     * @param file FileOutputStream object containing output file.
     * @param className Name of the skipped class.
     * @throws IOException
     */
    public void ClassSkipped(FileOutputStream file, String className) throws IOException{
        /* Message to be send on the screen and to the output file. */
        String message = "Testing of algorithm class " + className + " skipped by user\r\n";
        /* Prints given message on screen and in output file. */
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
    }
    
    /**
     * Checks result of algorithm testing on smart card.
     * @param file FileOutputStream object containing output file.
     * @param name String containing algorithm name.
     * @param response Response byte of APDU (second byte of incoming APDU) .
     * @param elapsedCard
     * @throws IOException
     */
    public static void CheckResult(FileOutputStream file, String name, byte[] responseBuffer, long elapsedCard, int swStatus, byte expectedClass) throws IOException{
        String message = "";
        String elTimeStr = "";
        
        byte response = UNKNOWN_ERROR;
        if (responseBuffer != null) {
            if (responseBuffer.length > 0) {
                //m_SystemOutLogger.println(String.format("RESPONSE CLASS: 0x%02X", responseBuffer[0]));
                //m_SystemOutLogger.println(String.format("EXPECTED CLASS: 0x%02X", expectedClass));
            }
            if (responseBuffer.length > 1) { 
                response = responseBuffer[1];  // Store result of test returned form card (yes/no/...)
                //m_SystemOutLogger.println(String.format("RESPONSE DECISION: 0x%02X", responseBuffer[1]));
                
                // Sanity check, the returned buffer must have first byte as expeceted
                if (responseBuffer[0] != expectedClass) {  
                    response = UNKNOWN_ERROR;
                }
            }
        }        
        
        if (swStatus == 0x9000) {
            String supportedString = "unknown failure";
            elTimeStr = "0";
            boolean bParseMemory = true;
            switch (response){
                case SUPP_ALG_SUPPORTED:
                    // in case negative value is returned as timestamp
                    if (elapsedCard < 0) {
                        elTimeStr = "Not executed!";
                        supportedString = "no";
                    }
                    else {
                        supportedString = "yes";
                        elTimeStr = String.format("%1f", (double) elapsedCard / (float) CLOCKS_PER_SEC);
                    }
                    break;

                case NO_SUCH_ALGORITHM:
                    supportedString = "no";
                    elTimeStr = String.format("%1f", (double) elapsedCard / (float) CLOCKS_PER_SEC);
                    break;

                case ILLEGAL_USE:
                    supportedString = "error(ILLEGAL_USE)";
                    break;

                case ILLEGAL_VALUE:
                    supportedString = "error(ILLEGAL_VALUE)";
                    break;

                case INVALID_INIT:
                    supportedString = "error(INVALID_INIT)";
                    break;

                case UNINITIALIZED_KEY:
                    supportedString = "error(UNINITIALIZED_KEY)";
                    break;
                
                case UNKNOWN_ERROR: 
                    supportedString = "error(UNKNOWN_ERROR)";
                    bParseMemory = false;
                    break;
                    
                case 0x6f:
                    supportedString = "maybe";
                    bParseMemory = false;
                    break;

                default:
                    // OTHER VALUE, IGNORE 
                    m_SystemOutLogger.println("Unknown value detected in AlgTest applet (0x" + Integer.toHexString(response & 0xff) + "). Possibly, old version of AlTestJClient is used (try update)");
                    bParseMemory = false;
                    break;   
            }
            
            if (bParseMemory) {
                int persistentMem = 0;
                int deselectMem = 0;
                int resetMem = 0;
                if (responseBuffer.length > 3) { 
                    // We have memory report also available
                    int offset = 3;
                    persistentMem = Util.getInt(responseBuffer, offset); offset += 4;
                    persistentMem -= Util.getInt(responseBuffer, offset); offset += 4;
                    deselectMem = Util.getInt(responseBuffer, offset); offset += 4;
                    deselectMem -= Util.getInt(responseBuffer, offset); offset += 4;
                    resetMem = Util.getInt(responseBuffer, offset); offset += 4;
                    resetMem -= Util.getInt(responseBuffer, offset); offset += 4;
                }
                message += String.format("%s;%s;\t\t%s;%d;%d;%d\r\n", name, supportedString, elTimeStr, persistentMem, deselectMem, resetMem);
            }
            else {
                message += String.format("%s;%s;\t\t%s;;;\r\n", name, supportedString, elTimeStr);
            }
        }
        else {
            message += name + ";" + Utils.ErrorToString(swStatus) + ";" + "\r\n";
        }
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());                
    }
        
    /**
     * Executes tests for all constants provided in algsToTest using apdu as the template 
     * @param apdu template apdu, only apdu[OFFSET_DATA] is changed
     * @param algsToTest list of values to test
     * @param file FileOutputStream object containing output file. 
     * @throws Exception 
     */
    private static void executeTests(byte[] apdu, ArrayList<Pair<Integer, String>> algsToTest, FileOutputStream file)  throws Exception {
        for (Pair algToTest : algsToTest) {    
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            apdu[OFFSET_DATA] = ((Integer) algToTest.getL()).byteValue();
            // get starting time of communication cycle
            long elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();

            // Calls method CheckResult - should add to output error messages. 
            CheckResult(file, Utils.GetAlgorithmName((String) algToTest.getR()), resp, elapsedCard, response.getSW(), apdu[ISO7816.OFFSET_P1]);
        }    
    }
    
    /**
     * Executes tests for all constants provided in algsToTest using apdu as the template 
     * @param apdu template apdu, only apdu[OFFSET_DATA] is changed
     * @param algsToTest list of values to test
     * @param file FileOutputStream object containing output file. 
     * @throws Exception 
     */
    private static void executeTestsArray(byte[] apdu, ArrayList<Pair<ArrayList<Byte>, String>> algsToTest, FileOutputStream file)  throws Exception {
        for (Pair algToTest : algsToTest) {    
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            // Set parameters to apdu
            ArrayList<Byte> params = (ArrayList<Byte>) algToTest.getL();
            for (int i = 0; i < params.size(); i++) {
                apdu[OFFSET_DATA + i] = params.get(i);
            }
            // get starting time of communication cycle
            long elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();

            // Calls method CheckResult - should add to output error messages. 
            CheckResult(file, Utils.GetAlgorithmName((String) algToTest.getR()), resp, elapsedCard, response.getSW(), apdu[ISO7816.OFFSET_P1]);
        }    
    }    
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.Cipher' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws Exception
     */
    public static void TestClassCipher(FileOutputStream file) throws Exception{
        TestClassCipher_helper(file, Consts.CLASS_CIPHER, SingleModeTest.CIPHER_STR[0]);
    }
    public static void TestClassCipher_helper(FileOutputStream file, byte cipherClass, String packageName) throws Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[6];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = cipherClass;   
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x01;

        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\n" + packageName + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        
        assert (CIPHER_STR_LAST_INDEX == (CIPHER_STR.length - 1)); // Sanity check as we will construct constant value based on position inside string
        for (int i=1; i< SingleModeTest.CIPHER_STR.length; i++){    // i = 1 because Cipher[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);

            // get starting time of communication cycle
            apdu[OFFSET_DATA] = (byte) i; // i is equal to constants in Cipher

            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            
            byte[] resp = response.getData();
            // Calls method CheckResult - should add to output error messages.
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.CIPHER_STR[i]), resp, elapsedCard, response.getSW(), cipherClass);
        }        
        
        ArrayList<Pair<Integer, String>> algsToTest = new ArrayList<>();
        // Test additional Cipher constants (TODO: change to map-based testing completely)
        for (Integer item : CIPHER_STR_MAP.keySet()) {
            algsToTest.add(new Pair(item, CIPHER_STR_MAP.get(item)));
        }
        
        // Test also AEAD ciphers via Cipher engine constant
        algsToTest.add(new Pair(Integer.valueOf(JCConsts.AEADCipher_CIPHER_AES_CCM), AEADCIPHER_STR[1]));
        algsToTest.add(new Pair(Integer.valueOf(JCConsts.AEADCipher_CIPHER_AES_GCM), AEADCIPHER_STR[2]));
        executeTests(apdu, algsToTest, file);
    }
    
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.Cipher' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws Exception
     */
    public static void TestClassCipherModular(FileOutputStream file) throws Exception {
        TestClassCipherModular_helper(file, Consts.CLASS_CIPHER_MODULAR, SingleModeTest.CIPHER_STR[0]);
    }
    public static void TestClassCipherOneShot(FileOutputStream file) throws Exception{
        TestClassCipherModular_helper(file, Consts.CLASS_CIPHER_ONESHOT, "javacardx.crypto.Cipher.OneShot");
    }
    public static void TestClassCipherModular_helper(FileOutputStream file, byte cipherClass, String packageName) throws Exception {
        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\n" + Utils.GetAlgorithmName(packageName) + ".getInstance(byte cipherAlgorithm, byte paddingAlgorithm, boolean externalAccess)\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());

        //
        // Test modular getInstance(byte cipherAlgorithm, byte paddingAlgorithm, boolean externalAccess) 
        // All combinations of cipherAlgorithm (Cipher_CIPHER_*) and paddingAlgorithm (Cipher_PAD_*) are tested
        byte[] apdu = new byte[7]; // 7 bytes = 5 bytes header + 2 bytes params
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = cipherClass;   
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x02;
        ArrayList<Pair<ArrayList<Byte>, String>> algsModularToTest = new ArrayList<>();
        for (Integer cipher : MODULAR_CIPHER_CIPHERALG_STR_MAP.keySet()) {
            for (Integer padding : MODULAR_CIPHER_CIPHERPAD_STR_MAP.keySet()) {
                ArrayList<Byte> params = new ArrayList<>();
                params.add(cipher.byteValue());
                params.add(padding.byteValue());
                String name = String.format("%s %s", 
                        Utils.GetAlgorithmName((String) MODULAR_CIPHER_CIPHERALG_STR_MAP.get(cipher)), 
                        Utils.GetAlgorithmName((String) MODULAR_CIPHER_CIPHERPAD_STR_MAP.get(padding)));
                algsModularToTest.add(new Pair(params, name));
            }
        }
        
        executeTestsArray(apdu, algsModularToTest, file);
    }
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.Signature' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassSignature(FileOutputStream file) throws IOException, Exception{
        TestClassSignature_helper(file, Consts.CLASS_SIGNATURE, "javacard.crypto.Signature");
    }
    public static void TestClassSignature_helper(FileOutputStream file, byte signatureClass, String packageName) throws IOException, Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[6];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = signatureClass;   
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x01;
        
        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\n" + packageName + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        
        assert (SIGNATURE_STR_LAST_INDEX == (SIGNATURE_STR.length - 1)); // Sanity check as we will construct constant value based on position inside string
        for (int i=1; i<SingleModeTest.SIGNATURE_STR.length; i++){    // i = 1 because Signature[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            // get starting time of communication cycle
            apdu[OFFSET_DATA] = (byte) i;
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();

            byte[] resp = response.getData();
       
            // Calls method CheckResult - should add to output error messages. 
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.SIGNATURE_STR[i]), resp, elapsedCard, response.getSW(), signatureClass);
        }        
    }
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.Signature' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassSignatureModular(FileOutputStream file) throws IOException, Exception{
        TestClassSignatureModular_helper(file, Consts.CLASS_SIGNATURE_MODULAR, SingleModeTest.SIGNATURE_STR[0]);
    }
    public static void TestClassSignatureOneShot(FileOutputStream file) throws IOException, Exception{
        TestClassSignatureModular_helper(file, Consts.CLASS_SIGNATURE_ONESHOT, "javacard.crypto.Signature.OneShot");
    }
    public static void TestClassSignatureModular_helper(FileOutputStream file, byte signatureClass, String packageName) throws IOException, Exception{
        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\n" + Utils.GetAlgorithmName(packageName) + ".getInstance(byte messageDigestAlgorithm, byte cipherAlgorithm, byte paddingAlgorithm, boolean externalAccess)\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());

        //
        // Test modular getInstance(byte messageDigestAlgorithm,byte cipherAlgorithm,byte paddingAlgorithm,boolean externalAccess) // jc304
        // All combinations of digestAlgorithm (MessageDigest_ALG_*), cipherAlgorithm (Signature_SIG_CIPHER_*) and paddingAlgorithm (Cipher_PAD_*) are tested
        byte[] apdu = new byte[8]; // 8 bytes = 5 bytes header + 3 bytes params
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = signatureClass;   
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x03;
        ArrayList<Pair<ArrayList<Byte>, String>> algsModularToTest = new ArrayList<>();
        for (Integer cipher : MODULAR_SIG_CIPHER_STR_MAP.keySet()) {
            for (Integer padding : MODULAR_CIPHER_CIPHERPAD_STR_MAP.keySet()) {
               for (Integer hash : MODULAR_MESSAGEDIGEST_ALG_STR_MAP.keySet()) {
                    ArrayList<Byte> params = new ArrayList<>();
                    params.add(hash.byteValue());
                    params.add(cipher.byteValue());
                    params.add(padding.byteValue());
                    String name = String.format("%s %s %s", 
                            Utils.GetAlgorithmName((String) MODULAR_SIG_CIPHER_STR_MAP.get(cipher)), 
                            Utils.GetAlgorithmName((String) MODULAR_CIPHER_CIPHERPAD_STR_MAP.get(padding)),
                            Utils.GetAlgorithmName((String) MODULAR_MESSAGEDIGEST_ALG_STR_MAP.get(hash)));
                    algsModularToTest.add(new Pair(params, name));
                }
            }
        }
        
        executeTestsArray(apdu, algsModularToTest, file);
    }
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.MessageDigest' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    
    public static void TestClassMessageDigest(FileOutputStream file) throws IOException, Exception{
        TestClassMessageDigest_helper(file, Consts.CLASS_MESSAGEDIGEST, SingleModeTest.MESSAGEDIGEST_STR[0]);
    }
    public static void TestClassMessageDigestOneShot(FileOutputStream file) throws IOException, Exception{
        // Note: TestClassMessageDigest_helper can be used as MessageDigest.OneShot uses just one parameter
        TestClassMessageDigest_helper(file, Consts.CLASS_MESSAGEDIGEST_ONESHOT, "javacard.security.MessageDigest.OneShot");
    }
    public static void TestClassInitializedMessageDigest(FileOutputStream file) throws IOException, Exception{
        TestClassMessageDigest_helper(file, Consts.CLASS_INITIALIZEDMESSAGEDIGEST, "javacard.security.InitializedMessageDigest");
    }
    public static void TestClassInitializedMessageDigestOneShot(FileOutputStream file) throws IOException, Exception{
        // Note: TestClassMessageDigest_helper can be used as MessageDigest.OneShot uses just one parameter
        TestClassMessageDigest_helper(file, Consts.CLASS_INITIALIZEDMESSAGEDIGEST_ONESHOT, "javacard.security.InitializedMessageDigest.OneShot");
    }
    
    public static void TestClassMessageDigest_helper(FileOutputStream file, byte digestClass, String packageName) throws IOException, Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[6];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = digestClass;   
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x01;
        
        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\n" + packageName + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        
        assert (MESSAGEDIGEST_STR_LAST_INDEX == (MESSAGEDIGEST_STR.length - 1)); // Sanity check as we will construct constant value based on position inside string
        for (int i=1; i<SingleModeTest.MESSAGEDIGEST_STR.length; i++){    // i = 1 because MessageDigest[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            // get starting time of communication cycle
            apdu[OFFSET_DATA] = (byte)i;
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();
            
            // Calls method CheckResult - should add to output error messages. 
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.MESSAGEDIGEST_STR[i]), resp, elapsedCard, response.getSW(), digestClass);
        }
        
        ArrayList<Pair<Integer, String>> algsToTest = new ArrayList<>();
        // Test additional MessageDigest constants (TODO: change to map-based testing completely)
        for (Integer item : MESSAGEDIGEST_STR_MAP.keySet()) {
            algsToTest.add(new Pair(item, MESSAGEDIGEST_STR_MAP.get(item)));
        }
        executeTests(apdu, algsToTest, file);        
    }
    
    
    /**
     * Tests all algorithms in class 'javacard.framework.OwnerPINBuilder' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassOwnerPINBuilder(FileOutputStream file) throws IOException, Exception{
        byte[]  apdu = new byte[6];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_OWNERPINBUILDER;   
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x01;
        
        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\n" + "javacard.framework.OwnerPINBuilder" + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());

        ArrayList<Pair<Integer, String>> algsToTest = new ArrayList<>();
        for (Integer item : OWNERPINBUILDER_STR_MAP.keySet()) {
            algsToTest.add(new Pair(item, OWNERPINBUILDER_STR_MAP.get(item)));
        }
        executeTests(apdu, algsToTest, file);        
    }
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.RandomData' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassRandomData(FileOutputStream file) throws IOException, Exception{
        TestClassRandomData_helper(file, Consts.CLASS_RANDOMDATA, SingleModeTest.RANDOMDATA_STR[0]);
    }
    public static void TestClassRandomDataOneShot(FileOutputStream file) throws IOException, Exception{
        // Note: TestClassRandomData_helper can be used as RandomData.OneShot uses just one parameter
        TestClassRandomData_helper(file, Consts.CLASS_RANDOMDATA_ONESHOT, "javacard.security.RandomData.OneShot");
    }
    public static void TestClassRandomData_helper(FileOutputStream file, byte randomClass, String packageName) throws IOException, Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[6];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = randomClass;   
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x01;
        
        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\r\n" + packageName + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        
        assert (RANDOMDATA_STR_LAST_INDEX == (SingleModeTest.RANDOMDATA_STR.length - 1)); // Sanity check as we will construct constant value based on position inside string
        for (int i=1; i<SingleModeTest.RANDOMDATA_STR.length; i++){    // i = 1 because RandomData[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            // get starting time of communication cycle
            apdu[OFFSET_DATA] = (byte)i;
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();
            // Calls method CheckResult - should add to output error messages. 
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.RANDOMDATA_STR[i]), resp, elapsedCard, response.getSW(), randomClass);
        }
    }
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.KeyBuilder' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassKeyBuilder (FileOutputStream file) throws IOException, Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[8];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_KEYBUILDER;   // 0x20
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x03;
                
        // Creates message with class name and writes it in the output file and on the screen. 
        String message = "\n" + Utils.GetAlgorithmName(KEYBUILDER_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());

        for (int i = 1; i < KEYBUILDER_STR.length; i++){
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            
            String keyBuilderStr = KEYBUILDER_STR[i];
            KBTestCfg cfg = KEYBUILDER_TEST_CFGS.get(keyBuilderStr);
            if (cfg == null) {
                m_SystemOutLogger.println("Failed to construct KBTestCfg for " + keyBuilderStr);
            }
            // byte to choose subclass
            apdu[OFFSET_DATA] = cfg.keyBuilderType;
            // bytes to carry the length of tested key
            CardMngr.setShort(apdu, (short) (OFFSET_DATA + 1), cfg.keyBuilderLength);

            // get starting time of communication cycle
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();

            // Calls method CheckResult - should add to output error messages. 
            CheckResult(file, Utils.GetAlgorithmName(keyBuilderStr), resp, elapsedCard, response.getSW(), Consts.CLASS_KEYBUILDER);
        }
    }
    
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.KeyBuilder' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    // BUGBUG: unused now, requires sensible mapping between  algorithmicKeyType and keyLength
    public static void TestClassKeyBuilderModular(FileOutputStream file) throws IOException, Exception{
        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.KEYBUILDER_STR[0]) + ".buildKey(byte algorithmicKeyType,byte keyMemoryType,short keyLength,boolean keyEncryption) \r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());

        //
        // Test modular buildKey(byte algorithmicKeyType,byte keyMemoryType,short keyLength,boolean keyEncryption)
        // All combinations of algorithmicKeyType (KeyBuilder_ALG_TYPE_*), keyMemoryType (BUGBUG) and keyLength are tested
        byte[] apdu = new byte[9];  //5B header, 4B data 
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_KEYBUILDER_MODULAR;
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x04;
/*  needs to be finished, requires sensible mapping between algorithmicKeyType and keyLength to prevent too many combinations       
        ArrayList<Pair<ArrayList<Byte>, String>> algsModularToTest = new ArrayList<>();
        for (Integer cipher : MODULAR_KEYBUILDER_ALGTYPE_STR_MAP.keySet()) {
            for (Integer padding : MODULAR_CIPHER_CIPHERPAD_STR_MAP.keySet()) {
                ArrayList<Byte> params = new ArrayList<>();
                params.add(cipher.byteValue());
                params.add(padding.byteValue());
                String name = String.format("%s %s", 
                        Utils.GetAlgorithmName((String) MODULAR_CIPHER_CIPHERALG_STR_MAP.get(cipher)), 
                        Utils.GetAlgorithmName((String) MODULAR_CIPHER_CIPHERPAD_STR_MAP.get(padding)));
                algsModularToTest.add(new Pair(params, name));
            }
        }
        
        executeTestsArray(apdu, algsModularToTest, file);
*/        
    }    
    
 
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.KeyAgreement' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassKeyAgreement (FileOutputStream file) throws IOException, Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[6];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_KEYAGREEMENT;   // 0x13
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x01;
    
        // Creates message with class name and writes it in the output file and on the screen.
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.KEYAGREEMENT_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        
        assert (KEYAGREEMENT_STR_LAST_INDEX == (SingleModeTest.KEYAGREEMENT_STR.length - 1)); // Sanity check as we will construct constant value based on position inside string
        for (int i = 1; i<SingleModeTest.KEYAGREEMENT_STR.length; i++){    // i = 1 because KeyAgreement[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            apdu[OFFSET_DATA] = (byte) i;
            // get starting time of communication cycle
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();
            
            // Calls method CheckResult - should add to output error messages. 
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.KEYAGREEMENT_STR[i]), resp, elapsedCard, response.getSW(), Consts.CLASS_KEYAGREEMENT);
        }
    }
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.Checksum' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassChecksum (FileOutputStream file) throws IOException, Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[6];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_CHECKSUM;   // 0x17
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x01;
    
        // Creates message with class name and writes it in the output file and on the screen. 
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.CHECKSUM_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        
        assert (CHECKSUM_STR_LAST_INDEX == (CHECKSUM_STR.length - 1)); // Sanity check as we will construct constant value based on position inside string
        for (int i=1; i< CHECKSUM_STR.length; i++){    // i = 1 because Checksum[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            apdu[OFFSET_DATA] = (byte) i;
            // get starting time of communication cycle
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();
            /* Calls method CheckResult - should add to output error messages. */
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.CHECKSUM_STR[i]), resp, elapsedCard, response.getSW(), Consts.CLASS_CHECKSUM);
        }
    }
    
    /**
     * Tests all algorithms in class 'javacard.security.KeyPair_RSA' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassKeyPair_ALG_RSA (FileOutputStream file) throws IOException, Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[8];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;      // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;      // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_KEYPAIR;    // 0x19
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x03;
        apdu[OFFSET_DATA] = ALG_RSA;        // 1
        
        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.KEYPAIR_RSA_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        
        int counter = 24;
        for (int i=1; i<SingleModeTest.KEYPAIR_RSA_STR.length; i++){    // i = 1 because KeyPair_RSA_STR[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            apdu[OFFSET_DATA + 1] = KEY_LENGTHS_HEX[counter];
            apdu[OFFSET_DATA + 2] = KEY_LENGTHS_HEX[counter + 1];
            counter = counter + 2;

            // get starting time of communication cycle
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();
            
            // Calls method CheckResult - should add to output error messages. */
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.KEYPAIR_RSA_STR[i]), resp, elapsedCard, response.getSW(), Consts.CLASS_KEYPAIR);
        }
    }
    
    /**
     * Tests all algorithms in class 'javacard.security.KeyPair_RSA_CRT' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassKeyPair_ALG_RSA_CRT (FileOutputStream file) throws IOException, Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[8];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;      // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;      // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_KEYPAIR;    // 0x19
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x03;
        apdu[OFFSET_DATA] = ALG_RSA_CRT;    // 2
        
        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.KEYPAIR_RSACRT_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        
        int counter = 24;
        for (int i=1; i<SingleModeTest.KEYPAIR_RSACRT_STR.length; i++){    // i = 1 because KeyPair_RSACRT_STR[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);            
            apdu[OFFSET_DATA + 1] = KEY_LENGTHS_HEX[counter];
            apdu[OFFSET_DATA + 2] = KEY_LENGTHS_HEX[counter + 1];
            counter = counter + 2;
            
            // get starting time of communication cycle
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();
            
            // Calls method CheckResult - should add to output error messages.
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.KEYPAIR_RSACRT_STR[i]), resp, elapsedCard, response.getSW(), Consts.CLASS_KEYPAIR);
        }
    }
    
    /**
     * Tests all algorithms in class 'javacard.security.KeyPair_DSA' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassKeyPair_ALG_DSA (FileOutputStream file) throws IOException, Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[8];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;      // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;      // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_KEYPAIR;    // 0x19
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x03;
        apdu[OFFSET_DATA] = ALG_DSA;        // 3
        
        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.KEYPAIR_DSA_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        
        int counter = 24;
        for (int i=1; i<SingleModeTest.KEYPAIR_DSA_STR.length; i++){    // i = 1 because KeyPair_DSA_STR[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            apdu[OFFSET_DATA + 1] = KEY_LENGTHS_HEX[counter];
            apdu[OFFSET_DATA + 2] = KEY_LENGTHS_HEX[counter + 1];
            counter = counter + 4;
            
            // get starting time of communication cycle
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();
            
            // Calls method CheckResult - should add to output error messages. 
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.KEYPAIR_DSA_STR[i]), resp, elapsedCard, response.getSW(), Consts.CLASS_KEYPAIR);
        }
    }
    
    /**
     * Tests all algorithms in class 'javacard.security.KeyPair_EC_F2M' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassKeyPair_ALG_EC_F2M (FileOutputStream file) throws IOException, Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[8];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;      // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;      // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_KEYPAIR;    // 0x19
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x03;
        apdu[OFFSET_DATA] = ALG_EC_F2M;     // 4
        
        /* Creates message with class name and writes it in the output file and on the screen. */
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.KEYPAIR_EC_F2M_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        
        int counter = 16;
        for (int i=1; i<SingleModeTest.KEYPAIR_EC_F2M_STR.length; i++){    // i = 1 because KeyPair_EC_F2M_STR[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            apdu[OFFSET_DATA + 1] = KEY_LENGTHS_HEX[counter];
            apdu[OFFSET_DATA + 2] = KEY_LENGTHS_HEX[counter + 1];
            counter = counter + 4;
            
            // get starting time of communication cycle
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();
            
            // Calls method CheckResult - should add to output error messages.
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.KEYPAIR_EC_F2M_STR[i]), resp, elapsedCard, response.getSW(), Consts.CLASS_KEYPAIR);
        }
    }
    
    /**
     * Tests all algorithms in class 'javacard.security.KeyPair_EC_FP' and results writes into the output file.
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassKeyPair_ALG_EC_FP (FileOutputStream file) throws IOException, Exception{
        long       elapsedCard = 0;
        byte[] apdu = new byte[8];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;      // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;      // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_KEYPAIR;    // 0x19
        apdu[OFFSET_P2] = (byte)0x00;
        apdu[OFFSET_LC] = (byte)0x03;
        apdu[OFFSET_DATA] = ALG_EC_FP;      // 5
        
        // Creates message with class name and writes it in the output file and on the screen 
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.KEYPAIR_EC_FP_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        
        int counter = 0;
        for (int i=1; i<SingleModeTest.KEYPAIR_EC_FP_STR.length; i++){    // i = 1 because KeyPair_EC_FP_STR[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            apdu[OFFSET_DATA + 1] = KEY_LENGTHS_HEX[counter];
            apdu[OFFSET_DATA + 2] = KEY_LENGTHS_HEX[counter + 1];
            counter = counter + 2;
            
            // get starting time of communication cycle
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();
            
            // Calls method CheckResult - should add to output error messages. 
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.KEYPAIR_EC_FP_STR[i]), resp, elapsedCard, response.getSW(), Consts.CLASS_KEYPAIR);
        }
    }
    
    /**
     * Tests all algorithms in class 'javacardx.biometry.BioBuilder' and results
     * writes into the output file.
     *
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassBioBuilder(FileOutputStream file) throws IOException, Exception {
        long elapsedCard = 0;
        byte[] apdu = new byte[6];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_BIOBUILDER;   
        apdu[OFFSET_P2] = (byte) 0x00;
        apdu[OFFSET_LC] = (byte) 0x01;

        // Creates message with class name and writes it in the output file and on the screen.
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.BIOBUILDER_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());

        for (int i = 1; i < SingleModeTest.BIOBUILDER_STR.length; i++) {    // i = 1 because BIOBUILDER_STR[0] is class name
            // Reset applet before call
            cardManager.sendAPDU(RESET_APDU);
            apdu[OFFSET_DATA] = (byte) i;
            // get starting time of communication cycle
            elapsedCard = -System.currentTimeMillis();
            ResponseAPDU response = cardManager.sendAPDU(apdu);
            // save time of card response
            elapsedCard += System.currentTimeMillis();
            byte[] resp = response.getData();

            // Calls method CheckResult - should add to output error messages. 
            CheckResult(file, Utils.GetAlgorithmName(SingleModeTest.BIOBUILDER_STR[i]), resp, elapsedCard, response.getSW(), Consts.CLASS_BIOBUILDER);
        }
    }    
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.AEADCipher' and results
     * writes into the output file.
     *
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassAEADCipher_viaCipher(FileOutputStream file) throws IOException, Exception {
        long elapsedCard = 0;
        byte[] apdu = new byte[6];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_CIPHER;
        apdu[OFFSET_P2] = (byte) 0x00;
        apdu[OFFSET_LC] = (byte) 0x01;

        // Creates message with class name and writes it in the output file and on the screen.
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.AEADCIPHER_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        // Prepare list of indexes for testing together with algorithm name
        ArrayList<Pair<Integer, String>> algsToTest = new ArrayList<>();
        algsToTest.add(new Pair(new Integer(JCConsts.AEADCipher_CIPHER_AES_CCM), AEADCIPHER_STR[1]));
        algsToTest.add(new Pair(new Integer(JCConsts.AEADCipher_CIPHER_AES_GCM), AEADCIPHER_STR[2]));
        executeTests(apdu, algsToTest, file);
    }    
    
    /**
     * Tests all algorithms in class 'javacardx.crypto.AEADCipher' and results
     * writes into the output file.
     *
     * @param file FileOutputStream object containing output file.
     * @throws IOException
     * @throws Exception
     */
    public static void TestClassAEADCipher(FileOutputStream file) throws IOException, Exception {
        byte[] apdu = new byte[6];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = Consts.CLASS_AEADCIPHER;
        apdu[OFFSET_P2] = (byte) 0x00;
        apdu[OFFSET_LC] = (byte) 0x01;

        // Creates message with class name and writes it in the output file and on the screen.
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.AEADCIPHER_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        // Prepare list of indexes for testing together with algorithm name
        ArrayList<Pair<Integer, String>> algsToTest = new ArrayList<>();
        algsToTest.add(new Pair(new Integer(JCConsts.AEADCipher_ALG_AES_CCM), AEADCIPHER_STR[1]));
        algsToTest.add(new Pair(new Integer(JCConsts.AEADCipher_ALG_AES_GCM), AEADCIPHER_STR[2]));
        executeTests(apdu, algsToTest, file);
    }        
    
    /**
     * Tests post-quantum algorithms from JC 3.2 (preview): key pair generation via
     * 'javacardx.security.pqc.PQCKeyFactory', 'javacardx.crypto.kem.KEM' instances
     * and ML-DSA 'javacard.security.Signature' (modular getInstance).
     * @param file FileOutputStream object containing output file.
     * @throws Exception
     */
    public static void TestClassPQCKeyFactory(FileOutputStream file) throws Exception {
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.PQCKEYFACTORY_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        ArrayList<Pair<ArrayList<Byte>, String>> algsToTest = new ArrayList<>();
        for (int i = 0; i < PQC_NAMES.length; i++) {
            algsToTest.add(pqcParams(PQC_NAMES[i], (byte) 0, PQCKEYFACTORY_STR[1 + 2 * i]));
            algsToTest.add(pqcParams(PQC_NAMES[i], (byte) 1, PQCKEYFACTORY_STR[2 + 2 * i]));
        }
        executeTestsArray(pqcApdu(Consts.CLASS_PQCKEYFACTORY, 3), algsToTest, file);
    }
    public static void TestClassKEM(FileOutputStream file) throws Exception {
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.KEM_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        ArrayList<Pair<ArrayList<Byte>, String>> algsToTest = new ArrayList<>();
        for (int i = 0; i < 3; i++) { // ML-KEM names only
            algsToTest.add(pqcParams(PQC_NAMES[i], (byte) 0, KEM_STR[1 + i]));
        }
        executeTestsArray(pqcApdu(Consts.CLASS_KEM, 3), algsToTest, file);
    }
    public static void TestClassSignatureMLDSA(FileOutputStream file) throws Exception {
        String message = "\n" + Utils.GetAlgorithmName(SingleModeTest.SIGNATURE_MLDSA_STR[0]) + "\r\n";
        m_SystemOutLogger.println(message);
        file.write(message.getBytes());
        byte[] ciphers = {JCConsts.Signature_SIG_CIPHER_ML_DSA, JCConsts.Signature_SIG_CIPHER_ML_DSA_EXTERNAL_MU, JCConsts.Signature_SIG_CIPHER_ML_DSA_EXPAND_SEED, JCConsts.Signature_SIG_CIPHER_ML_DSA_EXTERNAL_MU_EXPAND_SEED};
        ArrayList<Pair<ArrayList<Byte>, String>> algsToTest = new ArrayList<>();
        for (int i = 0; i < ciphers.length; i++) {
            ArrayList<Byte> params = new ArrayList<>();
            params.add(JCConsts.MessageDigest_ALG_NULL);
            params.add(ciphers[i]);
            params.add(JCConsts.Cipher_PAD_NULL);
            algsToTest.add(new Pair(params, SIGNATURE_MLDSA_STR[1 + i]));
        }
        executeTestsArray(pqcApdu(Consts.CLASS_SIGNATURE_MODULAR, 3), algsToTest, file);
    }
    static final short[] PQC_NAMES = {JCConsts.NamedParameterSpec_ML_KEM_512, JCConsts.NamedParameterSpec_ML_KEM_768, JCConsts.NamedParameterSpec_ML_KEM_1024,
        JCConsts.NamedParameterSpec_ML_DSA_44, JCConsts.NamedParameterSpec_ML_DSA_65, JCConsts.NamedParameterSpec_ML_DSA_87};
    private static Pair<ArrayList<Byte>, String> pqcParams(short name, byte extra, String label) {
        ArrayList<Byte> params = new ArrayList<>();
        params.add((byte) (name >> 8));
        params.add((byte) name);
        params.add(extra);
        return new Pair(params, label);
    }
    private static byte[] pqcApdu(byte testClass, int dataLen) {
        byte[] apdu = new byte[5 + dataLen];
        apdu[OFFSET_CLA] = Consts.CLA_CARD_ALGTEST;  // for AlgTest applet
        apdu[OFFSET_INS] = Consts.INS_CARD_TESTSUPPORTEDMODES_SINGLE;  // for AlgTest applet switch to 'TestSupportedModeSingle'
        apdu[OFFSET_P1] = testClass;
        apdu[OFFSET_P2] = (byte) 0x00;
        apdu[OFFSET_LC] = (byte) dataLen;
        return apdu;
    }

    /**
     * Method that will test all algorithms in SingleModeTest class.
     * @param file FileOutputStream object containing file for output data.
     * @throws Exception
     */
    public static void testBasicAtOnce(FileOutputStream file) throws Exception{
        TestClassCipher(file);
        TestClassSignature(file);
        TestClassMessageDigest(file);
        TestClassRandomData(file);
        TestClassKeyBuilder(file);
        TestClassKeyAgreement(file);
        TestClassChecksum(file);
        TestClassKeyPair_ALG_RSA(file);
        TestClassKeyPair_ALG_RSA_CRT(file);
        TestClassKeyPair_ALG_DSA(file);
        TestClassKeyPair_ALG_EC_F2M(file);
        TestClassKeyPair_ALG_EC_FP(file);
        //TestClassBioBuilder(file);
        TestClassAEADCipher(file);
        //TestClassAEADCipher_viaCipher(file);
        TestClassOwnerPINBuilder(file);
        TestClassInitializedMessageDigest(file);
        TestClassPQCKeyFactory(file);
        TestClassKEM(file);
        TestClassSignatureMLDSA(file);

        // OneShot versions of objects
        TestClassCipherOneShot(file);
        TestClassSignatureOneShot(file);
        TestClassRandomDataOneShot(file);
        TestClassMessageDigestOneShot(file);
        TestClassInitializedMessageDigestOneShot(file);
    }    
    
    /**
     * Method that will test Cipher and Signature algorithms constructed from modular components.
     * @param file FileOutputStream object containing file for output data.
     * @throws Exception
     */
    public static void testModularAtOnce(FileOutputStream file) throws Exception{
        // Modular getInstance from separate components
        TestClassCipherModular(file);
        TestClassSignatureModular(file);
    }        
    /**
     * Method that will test all algorithms in SingleModeTest class.
     * @param file FileOutputStream object containing file for output data.
     * @throws Exception
     */
    public static void testAllAtOnce (FileOutputStream file) throws Exception{
        testBasicAtOnce(file);
        testModularAtOnce(file);

        /* Disabled for now, at it seems to be causing crash for J3H081 cards
        // test RSA exponent
        StringBuilder value = new StringBuilder();
        value.setLength(0);
        cardManager.TestVariableRSAPublicExponentSupport(value, file, OFFSET_P2);
        */
    }
}   // END OF CLASS 'SINGLEMODETEST'


