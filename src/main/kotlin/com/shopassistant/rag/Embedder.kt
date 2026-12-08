package com.shopassistant.rag

import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import com.shopassistant.AppProperties
import jakarta.annotation.PreDestroy
import org.springframework.stereotype.Component
import java.nio.file.Files
import java.nio.file.Path
import kotlin.math.sqrt

/**
 * Turns text into 384-number vectors with multilingual-e5-small, running locally in ONNX Runtime.
 * The model is multilingual, so an English question can match a Portuguese review.
 *
 * e5 models expect a prefix: "query: " for search questions and "passage: " for stored texts.
 */
@Component
class Embedder(props: AppProperties) {

    private val modelDir: Path = Path.of(props.embeddingModelPath)
    private val env: OrtEnvironment = OrtEnvironment.getEnvironment()
    private val session: OrtSession
    private val tokenizer: HuggingFaceTokenizer

    init {
        require(Files.exists(modelDir.resolve("model.onnx"))) {
            "Embedding model not found in ${modelDir.toAbsolutePath()}. Run scripts/download_model.sh first."
        }
        session = env.createSession(
            modelDir.resolve("model.onnx").toString(),
            OrtSession.SessionOptions().apply { setIntraOpNumThreads(Runtime.getRuntime().availableProcessors()) },
        )
        tokenizer = HuggingFaceTokenizer.builder()
            .optTokenizerPath(modelDir.resolve("tokenizer.json"))
            .optMaxLength(MAX_TOKENS)
            .optTruncation(true)
            .optPadding(true) // pad to the longest text in the batch
            .build()
    }

    fun embedQuery(text: String): FloatArray = embed(listOf("query: $text"))[0]

    fun embedPassages(texts: List<String>): List<FloatArray> = embed(texts.map { "passage: $it" })

    private fun embed(texts: List<String>): List<FloatArray> {
        val encodings = tokenizer.batchEncode(texts)
        val ids = Array(encodings.size) { encodings[it].ids }
        val mask = Array(encodings.size) { encodings[it].attentionMask }

        val inputs = mutableMapOf<String, OnnxTensor>()
        try {
            inputs["input_ids"] = OnnxTensor.createTensor(env, ids)
            inputs["attention_mask"] = OnnxTensor.createTensor(env, mask)
            if ("token_type_ids" in session.inputNames) {
                inputs["token_type_ids"] = OnnxTensor.createTensor(env, Array(ids.size) { LongArray(ids[it].size) })
            }
            session.run(inputs).use { result ->
                @Suppress("UNCHECKED_CAST")
                val hidden = result[0].value as Array<Array<FloatArray>> // [batch, tokens, 384]
                return hidden.indices.map { b -> meanPoolAndNormalize(hidden[b], mask[b]) }
            }
        } finally {
            inputs.values.forEach { it.close() }
        }
    }

    /** Average the token vectors (ignoring padding), then scale to length 1 so a dot product is cosine similarity. */
    private fun meanPoolAndNormalize(tokens: Array<FloatArray>, mask: LongArray): FloatArray {
        val dim = tokens[0].size
        val out = FloatArray(dim)
        var count = 0
        for (t in tokens.indices) {
            if (mask[t] == 0L) continue
            count++
            for (d in 0 until dim) out[d] += tokens[t][d]
        }
        var norm = 0.0
        for (d in 0 until dim) {
            out[d] /= count
            norm += out[d] * out[d]
        }
        val len = sqrt(norm).toFloat()
        for (d in 0 until dim) out[d] /= len
        return out
    }

    @PreDestroy
    fun close() {
        session.close()
        tokenizer.close()
    }

    companion object {
        const val DIMENSIONS = 384
        const val MAX_TOKENS = 256
    }
}
