package com.example.escaladeobreiros.escala.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.InputStream
import java.util.zip.ZipInputStream

@Composable
actual fun rememberFilePicker(
    onFilePicked: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                if (inputStream != null) {
                    val textLido = extrairTextoDeXlsxOuCsv(inputStream)
                    if (textLido.isNotBlank()) {
                        onFilePicked(textLido)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    return remember(launcher) {
        { launcher.launch("*/*") }
    }
}

private fun extrairTextoDeXlsxOuCsv(inputStream: InputStream): String {
    val bytes = inputStream.use { it.readBytes() }
    // Checa se o arquivo é um ZIP/XLSX (começa com os bytes PK: 0x50, 0x4B)
    if (bytes.size > 4 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()) {
        try {
            val resultadoZip = extrairTextoDoZipXlsx(bytes)
            if (resultadoZip.isNotBlank()) {
                return decodificarEntidadesXml(resultadoZip)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    // Para arquivos CSV, lê o texto puro UTF-8 e decodifica entidades XML caso existam
    return decodificarEntidadesXml(String(bytes, Charsets.UTF_8))
}

private fun extrairTextoDoZipXlsx(bytes: ByteArray): String {
    val zipStream = ZipInputStream(bytes.inputStream())
    var entry = zipStream.nextEntry
    val stringsCompartilhadas = mutableListOf<String>()
    var sheetXmlContent = ""

    while (entry != null) {
        val nameLower = entry.name.lowercase()
        if (nameLower.endsWith("sharedstrings.xml")) {
            val content = zipStream.bufferedReader().readText()
            val regex = Regex("""<t[^>]*>(.*?)</t>""", RegexOption.DOT_MATCHES_ALL)
            regex.findAll(content).forEach { match ->
                stringsCompartilhadas.add(match.groupValues[1])
            }
        } else if (nameLower.endsWith("sheet1.xml") || nameLower.contains("sheet1.xml")) {
            sheetXmlContent = zipStream.bufferedReader().readText()
        }
        entry = zipStream.nextEntry
    }

    val linhasResultantes = mutableListOf<String>()
    val regexRow = Regex("""<row[^>]*>(.*?)</row>""", RegexOption.DOT_MATCHES_ALL)
    val regexCell = Regex("""<c[^>]*>(.*?)</c>""", RegexOption.DOT_MATCHES_ALL)
    val regexVal = Regex("""<v>(.*?)</v>""")
    val regexInlineText = Regex("""<t[^>]*>(.*?)</t>""")
    val regexType = Regex("""t="s"""")

    if (sheetXmlContent.isNotBlank()) {
        regexRow.findAll(sheetXmlContent).forEach { rowMatch ->
            val celulasNaLinha = mutableListOf<String>()
            val rowContent = rowMatch.groupValues[1]

            regexCell.findAll(rowContent).forEach { cellMatch ->
                val cellContent = cellMatch.groupValues[1]
                val isSharedString = regexType.containsMatchIn(cellMatch.value)
                val valueMatch = regexVal.find(cellContent)?.groupValues?.get(1)
                val inlineTextMatch = regexInlineText.find(cellContent)?.groupValues?.get(1)

                if (isSharedString && valueMatch != null) {
                    val idx = valueMatch.toIntOrNull()
                    if (idx != null && idx >= 0 && idx < stringsCompartilhadas.size) {
                        celulasNaLinha.add(stringsCompartilhadas[idx])
                    }
                } else if (inlineTextMatch != null) {
                    celulasNaLinha.add(inlineTextMatch)
                } else if (valueMatch != null) {
                    celulasNaLinha.add(valueMatch)
                }
            }

            if (celulasNaLinha.isNotEmpty()) {
                linhasResultantes.add(celulasNaLinha.joinToString(","))
            }
        }
    }

    if (linhasResultantes.isNotEmpty()) {
        return linhasResultantes.joinToString("\n")
    }

    if (stringsCompartilhadas.isNotEmpty()) {
        return stringsCompartilhadas.joinToString(",")
    }

    return ""
}

private fun decodificarEntidadesXml(texto: String): String {
    if (!texto.contains("&#")) return texto

    val regexDecimal = Regex("""&#(\d+);?""")
    var resultado = regexDecimal.replace(texto) { match ->
        val code = match.groupValues[1].toIntOrNull()
        if (code != null) {
            code.toChar().toString()
        } else {
            match.value
        }
    }

    resultado = resultado
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&amp;", "&")

    return resultado
}
