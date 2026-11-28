package com.example.escaladeobreiros.network

import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging

object SupaBaseClient {
    private const val SUPABASE_URL = "https://vkyjayzhiivknbjwwzql.supabase.co"
    private const val SUPABASE_KEY = "sb_publishable_afNYOl-uWqRPLL0mlxQI4g_lteb27ng"

    @OptIn(SupabaseInternal::class)
    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ){
        install(Postgrest)

        // Intercepta a resposta do Supabase e imprime o ID único da requisição
        httpConfig {
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        println("SUPABASE_HTTP -> $message")
                    }
                }
                // LogLevel.HEADERS já exibe o sb-request-id sem poluir com o JSON inteiro
                level = LogLevel.HEADERS
            }
        }
    }
}