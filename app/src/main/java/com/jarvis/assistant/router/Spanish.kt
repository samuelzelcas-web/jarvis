package com.jarvis.assistant.router

/** Turns Spanish commands into the English ones the router already understands, and translates its fixed replies. */
object Spanish {
    private fun r(p: String) = Regex("^(?:(?:oye |por favor )?(?:jarvis[, ]+)?)" + p + "(?: por favor)?[.!]?$", RegexOption.IGNORE_CASE)

    private val rules: List<Pair<Regex, String>> = listOf(
        r("(?:abre|abrir|ábreme) (?:la aplicación |la app )?(.+)") to "open $1",
        r("(?:sube|subir|súbele)(?: el| al)?(?: volumen)?") to "volume up",
        r("(?:baja|bajar|bájale)(?: el| al)?(?: volumen)?") to "volume down",
        r("silencia(?:r)?(?: el volumen)?") to "mute",
        r("(?:pon|reproduce) (?:la )?música") to "play music",
        r("(?:pausa|para|detén)(?: la)? (?:música|canción)") to "pause music",
        r("(?:salta|siguiente|pasa)(?: (?:de |la )?(?:canción|pista))?") to "next song",
        r("(?:retrocede|anterior|(?:pon )?la (?:canción |pista )?anterior|canción anterior|pista anterior)") to "previous song",
        r("(?:llama|llamar) (?:a )?(.+)") to "call $1",
        r("(?:enciende|prende) la linterna") to "turn on the flashlight",
        r("apaga la linterna") to "turn off the flashlight",
        r("(?:busca|buscar) (.+)") to "search for $1",
        r("(?:pon|crea) un temporizador (?:de |para )?(\\d+) minutos?") to "set timer for $1 minutes",
        r("(?:recuerda|aprende) que (.+)") to "remember that $1",
        r("te (?:has equivocado|equivocaste)[,:]? (.+)") to "remember that corrección de un error anterior: $1",
        r("llámame (.+)") to "remember that llámame $1",
        r("cuando (?:te )?diga (.+?),? abre (.+)") to "when I say $1 open $2",
        r("cuando (?:te )?diga (.+?),? quiero decir (.+)") to "when I say $1 I mean $2",
    )

    private val alarm = r("(?:pon(?:me)?|crea) (?:una )?alarma (?:a|para) las? (\\d{1,2})(?:[:. ](\\d{2}))?( de la (?:tarde|noche))?(?: de la mañana)?")

    fun toEnglish(raw: String): String {
        val s = raw.trim()
        alarm.matchEntire(s)?.let { m ->
            var h = m.groupValues[1].toInt()
            if (m.groupValues[3].isNotEmpty() && h < 12) h += 12
            return "set alarm for $h:${m.groupValues[2].ifEmpty { "00" }}"
        }
        for ((regex, out) in rules) regex.matchEntire(s)?.let { return regex.replace(s, out) }
        return s
    }

    private val reminder = r("(?:recuérdame|(?:pon|crea) un recordatorio(?: para)?) (.+?)(?: (hoy|mañana))?(?: a las? (\\d{1,2})(?::(\\d{2}))?( de la (?:tarde|noche))?)?")

    fun reminder(raw: String): FastCommand.AddReminder? {
        val m = reminder.matchEntire(raw.trim()) ?: return null
        var h = m.groupValues[3].toIntOrNull()
        if (h != null && m.groupValues[5].isNotEmpty() && h < 12) h += 12
        if (h != null && h > 23) return null
        return FastCommand.AddReminder(m.groupValues[1], m.groupValues[2] == "mañana", h, m.groupValues[4].toIntOrNull() ?: 0)
    }

    private val replies = listOf(
        Regex("Hello sir, good \\w+\\. What's the task for today\\?") to "Hola, ¿qué hacemos hoy?",
        Regex("Good (?:morning|afternoon|evening), sir\\.") to "Hola.",
        Regex("^Yes\\?$") to "¿Sí?",
        Regex("One moment\\.|Let me check\\.|Working on it\\.|Give me a second\\.") to "Un momento.",
        Regex("Opening (.+)\\.") to "Abriendo $1.",
        Regex("Calling (.+)\\.") to "Llamando a $1.",
        Regex("Alarm set for (.+)\\.") to "Alarma puesta a las $1.",
    )

    fun reply(text: String) = replies.fold(text) { t, (regex, out) -> regex.replace(t, out) }
}
