package com.multichessclock.clock

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** 按计时机制分组；新枚举项仅追加在末尾以保持 Parcelable  ordinal 兼容 */
@Parcelize
enum class TimingMode : Parcelable {
    /** 日式读秒（主时 + 单次读秒 × 次数） */
    Byoyomi,
    /** 费舍尔加秒 */
    Fischer,
    /** 布朗斯坦延时（含美式简单延时按步结算） */
    BronsteinDelay,
    /** 绝对时限 / 包干 */
    SuddenDeath,
    /** 加拿大读秒（N 步 / T 秒包干） */
    CanadianByoyomi,
    ;

    /** 存档中旧名称兼容 */
    companion object {
        fun fromStoredName(name: String?): TimingMode? = when (name) {
            "Byoyomi", "JapaneseByoyomi" -> Byoyomi
            "Fischer" -> Fischer
            "BronsteinDelay" -> BronsteinDelay
            "SuddenDeath" -> SuddenDeath
            "CanadianByoyomi" -> CanadianByoyomi
            else -> null
        }
    }
}
