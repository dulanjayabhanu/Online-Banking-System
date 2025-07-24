package lk.jiat.app.core.util;

import java.text.SimpleDateFormat;
import java.util.Date;

public class RandomUtilityGenerator {
    public static Long generateAccountNumber(){
        // get the accountTypeCode
        String accountTypeCode = EnvironmentVariableManager.getProperty("account.typeCode.saving");

        // get the current year as an integer
        String currentYear = new SimpleDateFormat("yyyy").format(new Date());

        // generate 5 digit random number
        String randomNumber = generateRandomNumber(5);

        String accountNumber = accountTypeCode + currentYear + randomNumber;

        return Long.parseLong(accountNumber);
    }

    public static String generateRandomNumber(int length){
        String generatedNumber;

        if(length < 13 && length > 0){
            String rawNumber = String.valueOf(System.currentTimeMillis());
            generatedNumber = rawNumber.substring((rawNumber.length() - (length + 1)), (rawNumber.length() - 1));

        }else{
            generatedNumber = String.valueOf(System.currentTimeMillis());
        }

        return generatedNumber;
    }

    public static String maskAccountNumber(String accountNumber, int visibleLength, char maskingCharacter){
        String visiblePart = accountNumber.substring((accountNumber.length() - (visibleLength + 1)), (accountNumber.length() - 1));
        StringBuilder masking = new StringBuilder();

        for(int x = 0; x < (accountNumber.length() - visibleLength); x++){
            masking.append(maskingCharacter);
        }

        return masking.append(visiblePart).toString();
    }
}
