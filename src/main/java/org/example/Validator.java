package org.example;

public class Validator {

    public static boolean isTcValid(String tc){
        return tc.matches("\\d{11}");
    }

    public static boolean isAmountValid(double amount){
            return amount > 0;
    }

}
