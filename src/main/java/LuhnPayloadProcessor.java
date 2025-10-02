/*
 * Copyright (c) 2023. PortSwigger Ltd. All rights reserved.
 *
 * This code may be used to extend the functionality of Burp Suite Community Edition
 * and Burp Suite Professional, provided that this usage does not violate the
 * license terms for those products.
 */

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.core.ByteArray;
import burp.api.montoya.intruder.PayloadData;
import burp.api.montoya.intruder.PayloadProcessingResult;
import burp.api.montoya.intruder.PayloadProcessor;
import burp.api.montoya.utilities.Base64Utils;
import burp.api.montoya.utilities.URLUtils;

import static burp.api.montoya.intruder.PayloadProcessingResult.usePayload;

import java.math.BigInteger;
import java.nio.ByteBuffer;

public class LuhnPayloadProcessor implements PayloadProcessor
{
    private final MontoyaApi api;
    private final Integer mode;

    public LuhnPayloadProcessor(MontoyaApi api, Integer mode)
    {
        this.api = api;
        this.mode = mode;
    }

    @Override
    public String displayName()
    {
        switch(mode) {
            case 1:
                return "Luhn: Append check digit to payload";
            case 2:
                return "Luhn: Append check digit to payload with hyphen";
        }
        return "";
    }

    @Override
    public PayloadProcessingResult processPayload(PayloadData payloadData)
    {
        try {
            int sum = 0;
            boolean parity = false;
            String originalPayload = payloadData.currentPayload().toString();
            if(originalPayload.matches("[0-9]+") && originalPayload.length() > 1) {
                String digits = originalPayload + "0";
                for (int i = digits.length() - 1; i >= 0; --i) {
                    int digit = Character.getNumericValue(digits.charAt(i));
                    if (parity) {
                        digit *= 2;
                        if (digit > 9) {
                            digit -= 9;
                        }
                    }
                    sum += digit;
                    parity = !parity;
                }
                int checkDigit = 0;
                if (sum % 10 != 0) {
                    checkDigit = 10 - (sum % 10);
                }

                String newPayload = "";
                switch(mode) {
                    case 1:
                        newPayload = originalPayload + Integer.toString(checkDigit);
                        break;
                    case 2:
                        newPayload = originalPayload + "-" + Integer.toString(checkDigit);
                        break;
                }
                return usePayload(ByteArray.byteArray(newPayload));
            }else{
                return usePayload(payloadData.currentPayload());
            }
        } catch(Exception e) {
            return usePayload(payloadData.currentPayload());
        }
    }
}
