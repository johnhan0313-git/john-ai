package com.johnai.infrastructure.rag;

import com.johnai.domain.model.RagChunk;
import com.johnai.domain.model.RagQuery;
import com.johnai.domain.port.RagSearchPort;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 演示用：关键词命中评分。生产可换为 {@code VectorStore} + {@code EmbeddingModel} 实现同一端口。
 */
public class KeywordRagSearchAdapter implements RagSearchPort {

  public record Document(String id, String text) {
  }

  private final List<Document> documents = new CopyOnWriteArrayList<>();

  public void index(Document doc) {
    if (doc != null && StringUtils.hasText(doc.text())) {
      documents.add(doc);
    }
  }

  @Override
  public List<RagChunk> search(RagQuery query) {
    String q = query.getUserQuestion().toLowerCase(Locale.ROOT);
    if (!StringUtils.hasText(q)) {
      return List.of();
    }
    String[] tokens = q.split("\\s+");
    List<Scored> scored = new ArrayList<>();
    for (Document d : documents) {
      int score = 0;
      String t = d.text().toLowerCase(Locale.ROOT);
      for (String token : tokens) {
        if (t.contains(token)) {
          score += token.length();
        }
      }
      if (score > 0) {
        scored.add(new Scored(d, score));
      }
    }
    scored.sort(Comparator.comparingInt((Scored s) -> s.score).reversed());
    List<RagChunk> out = new ArrayList<>();
    for (int i = 0; i < Math.min(query.getTopK(), scored.size()); i++) {
      Document d = scored.get(i).doc;
      out.add(new RagChunk(d.id(), d.text(), scored.get(i).score, Map.of("source", "keyword")));
    }
    return out;
  }

  private static final class Scored {
    final Document doc;
    final int score;

    Scored(Document doc, int score) {
      this.doc = Objects.requireNonNull(doc);
      this.score = score;
    }
  }
}
