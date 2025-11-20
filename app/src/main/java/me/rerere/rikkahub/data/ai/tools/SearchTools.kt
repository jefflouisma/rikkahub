package me.rerere.rikkahub.data.ai.tools

import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import me.rerere.ai.core.InputSchema
import me.rerere.ai.core.Tool
import me.rerere.rikkahub.utils.JsonInstant
import me.rerere.search.SearchCommonOptions
import me.rerere.search.SearchService
import me.rerere.search.SearchServiceOptions

object SearchTools {
    fun getSearchTool(options: SearchServiceOptions): Tool {
        val service = SearchService.getService(options)
        return Tool(
            name = "web_search",
            description = "Search the internet for up-to-date information using ${service.name}. Use this tool when you need to verify facts or gather new data.",
            parameters = {
                service.parameters ?: InputSchema.Obj(buildJsonObject { })
            },
            execute = { args ->
                val result = service.search(
                    params = args.jsonObject,
                    commonOptions = SearchCommonOptions(),
                    serviceOptions = options
                )
                result.fold(
                    onSuccess = { searchResult ->
                        buildJsonObject {
                            put("results", JsonInstant.encodeToJsonElement(searchResult))
                        }
                    },
                    onFailure = { error ->
                        buildJsonObject {
                            put("error", JsonPrimitive(error.message ?: "Unknown error"))
                        }
                    }
                )
            }
        )
    }
}
