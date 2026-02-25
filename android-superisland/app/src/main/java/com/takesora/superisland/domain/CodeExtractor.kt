package com.takesora.superisland.domain

import com.takesora.superisland.model.CodeType
import com.takesora.superisland.model.DetectedCode

class CodeExtractor {
    private val pickupRegex = Regex("(?:取餐码|自取码|取货码)[:：\\s]*([A-Za-z0-9]{4,10})")
    private val groupBuyRegex = Regex("(?:核销码|券码|团购码)[:：\\s]*([A-Za-z0-9]{6,12})")
    private val expressRegex = Regex("(?:快递码|提货码|取件码)[:：\\s]*([0-9]{4,8})")

    fun extract(rawText: String, sourceApp: String? = null): DetectedCode? {
        val pickup = pickupRegex.find(rawText)
        if (pickup != null) {
            return DetectedCode(CodeType.MILK_TEA_PICKUP, pickup.groupValues[1], sourceApp, rawText)
        }

        val groupBuy = groupBuyRegex.find(rawText)
        if (groupBuy != null) {
            return DetectedCode(CodeType.GROUP_BUY_VERIFY, groupBuy.groupValues[1], sourceApp, rawText)
        }

        val express = expressRegex.find(rawText)
        if (express != null) {
            return DetectedCode(CodeType.EXPRESS_PICKUP, express.groupValues[1], sourceApp, rawText)
        }

        return null
    }
}
