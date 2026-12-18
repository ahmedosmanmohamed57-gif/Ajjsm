package com.example.data

import android.graphics.Bitmap
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Single AI gateway for Lovely Answer AI.
 * Live Gemini inference in AI Studio Android apps requires Firebase AI Logic.
 * Until Firebase is enabled, [PlaceholderAiRepository] supplies clearly labeled
 * sample Somali responses so every screen and flow remains functional.
 */
interface AiRepository {
    val isLiveAiEnabled: Boolean

    suspend fun generateLoveReply(
        prompt: String,
        level: LoveLevel,
        hasImage: Boolean,
        image: Bitmap? = null,
        variationIndex: Int = 0
    ): AiReplyResult

    fun sendChatMessageStream(
        userMessage: String,
        level: LoveLevel,
        hasImage: Boolean,
        image: Bitmap? = null,
        historyCount: Int = 0
    ): Flow<String>

    fun getQuickOverlayReply(level: LoveLevel, index: Int): AiReplyResult
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveAiEnabled: Boolean = false

    private val overlayReplies: Map<LoveLevel, List<String>> = mapOf(
        LoveLevel.MACAAN to listOf(
            "Maalintii oo dhan waan kuu fakaray, qalbigaygu wuu ku xasuustay. Aad baad muhiim iigu tahay. 🌸",
            "Ma jirto daqiiqad aanan kuu fakarin. Jacaylkaaga ayaa maalintayda macaaneeya. 💜",
            "Codkaaga iyo fariintaadu waxay i siiyaan xasilooni aanan meel kale ka helin. Mahadsanid inaad nolosheyda ku jirto. ✨"
        ),
        LoveLevel.WAALI to listOf(
            "Maalintii oo dhan way i dhibtay inaan kaa maqnaado, qalbigaygu adigaa ka buuxa. Daqiiqad aanan kuu fakarin ma jirto, jacaylkaygiiyow. 🔥",
            "Waan ku waalanahay, adigaa maskaxdayda iyo qalbigayga qabsaday. Maalin aanan ku arkin ma dhammaato. 💜",
            "Haddii la igu yiraahdo qof keliya adduunka ka dooro, adiga ayaan mar labaad iyo mar saddexaadba ku dooran lahaa. 💘"
        ),
        LoveLevel.QOSOL to listOf(
            "Kuu fakaray? Haa, ilaa taleefankaygu isku daalay inuu magacaaga muujiyo! 😂",
            "Haddii fakarku lacag ahaan lahaa, waan hodmay maanta. Adigaa i xasuustay mise anaa? 😄",
            "Fariintaada markaan arkay, Wi-Fi-ga guriga xitaa wuu farxay oo xawaaraha ayuu kordhiyay! 😂💜"
        )
    )

    private val loveTextReplies: Map<LoveLevel, List<String>> = mapOf(
        LoveLevel.MACAAN to listOf(
            "Waa runtaa, qalbigaygu mar walba adigay kuu deggan yahay. Markaad ii soo qorto waxaa ii furma farxad cusub. Aad baan kuu qiimeeyaa, macaan. 🌸💜",
            "Daqiiqad kasta oo aan kula sheekaysto waa hadiyad aanan hilmaami karin. Noloshu way qurux badan tahay adiga oo jooga. ✨",
            "Haddii aan ereyo oo dhan isu keeno, ma qeexi karaan sida aad ii farxad geliso. Waan ku faraxsanahay inaan is naqaan. 💌"
        ),
        LoveLevel.WAALI to listOf(
            "Alla jacaylkaygow! Fariintaadu qalbigayga ayay si waali ah u ruxday! Adiga la'aantaa maalinkaygu ma dhammaystirmo, adigaan kugu waalanahay oo kugu dhaartay. 🔥💜",
            "Waxaan dareemayaa in dunida oo dhan ay istaagtay markii aan akhriyay ereyadaada! Adigaa ah qorraxda maalintayda iyo xiddigta habeenkayga. 💘🔥",
            "Haddii jacaylku uu ahaan lahaa bad, adiga daraadaa ayaan u dabaalan lahaa adduunka oo dhan! Waan ku jeclahay si xad-dhaaf ah. 💜✨"
        ),
        LoveLevel.QOSOL to listOf(
            "Waa yahay, qalbigaygu wuxuu ku shaqeeyaa adiga oo aanan xitaa battery ku xirin! Maanta xisaabta jacaylka adigaa ku guuleystay! 😂💜",
            "Sidaan kuugu fakarayay maanta, Google Maps xitaa haddaan furo wuxuu toos ii geynayaa meeshaad joogto! 😄✨",
            "Fariintaadu way iga qoslisay ilaa dadkii agtayda joogay ay u maleeyeen inaan lacag helay! Bal i sheeg sirtaada? 😂🌸"
        )
    )

    private val screenshotReplies: Map<LoveLevel, List<String>> = mapOf(
        LoveLevel.MACAAN to listOf(
            "Fariinta aad dirtay way i taabatay runtii. Aad baan u jeclahay sida naxariista leh ee aad iila hadasho. Mar walba waan kula joogaa. 🌸💜",
            "Markaan akhriyay wada sheekaysigaaga, dhoollacaddayn ayaan la fariistay. Qalbigaygu wuu ku xasuustaa waqti kasta. ✨"
        ),
        LoveLevel.WAALI to listOf(
            "Ereyadaada screenshot-ka ka muuqda qalbigayga ayay dab ku shideen! Adiga oo kale lama helo, waan kugu waalanahay oo daqiiqad kasta waan kuu xiisaa. 🔥💜",
            "Waxaad leedahay soo jiidasho aan la qiyaasi karin! Wada sheekaysigani wuxuu caddeynayaa in adigu aad tahay kan keliya ee maskaxdayda deggan. 💘"
        ),
        LoveLevel.QOSOL to listOf(
            "Eeg sheekadaas! Haddii wada hadalkani uu filim ahaan lahaa, qof walba wuu qosli lahaa oo wuxuu oran lahaa qaybta labaad ha la keeno! 😂💜",
            "Fariintaas darteed, taleefankaygu wuxuu rabaa inuu ii keeno koob shaah ah oo uu yiraahdo 'waa la isku fiican yahay!' 😄✨"
        )
    )

    override suspend fun generateLoveReply(
        prompt: String,
        level: LoveLevel,
        hasImage: Boolean,
        image: Bitmap?,
        variationIndex: Int
    ): AiReplyResult {
        delay(550L)
        val pool = if (hasImage) {
            screenshotReplies[level].orEmpty()
        } else {
            loveTextReplies[level].orEmpty()
        }
        val selected = pool[variationIndex.mod(pool.size)]
        return AiReplyResult(
            text = selected,
            category = ReplyCategory.LOVE,
            isSample = true
        )
    }

    override fun sendChatMessageStream(
        userMessage: String,
        level: LoveLevel,
        hasImage: Boolean,
        image: Bitmap?,
        historyCount: Int
    ): Flow<String> = flow {
        val lower = userMessage.lowercase()
        val fullReply = when {
            hasImage -> screenshotReplies[level]?.get(historyCount.mod(2))
                ?: "Waan arkay sawirkaaga! Halkan waxaa ku yaalla jawaab tusaale ah oo macaan. 💜"
            "jacayl" in lower || "fariin" in lower ->
                loveTextReplies[level]?.get(historyCount.mod(loveTextReplies[level]!!.size))
                    ?: "Qalbigaygu adigaa kuu garaacma, mar walbana waan ku xasuustaa. 💜"
            "sharax" in lower || "cashar" in lower ->
                "Si fudud u baro: casharka u kala qaybi 3 qaybood oo yar-yar, qor hal tusaale oo nolosha dhabta ah la xiriira, kadibna naftaada ugu celi 2 daqiiqo gudahood. Waxbarashada guul baan kuu rajeynayaa! 📚✨"
            "hagaaji" in lower || "qoraal" in lower ->
                "Waa kan tusaale qoraal nadiif ah: “Salaan diirran, aad baan ugu faraxsanahay wada xiriirkeenna. Waxaan rajeynayaa inaad maanta qabto maalin qurux badan oo farxad leh.” ✍️💜"
            else ->
                "Mahadsanid fariintaada! Sidee baad jeclaan lahayd inaan jawaabta u sameeyo: Macaan 🌸, Waali 🔥, mise Qosol 😂? 💜"
        }

        val words = fullReply.split(" ")
        val sb = StringBuilder()
        delay(280L)
        for ((index, word) in words.withIndex()) {
            if (index > 0) sb.append(' ')
            sb.append(word)
            emit(sb.toString())
            delay(32L)
        }
    }

    override fun getQuickOverlayReply(level: LoveLevel, index: Int): AiReplyResult {
        val pool = overlayReplies[level].orEmpty()
        return AiReplyResult(
            text = pool[index.mod(pool.size)],
            category = ReplyCategory.LOVE,
            isSample = true
        )
    }
}
