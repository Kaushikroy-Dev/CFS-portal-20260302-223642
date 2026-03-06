package com.msr.smartler;

import org.jasypt.encryption.StringEncryptor;

import com.msr.smartler.core.security.EncryptorFactory;

public class EncryptionStringGenerator 
{
    // change this original string get suitable encrypted timestamp
    private static final String ORIGINAL_STRING = "1609402500000";
	
    public static void main(String[] args)
	{
		System.out.println("Main is running...");
		EncryptorFactory factory = new EncryptorFactory();
		StringEncryptor encryptor = factory.getStringEncryptor();
		
		System.out.println("Original message : " + ORIGINAL_STRING);
		String encryptedMessage = encryptor.encrypt(ORIGINAL_STRING);
		System.out.println("Encrypted message : " + encryptedMessage);
		String decryptedMessage = encryptor.decrypt(encryptedMessage);
		System.out.println("Decrypted message : " + decryptedMessage);
	}
}
