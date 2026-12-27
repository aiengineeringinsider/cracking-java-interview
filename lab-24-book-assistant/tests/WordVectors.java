package lab24;

import java.util.*;
import java.util.stream.IntStream;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.*;

/** For tests: two texts are near if they share words. It knows no meaning, and it is always the same. */
class WordVectors implements EmbeddingModel {
    static final int SIZE = 1500;
    int texts;                                                  // How many texts we paid for

    @Override public EmbeddingResponse call(EmbeddingRequest request) {
        var in = request.getInstructions();
        texts += in.size();
        return new EmbeddingResponse(IntStream.range(0, in.size())
            .mapToObj(i -> new Embedding(vector(in.get(i)), i)).toList());
    }

    @Override public float[] embed(Document document) { return embed(document.getText()); }

    @Override public int dimensions() { return SIZE; }

    private static float[] vector(String text) {
        var vector = new float[SIZE];
        vector[0] = 0.01f;                                      // A length of zero has no direction
        for (var word : text.toLowerCase(Locale.ROOT).split("\\W+"))
            if (word.length() > 3) vector[1 + Math.floorMod(word.hashCode(), SIZE - 1)] = 1;
        return vector;
    }
}
