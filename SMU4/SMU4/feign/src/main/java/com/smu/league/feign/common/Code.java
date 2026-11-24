package com.smu.league.feign.common;

public final class Code {
    private Code() {
    }

    private static String generate(String lastCode, String prefix, String defaultNumber) {
        if (lastCode == null || lastCode.length() < prefix.length() + 10) {
            return prefix + defaultNumber;
        }
        String currentPrefix = lastCode.substring(0, prefix.length());
        String numberPart = lastCode.substring(prefix.length());
        try {
            long number = Long.parseLong(numberPart);
            return currentPrefix + String.format("%010d", number + 1);
        } catch (NumberFormatException e) {
            return prefix + defaultNumber;
        }
    }
    public static String generateStockCode(String last)             { return generate(last, "S1K",   "S1K1000000000"); }
    public static String generateUnitCode(String last)             { return generate(last, "U1T",   "U1T1000000000"); }
    public static String generateFamilyCode(String lastCode) {return generate(lastCode, "F1Y", "F1Y1000000000");}
    public static String generateIncidentCode(String last) {return generate(last, "I1C", "I1C1000000000");}
    public static String generateTypeCode(String lastCode)         {return generate(lastCode, "T1E", "T1E1000000000");}
    public static String generateExpenseDetCode(String lastCode) {return generate(lastCode, "E1D", "E1D1000000000");}
    public static String generateObrCode(String lastCode) {return generate(lastCode, "O1R", "O1R1000000000");}
    public static String generatePurchaseCode(String lastCode) {return generate(lastCode, "P1R", "P1R1000000000");}
    public static String generatePurchaseDetCode(String lastCode) {return generate(lastCode, "P1D", "P1D1000000000");}
    public static String generateSaleCode(String lastCode) {return generate(lastCode, "S1E", "S1E1000000000");}
    public static String generateSaleDetCode(String lastCode) {return generate(lastCode, "S1D", "S1D1000000000");}
    public static String generateBankAccountCode(String lastCode) {return generate(lastCode, "B1K", "B1K1000000000");}
    public static String generateBankAccountWithdrawCode(String lastCode) {return generate(lastCode, "B1W", "B1W1000000000");}
    public static String generateBankAccountDepositCode(String lastCode) {return generate(lastCode, "B1T", "B1T1000000000");}
    public static String generateExpenseCode(String lastCode) {return generate(lastCode, "E1E", "E1E1000000000");}
    public static String generateCrashCode(String lastCode) {return generate(lastCode, "C1S", "C1S1000000000");}
    public static String generateControlCode(String lastCode) {return generate(lastCode, "C1L", "C1L1000000000");}
    public static String generateClosureCode(String lastCode) {return generate(lastCode, "C1E", "C1E1000000000");}
    public static String generateRoleCode(String lastCode) {return generate(lastCode, "R1E", "R1E1000000000");}
    public static String generateUserCode(String lastCode) {return generate(lastCode, "U1R", "U1R1000000000");}
    public static String generateSupplierCode(String lastCode) {return generate(lastCode, "S1R", "S1R1000000000");}
    public static String generateShelfCode(String lastCode) {return generate(lastCode, "S1F", "S1F1000000000");}
    public static String generatePharmacyCode(String lastCode) {return generate(lastCode, "P1Y", "P1Y1000000000");}






    public static String generatePackageCode(String lastCode) {return generate(lastCode, "P1E", "P1E1000000000");}
    public static String generateDrugCode(String lastCode) {return generate(lastCode, "D1D", "D1D1000000000");}
    public static String generateInvoiceCode(String last) {return generate(last, "I1E", "I1E1000000000");}
    public static String generateInvoiceCommandCode(String last) {return generate(last, "I1D", "I1D1000000000");}
    public static String generateCattleCode(String last) {return generate(last, "C2E", "C2E1000000000");}
    public static String generateHarvestCode(String last) {return generate(last, "H1T", "H1T1000000000");}
    public static String generateCommandCode(String lastCode)  {return generate(lastCode, "C1D", "C1D1000000000");}
     public static String generateCategoryCode(String lastCode) {return generate(lastCode, "C1Y", "C1Y1000000000");}
    public static String generateProductCode(String lastCode) {return generate(lastCode, "P1T", "P1T1000000000");}
    public static String generateRawMaterialCode(String lastCode) {return generate(lastCode, "R1L", "R1L1000000000");}
    public static String generateInvoiceDetCode(String last)        { return generate(last, "I1T",  "I1T1000000000"); }
    public static String generateInvoiceCommandDetCode(String last) { return generate(last, "I2T", "I2T1000000000"); }
    public static String generatePurchaseInvoiceCode(String last)   { return generate(last, "P2E",  "P2E1000000000"); }
    public static String generatePurchaseInvoiceDetCode(String last){ return generate(last, "P2T", "P2T1000000000"); }
    public static String generateRawStockCode(String last)          { return generate(last, "R1K",  "R1K1000000000"); }
     public static String generateFarmCode(String last)             { return generate(last, "F1M",   "F1M1000000000"); }
    public static String generateOperationCode(String last)             { return generate(last, "O1N",   "O1N1000000000"); }
    public static String generatePurchaseInvoiceCmdDetCode(String last)             { return generate(last, "P3T",   "P3T1000000000"); }
    public static String generatePurchaseInvoiceCommandCode(String last)             { return generate(last, "P1D",   "P1D1000000000"); }



}








