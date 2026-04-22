package com.johnai.application.rag;

import com.johnai.domain.model.RagChunk;
import com.johnai.domain.model.RagQuery;
import com.johnai.domain.port.RagSearchPort;

import java.util.List;
import java.util.StringJoiner;

/**
 * 将 RAG 块拼接为可注入 system/user 的上下文（应用层用例，无框架依赖）。
 */
public class BuildRagContextUseCase {

  private final RagSearchPort ragSearch;

  public BuildRagContextUseCase(RagSearchPort ragSearch) {
    this.ragSearch = ragSearch;
  }

  public String buildForQuestion(String question, int topK) {
    List<RagChunk> chunks = ragSearch.search(new RagQuery(question, List.of(), topK));
    if (chunks.isEmpty()) {
      return "";
    }
    StringJoiner j = new StringJoiner("\n\n");
    for (RagChunk c : chunks) {
      j.add(c.getText());
    }
    return j.toString();
  }
}
