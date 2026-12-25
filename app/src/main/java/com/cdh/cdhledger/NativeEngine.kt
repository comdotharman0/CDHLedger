package com.cdh.cdhledger

object NativeEngine {
    init {
        System.loadLibrary("ledgerengine")
    }

    external fun verifyPasscode(passcode: String): Boolean
    external fun addEntry(number: String, points: Long)
    external fun getTotalPoints(): Long
    external fun deleteAll()
    external fun exportLedger(): String
    external fun getEntries(): Array<String>
}
