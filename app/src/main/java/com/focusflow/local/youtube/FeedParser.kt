/*
 * File: app/src/main/java/com/focusflow/local/youtube/FeedParser.kt
 * Purpose: Parses YouTube Atom RSS XML into feed title and list of video entries (no external libs).
 * Called by: YouTubeRepository and FeedParserTest.
 * What can break it: Disables external entities (XXE protection) so untrusted XML cannot read local files.
 */
package com.focusflow.local.youtube

import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

data class ParsedFeedVideo(
    val videoId: String,
    val title: String,
    val channelName: String,
    val position: Int
)

data class ParsedFeed(
    val title: String,
    val videos: List<ParsedFeedVideo>
)

object FeedParser {

    fun parseRssXml(xml: String): ParsedFeed {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        }
        val document = factory.newDocumentBuilder().parse(
            ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8))
        )
        val root = document.documentElement
        val feedTitle = firstChildText(root, "title").ifBlank { "YouTube Feed" }

        val entries = root.getElementsByTagName("entry")
        val videos = mutableListOf<ParsedFeedVideo>()

        for (index in 0 until entries.length) {
            val entry = entries.item(index) as? Element ?: continue
            val videoId = firstElementTextByLocalName(entry, "videoId")
            if (videoId.isBlank()) {
                continue
            }
            val title = firstChildText(entry, "title").ifBlank { videoId }
            val authorElement = entry.getElementsByTagName("author").item(0) as? Element
            val channelName = authorElement?.let { firstChildText(it, "name") } ?: ""

            videos.add(
                ParsedFeedVideo(
                    videoId = videoId,
                    title = title,
                    channelName = channelName,
                    position = index
                )
            )
        }

        return ParsedFeed(title = feedTitle, videos = videos)
    }

    private fun firstChildText(parent: Element, tagName: String): String {
        val nodes = parent.childNodes
        for (i in 0 until nodes.length) {
            val node = nodes.item(i)
            if (node is Element && (node.localName == tagName || node.tagName == tagName)) {
                return node.textContent?.trim() ?: ""
            }
        }
        return ""
    }

    private fun firstElementTextByLocalName(parent: Element, localName: String): String {
        val nodes = parent.getElementsByTagNameNS("*", localName)
        if (nodes.length > 0) {
            return nodes.item(0)?.textContent?.trim() ?: ""
        }
        val fallback = parent.getElementsByTagName(localName)
        return if (fallback.length > 0) fallback.item(0)?.textContent?.trim() ?: "" else ""
    }
}
