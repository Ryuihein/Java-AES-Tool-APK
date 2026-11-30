package com.my.newproject;
/*Go one dir. back to run .class && .jar files */
/*to create a .jar file , same rule.*/

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.Scanner;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class encoder {
  private static SecretKeySpec buildAesKey(String key_b) throws Exception {
    MessageDigest msg = MessageDigest.getInstance("SHA-256");
    byte[] d_ar = msg.digest(key_b.getBytes(StandardCharsets.UTF_8));
    d_ar = Arrays.copyOf(d_ar, 16);
    return new SecretKeySpec(d_ar, "AES");
  }

  public static String encrypt(String var0, String var1) throws Exception {
    SecretKeySpec var2 = buildAesKey(var1);
    Cipher var3 = Cipher.getInstance("AES/ECB/PKCS5Padding");
    var3.init(1, var2);
    byte[] var4 = var3.doFinal(var0.getBytes(StandardCharsets.UTF_8));
    return Base64.getEncoder().encodeToString(var4);
  }

  public static String decrypt(String var0, String var1) throws Exception {
    SecretKeySpec var2 = buildAesKey(var1);
    Cipher var3 = Cipher.getInstance("AES/ECB/PKCS5Padding");
    var3.init(2, var2);
    byte[] var4 = Base64.getDecoder().decode(var0);
    byte[] var5 = var3.doFinal(var4);
    return new String(var5, StandardCharsets.UTF_8);
  }

  public static void main(String[] args) throws Exception {
    Scanner in = new Scanner(System.in);

    while(true){
      System.out.print("-> 1.Encrypt Data\n   2.Decrypt Data\n   3.Exit\n-->");
      int c = in.nextInt(); in.nextLine();

      switch (c) {
        case 1:
          System.out.print("Text Data:"); String data = in.nextLine();
          System.out.print("Key: "); String key = in.nextLine();

          System.out.println("->Encryption Key: " + key);
          String enc = encrypt(data, key);
          System.out.println("Encrypted text : " + enc);
          break;

        case 2:
          System.out.println("Encrypted text: ");
          String enc_in = in.nextLine();

          System.out.print("Used Key:");
          String key_u = in.nextLine();

          String dcy = decrypt(enc_in, key_u);
          System.out.println("Data for key: " + dcy + "\n");
          break;

        case 3: System.exit(0); break;

        default: System.out.println("Invalid Option.\n"); break;
      }//close switch
    }//close while
  }//close main
}//end class
