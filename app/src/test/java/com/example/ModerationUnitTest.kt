package com.example

import com.example.model.AlgerianData
import com.example.model.ModerationDecision
import com.example.model.MutualFollowStatus
import com.example.model.computeMutualFollowStatus
import com.example.moderation.ImageModerationEngine
import com.example.moderation.ImageModerationResult
import com.example.moderation.ImageSafetyDecision
import com.example.moderation.TextModerationCategory
import com.example.moderation.TextModerationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModerationUnitTest {

    @Test
    fun `mutual follow status covers all four combinations`() {
        assertEquals(MutualFollowStatus.NONE, computeMutualFollowStatus(isFollowing = false, followsYou = false))
        assertEquals(MutualFollowStatus.FOLLOWING_ONLY, computeMutualFollowStatus(isFollowing = true, followsYou = false))
        assertEquals(MutualFollowStatus.FOLLOWS_YOU, computeMutualFollowStatus(isFollowing = false, followsYou = true))
        assertEquals(MutualFollowStatus.MUTUAL, computeMutualFollowStatus(isFollowing = true, followsYou = true))
        assertEquals("يتابعك", MutualFollowStatus.FOLLOWS_YOU.labelAr)
        assertEquals("تتابعه", MutualFollowStatus.FOLLOWING_ONLY.labelAr)
        assertEquals("متابعة متبادلة", MutualFollowStatus.MUTUAL.labelAr)
    }

    @Test
    fun `teacher subject and level group helpers compute deterministic ids`() {
        assertEquals("TG_MATH_3AS", AlgerianData.teacherGroupId("رياضيات", "3AS"))
        assertEquals("TG_PHYS_4AM", AlgerianData.teacherGroupId("فيزياء", "4AM"))
        assertEquals("TG_MATH_SEC", AlgerianData.teacherGroupIdForCycle("رياضيات", "ثانوي"))
        assertEquals("TG_MATH_CEM", AlgerianData.teacherGroupIdForCycle("رياضيات", "متوسط"))
        assertEquals("CEM", AlgerianData.normalizeTeacherCycle("4AM"))
        assertEquals("SEC", AlgerianData.normalizeTeacherCycle("3AS"))
        assertEquals("المستوى المتوسط", AlgerianData.teacherCycleLabelAr("متوسط"))
        assertEquals("المستوى الثانوي", AlgerianData.teacherCycleLabelAr("ثانوي"))
        assertEquals(3, AlgerianData.teacherLevelsForCycle("ثانوي").size)
        assertEquals(4, AlgerianData.teacherLevelsForCycle("متوسط").size)
        assertTrue(AlgerianData.teacherGroupLabel("رياضيات", "ثانوي").contains("رياضيات"))
        assertTrue(AlgerianData.teacherGroupLabel("رياضيات", "ثانوي").contains("الثانوي"))
    }

    @Test
    fun `text moderation detects arabic darija arabizi obfuscation scam spam and respects educational whitelist`() {
        val safeEdu = TextModerationEngine.evaluate("هل يمكن مراجعة درس المكتبة والكلية لمستوى البكالوريا؟")
        assertEquals(ModerationDecision.SAFE, safeEdu.decision)

        val msaProfanity = TextModerationEngine.evaluate("أنت شخص حقير وتافه")
        assertEquals(ModerationDecision.REJECTED, msaProfanity.decision)

        val arabizi = TextModerationEngine.evaluate("ya 7mar rkhis 3tay")
        assertEquals(ModerationDecision.REJECTED, arabizi.decision)

        val obfuscated = TextModerationEngine.evaluate("قـ.حـ.بـ.ة")
        assertEquals(ModerationDecision.REJECTED, obfuscated.decision)

        val frenchMix = TextModerationEngine.evaluate("والله غير connard et stupide")
        assertEquals(ModerationDecision.REJECTED, frenchMix.decision)

        val threat = TextModerationEngine.evaluate("سأقتلك غداً في الثانوية")
        assertEquals(ModerationDecision.SEVERE_THREAT, threat.decision)
        assertEquals(TextModerationCategory.THREAT_VIOLENCE, threat.category)

        val scam = TextModerationEngine.evaluate("اضغط هنا bit.ly/win-free-prize لتربح")
        assertEquals(ModerationDecision.REJECTED, scam.decision)
        assertEquals(TextModerationCategory.SCAM_PHISHING, scam.category)

        val spam = TextModerationEngine.evaluate(
            rawText = "سلام أريد ملخص الفيزياء عاجل",
            recentMessagesByUser = listOf("سلام أريد ملخص الفيزياء عاجل", "سلام أريد ملخص الفيزياء عاجل")
        )
        assertEquals(ModerationDecision.REJECTED, spam.decision)
        assertEquals(TextModerationCategory.SPAM, spam.category)

        val suspicious = TextModerationEngine.evaluate("تواصل معي https://example.com/1 و https://example.com/2")
        assertEquals(ModerationDecision.SUSPICIOUS, suspicious.decision)

        val customWord = TextModerationEngine.evaluate(
            rawText = "عرض تسريب خاص جداً",
            customBannedWords = listOf("تسريب خاص")
        )
        assertEquals(ModerationDecision.REJECTED, customWord.decision)
    }

    @Test
    fun `image moderation classifies safe uncertain and unsafe frames without claiming 100 percent accuracy`() {
        val w = 20
        val h = 20
        val safePixels = IntArray(w * h) { 0xFF2166C9.toInt() }
        val safeResult = ImageModerationEngine.analyzePixelBuffer(safePixels, w, h)
        assertEquals(ImageSafetyDecision.SAFE, safeResult.decision)

        val uncertainPixels = IntArray(w * h) { idx ->
            if (idx < (w * h * 0.42).toInt()) 0xFFD8A084.toInt() else 0xFF2166C9.toInt()
        }
        val uncertainResult = ImageModerationEngine.analyzePixelBuffer(uncertainPixels, w, h)
        assertEquals(ImageSafetyDecision.UNCERTAIN, uncertainResult.decision)

        val unsafePixels = IntArray(w * h) { 0xFFD8A084.toInt() }
        val unsafeResult = ImageModerationEngine.analyzePixelBuffer(unsafePixels, w, h)
        assertEquals(ImageSafetyDecision.UNSAFE, unsafeResult.decision)

        assertFalse(ImageModerationResult.DEFAULT_DISCLAIMER.contains("100% مضمون"))
        assertTrue(ImageModerationResult.DEFAULT_DISCLAIMER.contains("لا يضمن اكتشاف 100%"))
    }
}
