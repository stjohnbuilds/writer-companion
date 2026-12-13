package books.companion

import books.companion.speech.*

import org.junit.Test
import org.junit.Assert.assertEquals

class SpeechTest {
    @Test fun laterWordsReplaceEarlierHypothesis() {
        val lines = SpokenLines()
        lines.update(10, "The room")
        lines.update(10, "The moon")
        lines.update(13, "was white.")
        assertEquals("The moon was white.", lines.update(13, "was white."))
        assertEquals("The moon was bright.", lines.update(13, "was bright."))
    }
    @Test fun repeatedPhrasesAndCommandsRemainInOrder() {
        val lines = SpokenLines()
        lines.update(2, "No.")
        lines.update(3, "No.")
        assertEquals("No. No. Scratch that.", lines.update(8, "Scratch that."))
    }
    @Test fun preservesTypedParagraphsAndBrackets() {
        assertEquals("[Later]\nBlue sky", appendSpeech("[Later]\n", "Blue sky"))
        assertEquals("A word", appendSpeech("A", "word"))
        assertEquals("A ", appendSpeech("A ", ""))
    }
}
